package de.ark.jurassic;

import java.util.HashMap;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Rotation;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.GlowItemFrame;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.MapMeta;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;
import org.bukkit.persistence.PersistentDataType;

/** Restore locked map artwork after restart, without loading or ticketing the gate chunks. */
final class GateSign implements Listener {
    private static final String TAG = "ark_nublar_gate";
    private final ArkJurassic plugin;
    private final World world;
    private final NamespacedKey key;
    private final GateModel gate;

    GateSign(ArkJurassic plugin, World world, GateModel gate) {
        this.plugin = plugin;
        this.world = world;
        this.gate = gate;
        key = new NamespacedKey(plugin, "gate_maps");
    }

    void bind() {
        Bukkit.getPluginManager().registerEvents(this, plugin);
        for (Chunk chunk : world.getLoadedChunks()) schedule(chunk);
    }

    @EventHandler public void loaded(ChunkLoadEvent event) {
        if (event.getWorld() == world) schedule(event.getChunk());
    }

    private void schedule(Chunk chunk) {
        int cx = chunk.getX(), cz = chunk.getZ();
        if (cz != (gate.site.z()+3 >> 4) || cx < (gate.site.x()-7 >> 4) || cx > (gate.site.x()+7 >> 4)) return;
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (world.isChunkLoaded(cx,cz)) sync(chunk);
        });
    }

    private void sync(Chunk chunk) {
        Map<Location, ItemFrame> existing = new HashMap<>();
        for (var entity : chunk.getEntities())
            if (entity instanceof ItemFrame frame) existing.put(frame.getLocation().toBlockLocation(), frame);
        var storage = chunk.getPersistentDataContainer();
        int[] ids = storage.get(key, PersistentDataType.INTEGER_ARRAY);
        // Store id + 1. Map zero is valid, an unassigned slot is zero.
        if (ids == null || ids.length != gate.tiles.length) ids = new int[gate.tiles.length];
        for (int i=0; i<gate.tiles.length; i++) {
            var tile = gate.tiles[i];
            int x = gate.site.x()+tile.x(), y = gate.grade+tile.y(), z = gate.site.z()+tile.z();
            if ((x >> 4) != chunk.getX() || (z >> 4) != chunk.getZ()) continue;
            Location at = new Location(world,x,y,z);
            ItemFrame frame = existing.get(at);
            if (frame != null && !frame.getScoreboardTags().contains(TAG)) continue;
            if (!at.getBlock().isEmpty() || at.getBlock().getRelative(BlockFace.NORTH).isEmpty()) continue;
            // Dimensions can be imported without the original overworld's map data.
            // Verify the tile's world and unique centre before reusing a saved ID.
            MapView map = ids[i] == 0 ? null : Bukkit.getMap(ids[i]-1);
            if (map == null || map.getWorld() != world || map.getCenterX() != x || map.getCenterZ() != z+tile.y()) {
                map = Bukkit.createMap(world);
                map.setCenterX(x);
                map.setCenterZ(z+tile.y());
                map.setTrackingPosition(false);
                map.setUnlimitedTracking(false);
                map.setLocked(true);
                ids[i] = map.getId()+1;
            }
            if (map.getRenderers().stream().noneMatch(Artwork.class::isInstance)) {
                map.getRenderers().forEach(map::removeRenderer);
                map.addRenderer(new Artwork(tile.decode()));
            }
            ItemStack item = new ItemStack(Material.FILLED_MAP);
            MapMeta meta = (MapMeta)item.getItemMeta();
            meta.setMapView(map);
            item.setItemMeta(meta);
            if (frame == null) {
                world.spawn(at.add(.5,.5,.5), GlowItemFrame.class, f -> {
                    f.setFacingDirection(BlockFace.SOUTH,true);
                    f.setFixed(true);
                    f.setVisible(false);
                    f.setInvulnerable(true);
                    f.addScoreboardTag(TAG);
                    f.setRotation(Rotation.NONE);
                    f.setItem(item,false);
                });
            } else if (!frame.getItem().equals(item)) frame.setItem(item,false);
        }
        storage.set(key, PersistentDataType.INTEGER_ARRAY, ids);
    }

    private static final class Artwork extends MapRenderer {
        private final byte[] colors;
        private MapCanvas drawn;
        Artwork(byte[] colors) { this.colors = colors; }
        @Override @SuppressWarnings("deprecation")
        public void render(MapView map, MapCanvas canvas, Player player) {
            if (canvas == drawn) return;
            for (int i=0; i<colors.length; i++) canvas.setPixel(i%128, i/128, colors[i]);
            drawn = canvas;
        }
    }
}
