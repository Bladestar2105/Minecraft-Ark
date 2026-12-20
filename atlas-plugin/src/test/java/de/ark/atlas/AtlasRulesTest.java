package de.ark.atlas;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class AtlasRulesTest {
    public static void main(String[] args) {
        AtlasRules.Layout archipelago = new AtlasRules.Layout(4096, -2048, 16384, List.of(1, 4, 8));
        AtlasRules.Window large = AtlasRules.window(archipelago, 1, 0, 0);
        check(large.equals(new AtlasRules.Window(4096, -2048, 32768)), "each world has its own origin and extent");
        check(AtlasRules.window(archipelago, 4, 30000, -30000).equals(new AtlasRules.Window(16384, -14336, 8192)), "new world zoom clamps to its own border");
        check(AtlasRules.sourceIndex(archipelago, large, 0, true, 1024) == 4, "custom origin does not offset PNG sampling");
        check(AtlasRules.sourceIndex(archipelago, large, 127, false, 1024) == 1020, "custom world southern sample");
        AtlasRules.Layout islands = new AtlasRules.Layout(0, 0, 16384, List.of(1, 4, 8, 16, 32));
        check(AtlasRules.restoreZoom(islands, 32) == 32, "a saved island zoom survives a new session");
        check(AtlasRules.restoreZoom(AtlasRules.LEGACY, 32) == 1, "removed zoom falls back to the overview");
        check(AtlasRules.restoreZoom(islands, 0) == 1, "invalid saved zoom cannot break the map");
        check(AtlasRules.stepZoom(islands, 16, false) == 32 && AtlasRules.stepZoom(islands, 32, false) == 32,
                "repeated zoom in never jumps back to overview");
        check(AtlasRules.stepZoom(islands, 32, true) == 16 && AtlasRules.stepZoom(islands, 1, true) == 1,
                "zoom out is deliberate and bounded");
        AtlasRules.Window tour = AtlasRules.viewWindow(islands, 32, null, true, 8200, 4916);
        check(tour.span() == 1024 && AtlasRules.viewWindow(islands, 32, tour, true, 8344, 5076).span() == 1024,
                "moving the map keeps the scale");
        check(AtlasRules.viewWindow(islands, 32, tour, false, 50, 80).equals(tour),
                "a portal does not replace the last view with another world's coordinates");
        check(AtlasRules.viewWindow(archipelago, 8, null, false, 50, 80).equals(new AtlasRules.Window(4096, -2048, 4096)),
                "a foreign atlas after login keeps its zoom without a player position");
        check(AtlasRules.atlasMatches(null, "ark"), "old unqualified atlas still belongs to ark");
        check(!AtlasRules.atlasMatches(null, "jurassic_archipelago"), "old atlas never satisfies new world starter");
        check(!AtlasRules.atlasMatches("ark", "jurassic_archipelago"), "foreign atlas is not a local atlas");
        check(AtlasRules.atlasMatches("jurassic_archipelago", "jurassic_archipelago"), "world identity is explicit");
        for (List<Integer> zooms : List.of(List.of(4, 8), List.of(1, 1), List.of(1, 0), List.of(1, 3))) {
            boolean rejected = false;
            try { new AtlasRules.Layout(0, 0, 16384, zooms); } catch (IllegalArgumentException expected) { rejected = true; }
            check(rejected, "invalid or fractional zoom spans rejected");
        }
        AtlasRules.Window overview = AtlasRules.window(1, 7000, -8000);
        check(overview.equals(new AtlasRules.Window(0, 0, 20480)), "overview covers the whole world");
        AtlasRules.Window edge = AtlasRules.window(4, 10239, -10239);
        check(edge.equals(new AtlasRules.Window(7680, -7680, 5120)), "region stays inside the border");
        check(AtlasRules.window(8, 39, -39).equals(new AtlasRules.Window(40, -40, 2560)), "local center snaps to a map pixel");
        check(AtlasRules.stepZoom(AtlasRules.LEGACY, 1, false) == 4 && AtlasRules.stepZoom(AtlasRules.LEGACY, 8, false) == 8,
                "main world has its own zoom limits");
        AtlasRules.ZoomClick clicks = new AtlasRules.ZoomClick();
        check(clicks.accept(0), "first click is immediate");
        for (int tick = 4; tick <= 80; tick += 4)
            check(!clicks.accept(tick), "holding use cannot cycle through further zooms");
        check(!clicks.accept(87) && clicks.accept(95), "a new click needs eight quiet ticks since the last repeat");
        check(new AtlasRules.ZoomClick().accept(95), "another atlas starts independently");
        AtlasRules.Markers markers = new AtlasRules.Markers();
        check(markers.icon(0, 0), "reserve the player arrow before placing landmarks");
        check(!markers.icon(12, 0) && !markers.caption(0, -16), "nothing covers the arrow");
        check(markers.icon(48, 0) && markers.caption(48, 0), "a marker accepts its own name below it");
        check(markers.icon(70, 0) && !markers.caption(70, 0), "separate icons may have colliding labels");
        check(!markers.icon(48, 19) && markers.icon(48, 40), "icons respect existing captions");
        check(!markers.caption(120, 35) && !markers.caption(10, 112), "captions cannot leave the native map");
        check(AtlasRules.mapColor(0xff000000, 0, 0) == 0xff000000, "a surveyed black pixel stays black");
        check(AtlasRules.mapColor(0xff08ab23, 16, 8) == 0xff08ab23, "grid leaves real terrain colors intact");
        check(AtlasRules.mapColor(0, 3, 5) != 0 && AtlasRules.mapColor(0, 3, 5) != AtlasRules.mapColor(0, 16, 5),
                "unknown pixels show chart paper and a survey grid");
        check(AtlasRules.sourceIndex(overview, 0, true, 1024) == 4, "northwest pixel samples its actual center");
        check(AtlasRules.sourceIndex(overview, 127, false, 1024) == 1020, "south is the bottom row");
        check(AtlasRules.cursor(overview, 0, true) == 0, "origin is the map center");
        check(AtlasRules.cursor(overview, -10240, false) == -128, "north border is the top edge");
        check(AtlasRules.cursor(overview, 10240, true) == 127, "positive border never overflows signed byte");
        check(!overview.contains(11000, 0), "hide sites outside this view");
        check(AtlasRules.direction(0) == 0 && AtlasRules.direction(90) == 4 && AtlasRules.direction(-90) == 12, "arrow follows Minecraft yaw");
        check(AtlasRules.autoGrant(true, false, false, true, true) == AtlasRules.Grant.GIVE, "first eligible join grants one atlas");
        check(AtlasRules.autoGrant(true, false, true, true, true) == AtlasRules.Grant.RECORD, "existing atlas records ownership without duplication");
        check(AtlasRules.autoGrant(true, false, false, false, true) == AtlasRules.Grant.GIVE_LOCAL, "missing terrain gives a real local map while atlas stays pending");
        check(AtlasRules.autoGrant(true, false, false, true, false) == AtlasRules.Grant.WAIT, "full inventory keeps starter pending without dropping");
        check(AtlasRules.autoGrant(true, true, false, true, true) == AtlasRules.Grant.NONE, "returning to ark never grants another starter");
        check(AtlasRules.autoGrant(false, false, false, true, true) == AtlasRules.Grant.NONE, "other worlds never grant starter maps");
        check(AtlasRules.canRequest(true, true), "Survival in ark can request an atlas");
        check(!AtlasRules.canRequest(true, false), "Creative in ark cannot request an atlas");
        check(!AtlasRules.canRequest(false, true), "Survival in another world cannot request an atlas");
        check(AtlasRules.autoGrant(true, false, true, false, true) == AtlasRules.Grant.RECORD_LOCAL, "an existing ordinary map prevents duplicate local starter");
        check(AtlasRules.autoGrant(true, true, false, false, true) == AtlasRules.Grant.NONE, "recorded local starter does not repeat on world switches");
        check(AtlasRules.autoGrant(true, false, false, false, false) == AtlasRules.Grant.WAIT, "full inventory prevents local map overwrite/drop");
        check(AtlasRules.autoGrant(false, false, false, false, true) == AtlasRules.Grant.NONE, "Creative never receives a local map");
        check(AtlasRules.autoGrant(true, false, false, true, true) == AtlasRules.Grant.GIVE, "local ownership never marks the separate full atlas grant completed");
        check(LeaderboardRules.rank(Map.of("Low", 3, "High", 12, "Middle", 7)).equals(List.of(
            new LeaderboardRules.Entry("High", 12), new LeaderboardRules.Entry("Middle", 7),
            new LeaderboardRules.Entry("Low", 3))), "leaderboard sorts points descending");
        check(LeaderboardRules.rank(Map.of("zed", 5, "Bob", 5, "alice", 5)).equals(List.of(
            new LeaderboardRules.Entry("alice", 5), new LeaderboardRules.Entry("Bob", 5),
            new LeaderboardRules.Entry("zed", 5))), "equal points sort by case-insensitive name");
        check(LeaderboardRules.rank(Map.of("Zero", 0, "Max", Integer.MAX_VALUE, "Min", Integer.MIN_VALUE)).equals(List.of(
            new LeaderboardRules.Entry("Max", Integer.MAX_VALUE), new LeaderboardRules.Entry("Zero", 0),
            new LeaderboardRules.Entry("Min", Integer.MIN_VALUE))), "zero and integer extremes retain their points without overflow");
        Map<String, Integer> aliases = new LinkedHashMap<>();
        aliases.put("alice", 9);
        aliases.put("Alice", 3);
        aliases.put("ALICE", 5);
        check(LeaderboardRules.rank(aliases).equals(List.of(new LeaderboardRules.Entry("ALICE", 9))),
            "name aliases collapse with maximum points and deterministic spelling");
        Map<String, Integer> reversedAliases = new LinkedHashMap<>();
        reversedAliases.put("ALICE", 5);
        reversedAliases.put("Alice", 3);
        reversedAliases.put("alice", 9);
        check(LeaderboardRules.rank(aliases).equals(LeaderboardRules.rank(reversedAliases)),
            "alias output does not depend on input iteration order");
        check(LeaderboardRules.rank(Map.of()).isEmpty(), "an empty roster has no leaderboard entries");
        check(aliases.equals(Map.of("alice", 9, "Alice", 3, "ALICE", 5)), "ranking never changes the input map");
        check(LeaderboardRules.rank(Map.of(".Bedrock", 2, "Player One", 1)).equals(List.of(
            new LeaderboardRules.Entry(".Bedrock", 2), new LeaderboardRules.Entry("Player One", 1))),
            "real player names with dots or spaces remain intact");
        boolean immutable = false;
        try {
            LeaderboardRules.rank(aliases).add(new LeaderboardRules.Entry("Other", 1));
        } catch (UnsupportedOperationException expected) {
            immutable = true;
        }
        check(immutable, "ranked entries are immutable");
        System.out.println("AtlasRulesTest: all checks passed");
    }
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
}
