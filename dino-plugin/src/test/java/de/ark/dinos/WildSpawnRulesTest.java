package de.ark.dinos;

import java.util.HashSet;
import java.util.Set;

public final class WildSpawnRulesTest {
    public static void main(String[] args) {
        String islands = "jurassic_archipelago";
        check(WildSpawnRules.islands(islands) && !WildSpawnRules.islands("ark")
                && !WildSpawnRules.islands("jurassic_archipelago_old"), "Only the island world gets extra wildlife");
        check(WildSpawnRules.budget(true, 8) == 16 && WildSpawnRules.budget(true, 6) == 12, "Island player and nearby budgets");
        check(WildSpawnRules.budget(false, 8) == 8 && WildSpawnRules.budget(false, 6) == 6, "Other worlds retain both budgets");
        check(WildSpawnRules.budget(true, 0) == 0 && WildSpawnRules.budget(true, 32) == 32, "Disabled and maximum budgets remain bounded");
        check(WildSpawnRules.limit(6, WildSpawnRules.budget(true, 8), 64) == 64, "Island boosts respect the world cap");
        for (double direction : new double[]{0, Math.PI/2, Math.PI, -Math.PI/2}) {
            for (double side : new double[]{-1, -.25, .25, 1}) {
                double angle = WildSpawnRules.tourAngle(Math.cos(direction), Math.sin(direction), side);
                check(Math.cos(angle - direction) > .6, "Tour encounters lie ahead of the car");
                check(Math.sin(angle - direction) * Math.signum(side) > .3, "Tour encounters stay off the center line");
            }
        }
        var grassland = new HashSet<String>();
        int gallimimus = 0;
        for (int draw = 0; draw < 100; draw++) {
            String species = WildSpawnRules.species(islands, "minecraft:plains", draw);
            grassland.add(species);
            if ("gallimimus".equals(species)) gallimimus++;
            check(WildSpawnRules.species("ark", "minecraft:plains", draw).equals(WildSpawnRules.species("minecraft:plains", draw)), "Existing world keeps its wildlife mix");
            check("mosasaurus".equals(WildSpawnRules.species(islands, "minecraft:warm_ocean", draw)), "Island seas select only Mosasaurus");
            check(WildSpawnRules.species(islands, "minecraft:jungle", draw).equals(WildSpawnRules.species("minecraft:jungle", draw)), "Island forests keep their own mix");
        }
        check(gallimimus == 65, "Gallimimus dominates island grassland");
        check(grassland.equals(Set.copyOf(CareRules.SPECIES)), "All land species can occur on the open meadow");
        check(WildSpawnRules.sheltered(islands, 8192, 3072), "Meadow landing is safe");
        check(WildSpawnRules.sheltered(islands, 8200, 4925), "Visitor center portal is safe");
        check(WildSpawnRules.sheltered(islands, 8200, 4906), "Boarding bays are safe");
        check(WildSpawnRules.sheltered(islands, 8132, 5044), "Visitor wing is safe");
        check(!WildSpawnRules.sheltered(islands, 8192, 3000), "Meadow outside the landing supports wild encounters");
        check(!WildSpawnRules.sheltered(islands, 8200, 4850), "Tour leaves the protected area");
        check(!WildSpawnRules.sheltered("ark", 8200, 4925), "Island shelters have no effect in survival");
        check(WildSpawnRules.limit(0, 8, 64) == 0, "No wildlife population is created without players");
        check(WildSpawnRules.limit(2, 8, 64) == 16, "Player population sets the budget");
        check(WildSpawnRules.limit(20, 8, 64) == 64, "World hard cap bounds large servers");
        check(WildSpawnRules.limit(Integer.MAX_VALUE, 8, 64) == 64, "Counts must not overflow into negative budgets");
        check(WildSpawnRules.permits(7, 8, 5, 6), "Last available population slot is usable");
        check(!WildSpawnRules.permits(8, 8, 5, 6), "World budget is checked before each spawn");
        check(!WildSpawnRules.permits(0, 8, 6, 6), "Crowded player areas cannot accumulate dinos");
        check(WildSpawnRules.species("minecraft:deep_ocean", 0).equals("mosasaurus"), "Deep sea uses the aquatic species");
        check(WildSpawnRules.species("minecraft:river", 50) == null, "Rivers do not receive large marine animals");
        check(WildSpawnRules.species("minecraft:nether_wastes", 50) == null, "No overworld species in Nether terrain");
        check(WildSpawnRules.species("minecraft:the_end", 50) == null, "No dinosaurs in End terrain");
        check(WildSpawnRules.species("minecraft:plains", 0).equals("trex"), "Rare large predator can occur outside a habitat");
        check(!WildSpawnRules.species("minecraft:desert", 0).equals("brachiosaurus"), "Desert profile does not choose the giant grazer");
        check(WildSpawnRules.species("minecraft:plains", -1).equals(WildSpawnRules.species("minecraft:plains", 99)), "Random draw normalization stays bounded");
        System.out.println("PASS: bounded wildlife budgets and biome selection");
    }
    private static void check(boolean condition, String message) { if (!condition) throw new AssertionError(message); }
}
