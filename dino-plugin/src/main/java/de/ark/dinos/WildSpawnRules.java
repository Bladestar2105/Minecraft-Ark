package de.ark.dinos;

import java.util.Locale;

/** Bounded population policy; world/claim/block access stays in the Bukkit controller. */
final class WildSpawnRules {
    private static final String ISLANDS = "jurassic_archipelago";

    static boolean islands(String world) { return ISLANDS.equals(world); }

    static int budget(boolean islands, int configured) {
        return islands ? Math.min(32, configured * 2) : configured;
    }

    // Sample ahead on either side of the road, independently of where riders look.
    static double tourAngle(double dx, double dz, double side) {
        return Math.atan2(dz, dx) + Math.copySign(Math.toRadians(20 + 30 * Math.abs(side)), side);
    }

    static int limit(int players, int perPlayer, int hardLimit) {
        return (int) Math.min(Math.max(0, hardLimit), Math.max(0L, players) * Math.max(0L, perPlayer));
    }

    static boolean permits(int population, int limit, int nearby, int nearbyLimit) {
        return population >= 0 && population < limit && nearby >= 0 && nearby < nearbyLimit;
    }

    // Cover ArkJurassic's meadow landing, tour bays and visitor center, with room for large models.
    static boolean sheltered(String world, int x, int z) {
        return ISLANDS.equals(world) && (Math.abs(x - 8192) <= 36 && Math.abs(z - 3072) <= 36
                || Math.abs(x - 8200) <= 80 && z >= 4889 && z <= 5076);
    }

    static String species(String world, String biome, int draw) {
        if (ISLANDS.equals(world) && biome != null && (biome.contains("plains") || biome.contains("savanna"))) {
            int roll = Math.floorMod(draw, 100);
            // Spread the remaining 35 draws over the full land mix, including the low rolls.
            return roll < 65 ? "gallimimus" : species(biome, (roll - 65) * 100 / 35);
        }
        return species(biome, draw);
    }

    static String species(String biome, int draw) {
        if (biome == null) return null;
        String name = biome.toLowerCase(Locale.ROOT);
        if (name.contains("ocean")) return "mosasaurus";
        if (name.contains("river") || name.contains("nether") || name.contains("the_end") || name.contains("end_")
                || name.contains("basalt") || name.contains("soul_sand") || name.contains("crimson") || name.contains("warped")
                || name.contains("void")) return null;
        int roll = Math.floorMod(draw, 100);
        if (name.contains("desert") || name.contains("badlands")) {
            return roll < 35 ? "dilophosaurus" : roll < 60 ? "velociraptor" : roll < 85 ? "stegosaurus" : "pteranodon";
        }
        if (name.contains("peak") || name.contains("mountain") || name.contains("beach") || name.contains("slope")) {
            return roll < 70 ? "pteranodon" : "velociraptor";
        }
        return roll < 8 ? "trex" : roll < 24 ? "velociraptor" : roll < 38 ? "dilophosaurus"
                : roll < 58 ? "triceratops" : roll < 76 ? "stegosaurus" : roll < 90 ? "brachiosaurus" : "pteranodon";
    }
}
