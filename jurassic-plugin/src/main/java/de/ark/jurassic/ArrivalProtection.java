package de.ark.jurassic;

import java.util.List;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.BlockMultiPlaceEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

/** Local protection for the bound Nublar landing and public visitor route.
 * No global difficulty changes, forced chunks, entity scans or scheduled tasks. */
final class ArrivalProtection implements Listener {
    private final World world;

    ArrivalProtection(World world) {
        this.world = world;
    }

    // Only the generator's clear 5x5 landing, including its floor and headroom,
    // is reserved for arrivals. The rest of the park remains editable.
    static boolean landing(int x, int y, int z) {
        return y >= 79 && y <= 81 && Math.abs(x - 8192) <= 2 && Math.abs(z - 3072) <= 2;
    }

    static boolean sheltered(int x, int y, int z) {
        if (y >= 76 && y <= 87 && Math.abs(x - 8192) <= 24 && Math.abs(z - 3072) <= 24) return true;
        if (y < 90 || y > 115) return false;
        // Structures.visitorCenter: entrance path, pools, rotunda, wings and southern lab.
        int dx = Math.abs(x - 8200), dz = z - 5000;
        return dx <= 5 && dz >= -99 && dz <= -80 && y <= 95 // tour boarding bays
                || dx <= 8 && dz >= -79 && dz <= -57
                || dx <= 33 && dz >= -56 && dz <= -6
                || dx <= 68 && dz >= -5 && dz <= 44
                || dx <= 27 && dz >= 45 && dz <= 64;
    }

    private static boolean sheltered(Location at) {
        return sheltered(at.getBlockX(), at.getBlockY(), at.getBlockZ());
    }

    private static boolean sheltered(Block block) {
        return sheltered(block.getX(), block.getY(), block.getZ());
    }

    private boolean reserved(Block block) {
        return block.getWorld() == world && landing(block.getX(), block.getY(), block.getZ());
    }

    // Grass may revert to dirt. Passable blocks can still contain fire or liquid.
    static boolean safeColumn(Material floor, Material feet, Material head) {
        return (floor == Material.GRASS_BLOCK || floor == Material.DIRT)
                && feet == Material.AIR && head == Material.AIR;
    }

    private boolean safeColumn(int x, int z) {
        return safeColumn(world.getBlockAt(x, 79, z).getType(), world.getBlockAt(x, 80, z).getType(),
                world.getBlockAt(x, 81, z).getType());
    }

    // Older saves can have a crater under the fixed portal/respawn target.
    // Never "repair" played terrain. Search outward only on the original grass shelf.
    private Location fallback(Location target) {
        if (target == null || target.getWorld() != world || target.getBlockY() != 80) return null;
        int x = target.getBlockX(), z = target.getBlockZ();
        if (!landing(x, 80, z)) return null;
        if (safeColumn(x, z)) return null;
        for (int r = 1; r <= 8; r++) {
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                int a = x + dx, b = z + dz;
                if (world.isChunkLoaded(a >> 4, b >> 4) && safeColumn(a, b))
                    return new Location(world, a + .5, 80, b + .5, target.getYaw(), target.getPitch());
            }
        }
        return null;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void teleport(PlayerTeleportEvent event) {
        Location safe = fallback(event.getTo());
        if (safe != null) event.setTo(safe);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void respawn(PlayerRespawnEvent event) {
        Location safe = fallback(event.getRespawnLocation());
        if (safe != null) event.setRespawnLocation(safe);
    }

    private static boolean hostile(Entity entity) {
        // Several ArkDinos models, including scene actors, use a ravager as their base mob.
        return entity instanceof Enemy && !entity.getScoreboardTags().contains("ark_dino");
    }

    @EventHandler(ignoreCancelled = true)
    public void spawn(CreatureSpawnEvent event) {
        if (event.getEntity().getWorld() != world) return;
        switch (event.getSpawnReason()) {
            case NATURAL, CHUNK_GEN, JOCKEY, PATROL, RAID, REINFORCEMENTS, VILLAGE_INVASION, TRAP -> {
                if (sheltered(event.getLocation()) && hostile(event.getEntity())) event.setCancelled(true);
            }
            default -> { } // Explicit summons and plugin spawns can be tagged after this event.
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void target(EntityTargetLivingEntityEvent event) {
        if (event.getTarget() instanceof Player player && player.getWorld() == world
                && sheltered(player.getLocation()) && hostile(event.getEntity())) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void damage(EntityDamageByEntityEvent event) {
        // Includes arrows already in flight and opponents pursuing a player into the shelter.
        if (event.getEntity() instanceof Player player && player.getWorld() == world
                && sheltered(player.getLocation()) && hostile(event.getDamageSource().getCausingEntity()))
            event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void explode(EntityExplodeEvent event) {
        if (event.getLocation().getWorld() == world) event.blockList().removeIf(ArrivalProtection::sheltered);
    }

    @EventHandler(ignoreCancelled = true)
    public void explode(BlockExplodeEvent event) {
        if (event.getBlock().getWorld() == world) event.blockList().removeIf(ArrivalProtection::sheltered);
    }

    @EventHandler(ignoreCancelled = true)
    public void dig(BlockBreakEvent event) {
        if (reserved(event.getBlock())) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void ignite(BlockIgniteEvent event) {
        if (reserved(event.getBlock())) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void place(BlockPlaceEvent event) {
        if (event.getBlock().getWorld() != world) return;
        if (reserved(event.getBlock()) || event instanceof BlockMultiPlaceEvent multi
                && multi.getReplacedBlockStates().stream().anyMatch(b -> landing(b.getX(), b.getY(), b.getZ())))
            event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void change(EntityChangeBlockEvent event) {
        if (reserved(event.getBlock())) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void pour(PlayerBucketEmptyEvent event) {
        if (reserved(event.getBlock())) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void flow(BlockFromToEvent event) {
        Block from = event.getBlock();
        if (from.getWorld() == world && pointsIntoLanding(from, event.getFace())) event.setCancelled(true);
    }

    private static boolean pointsIntoLanding(Block block, BlockFace direction) {
        return landing(block.getX() + direction.getModX(), block.getY() + direction.getModY(),
                block.getZ() + direction.getModZ());
    }

    private static boolean movesLanding(List<Block> moving, BlockFace direction) {
        for (Block block : moving) {
            if (landing(block.getX(), block.getY(), block.getZ()) || pointsIntoLanding(block, direction)) return true;
        }
        return false;
    }

    @EventHandler(ignoreCancelled = true)
    public void extend(BlockPistonExtendEvent event) {
        if (event.getBlock().getWorld() != world) return;
        if (pointsIntoLanding(event.getBlock(), event.getDirection())
                || movesLanding(event.getBlocks(), event.getDirection())) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void retract(BlockPistonRetractEvent event) {
        if (event.getBlock().getWorld() == world && movesLanding(event.getBlocks(), event.getDirection()))
            event.setCancelled(true);
    }
}
