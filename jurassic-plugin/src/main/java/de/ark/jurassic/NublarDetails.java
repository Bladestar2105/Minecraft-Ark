package de.ark.jurassic;

import static org.bukkit.Material.*;

/** Open wildlife areas, a handling gantry and a rescue berth, all off the main paths. */
final class NublarDetails {
    static void paint(Details s) {
        switch (s.id()) {
            case "nublar_brachiosaurus" -> lagoon(s);
            case "nublar_triceratops" -> fieldClinic(s);
            case "nublar_raptor_pen" -> gantry(s);
            case "nublar_rex_breakout" -> paddock(s);
            case "nublar_east_dock" -> rescueBerth(s);
        }
    }

    private static void lagoon(Details s) {
        // Carve a shallow, continuous inlet. Only evaluate the current chunk's columns.
        int left = s.painter().cx * 16 - s.site().x();
        int north = s.painter().cz * 16 - s.site().z();
        if (left > 2 || left < -76 || north > 26 || north < -49) return;
        int water = s.ground(0, 0) - 3;
        for (int x = left; x < left + 16; x++) for (int z = north; z < north + 16; z++) {
            double dx = (x + 29) / 24.0, dz = (z + 4 + 5 * Math.sin(x * .15)) / 18.0;
            double radius = dx*dx + dz*dz;
            if (radius > 1.65) continue;
            int y = s.ground(x,z);
            int shelf = Math.min(y, water + (int)Math.floor((radius - .88) * 7));
            int floor = Math.max(water - 3, shelf);
            s.box(x, floor, z, x, y + 2, z, AIR);
            s.block(x, floor, z, radius < .52 ? CLAY : radius < 1.13 ? SAND : GRASS_BLOCK);
            if (floor < water) s.box(x, floor + 1, z, x, water, z, WATER);
            double pick = Terrain.random(x,z,81);
            if (floor == water && pick < .14) s.block(x, floor + 1, z, MOSS_BLOCK);
            if (floor == water - 1 && pick < .09) s.block(x, water + 1, z, LILY_PAD);
        }
    }

    private static void fieldClinic(Details s) {
        int y = s.ground(0,0);
        // Two separate stretches of timber rail and a feed trough. The herd can pass on either side.
        for (int x = -24; x <= 24; x += 6) {
            if (x==0) continue;
            s.box(x, y-1, -14, x, y+4, -14, DARK_OAK_LOG);
            if (x==-6 || x==24) continue;
            for (int h : new int[]{1,3}) s.box(x+1,y+h,-14,x+5,y+h,-14,SPRUCE_PLANKS);
        }
        s.box(-22,y+1,-12,-12,y+2,-9,STRIPPED_SPRUCE_WOOD);
        s.box(-21,y+2,-11,-13,y+2,-10,WATER);
        for (int i=0; i<3; i++) s.box(-11+i,y+1,-11,-11+i,y+3-i,-10,HAY_BLOCK);
        // Open-sided field tent with a shallow pitched canvas roof, lamps and an examination table.
        s.box(8,y,-9,24,y,5,SPRUCE_PLANKS);
        s.box(8,y+1,-9,24,y+1,5,AIR);
        for (int x : new int[]{8,16,24}) for (int z : new int[]{-9,5}) {
            s.box(x,y+1,z,x,y+5,z,STRIPPED_DARK_OAK_LOG);
            s.block(x,y+4,z+(z<0?1:-1),SEA_LANTERN);
        }
        for (int z=-10; z<=6; z++) {
            int roof = y + 9 - Math.abs(z+2)/2;
            s.box(7,roof,z,25,roof,z,Math.abs(z+2)>6 ? GREEN_WOOL : SMOOTH_SANDSTONE);
            s.block(8,roof-1,z,SPRUCE_PLANKS);
            s.block(24,roof-1,z,SPRUCE_PLANKS);
        }
        s.box(10,y+1,-7,22,y+2,-6,SMOOTH_STONE);
        s.box(13,y+1,-2,18,y+1,0,IRON_BLOCK);
        s.box(13,y+2,-2,18,y+2,0,WHITE_CARPET);
        s.box(21,y+1,1,22,y+3,3,BARREL);
        s.box(9,y+2,-8,13,y+5,-8,WHITE_CONCRETE);
        s.box(10,y+4,-8,12,y+4,-8,RED_CONCRETE);
        s.box(11,y+3,-8,11,y+5,-8,RED_CONCRETE);
    }

    private static void paddock(Details s) {
        int y = s.ground(0,0);
        // Steel posts on concrete plinths with insulators at each cable.
        // Leave the broken section and the full width of the tour road untouched.
        for (int z=-80; z<=80; z+=10) {
            if (Math.abs(z)<20) continue;
            s.box(10,y,z-1,14,y+1,z+2,SMOOTH_STONE);
            s.box(11,y+2,z,11,y+11,z+1,POLISHED_DEEPSLATE);
            for (int h=2;h<=10;h+=2) s.block(11,y+h,z,QUARTZ_BLOCK);
            s.box(11,y+12,z,13,y+12,z+1,BLACK_CONCRETE);
            s.block(12,y+13,z,REDSTONE_BLOCK);
        }
        // A raised turnout overlooking the paddock from the opposite verge.
        for (int x : new int[]{-21,-11}) for (int z : new int[]{-36,-21})
            s.box(x,y,z,x,y+3,z,DARK_OAK_LOG);
        s.box(-22,y+4,-37,-10,y+4,-20,SPRUCE_PLANKS);
        for (int z : new int[]{-37,-20}) s.box(-22,y+5,z,-10,y+5,z,DARK_OAK_FENCE);
        for (int i=0;i<4;i++) s.box(-18,y,-16-i,-14,y+i+1,-16-i,SPRUCE_PLANKS);
        s.box(-18,y+5,-20,-14,y+5,-20,AIR);
        s.box(-22,y+5,-36,-22,y+5,-21,DARK_OAK_FENCE);
        s.box(-10,y+5,-36,-10,y+5,-21,DARK_OAK_FENCE);
    }

    private static void gantry(Details s) {
        int y = s.ground(0,0);
        // Span the existing catwalks. The south opening and the center pool remain clear.
        for (int x : new int[]{-28,28}) {
            s.box(x-1,y+9,-13,x+1,y+20,-11,POLISHED_DEEPSLATE);
            for (int i=0; i<7; i++) {
                int dx = x > 0 ? x-2-i : x+2+i;
                s.box(dx,y+13+i,-13,dx,y+14+i,-11,YELLOW_TERRACOTTA);
            }
            s.box(x-2,y+22,-13,x+2,y+22,-11,BLACK_CONCRETE);
            s.block(x,y+23,-12,SHROOMLIGHT);
        }
        s.box(-30,y+20,-13,30,y+20,-11,YELLOW_CONCRETE);
        s.box(-30,y+21,-12,30,y+21,-12,POLISHED_BLACKSTONE);
        s.box(-10,y+19,-14,-4,y+22,-10,ORANGE_TERRACOTTA);
        for (int x : new int[]{-9,-5}) for(int z : new int[]{-14,-10}) {
            s.box(x,y+7,z,x,y+18,z,IRON_BARS);
            s.block(x,y+18,z,SEA_LANTERN);
        }
        s.box(-10,y+6,-15,-4,y+6,-9,DARK_OAK_PLANKS);
        for (int x : new int[]{-9,-5}) s.box(x,y+7,-14,x,y+9,-10,IRON_BARS);
        s.box(-9,y+10,-14,-5,y+10,-10,POLISHED_DEEPSLATE);
        // Vegetation against the concrete perimeter below the high cable run.
        for (int side : new int[]{-1,1}) for (int i=0; i<6; i++) {
            int x=side*(18+i%3), z=i*5-9;
            s.box(x-2,y+1,z-2,x+2,y+2+i%3,z+2,MOSS_BLOCK);
            s.block(x,y+3+i%3,z,FLOWERING_AZALEA);
        }
        for (int side : new int[]{-1,1}) {
            int x=side*5;
            s.box(x-1,y+1,24,x+1,y+12,26,POLISHED_DEEPSLATE);
            for(int i=1;i<=5;i++) s.box(x-1,y+i*2,26,x+1,y+i*2,26,YELLOW_TERRACOTTA);
            s.block(x,y+11,27,SEA_LANTERN);
        }
        s.box(-5,y+12,24,5,y+13,26,POLISHED_DEEPSLATE);
        s.box(-4,y+11,25,4,y+11,25,IRON_BARS);
        // Glazed observation booth on the west wall, with a clear side aisle.
        s.box(-36,y+8,-6,-29,y+8,7,POLISHED_ANDESITE);
        for (int z : new int[]{-5,6}) s.box(-35,y,z,-34,y+13,z,STONE_BRICKS);
        s.box(-35,y+9,-5,-30,y+13,6,CYAN_STAINED_GLASS);
        s.box(-34,y+9,-4,-31,y+12,6,AIR);
        s.box(-37,y+14,-7,-28,y+14,8,WEATHERED_CUT_COPPER);
        s.box(-34,y+8,7,-31,y+8,10,DARK_OAK_PLANKS);
        s.box(-31,y+8,9,-28,y+8,10,DARK_OAK_PLANKS);
    }

    private static void rescueBerth(Details s) {
        int y = TerrainData.SEA + 1;
        // Flat-bottom evacuation barge alongside the western finger pier.
        for(int z=-29; z<=-6; z++) {
            int w = Math.min(5, z+30);
            s.box(-13-w,y-1,z,-13+w,y-1,z,GRAY_CONCRETE);
            s.box(-13-w,y,z,-13+w,y,z,SPRUCE_PLANKS);
            for (int side : new int[]{-1,1}) {
                s.block(-13+side*w,y,z,z%5==0 ? RED_TERRACOTTA : ORANGE_CONCRETE);
                s.block(-13+side*w,y+1,z,IRON_BARS);
            }
        }
        s.box(-17,y+1,-23,-9,y+4,-17,QUARTZ_BLOCK);
        s.box(-17,y+3,-23,-9,y+4,-17,LIGHT_BLUE_STAINED_GLASS);
        s.box(-16,y+1,-22,-10,y+4,-18,AIR);
        s.box(-14,y+1,-17,-12,y+3,-17,AIR);
        s.box(-18,y+5,-24,-8,y+5,-16,WHITE_CONCRETE);
        s.box(-13,y+6,-21,-13,y+11,-21,IRON_BARS);
        s.box(-16,y+9,-21,-10,y+9,-21,LIGHT_GRAY_CONCRETE);
        s.block(-13,y+12,-21,SEA_LANTERN);
        s.box(-20,y,-14,-18,y,-11,SMOOTH_STONE);
        s.box(-18,y+1,-14,-18,y+1,-11,AIR);
        s.box(-15,y,-5,-11,y,-4,IRON_BLOCK);
        for(int x=-15;x<=-11;x++) s.block(x,y,-5,x%2==0?YELLOW_CONCRETE:BLACK_CONCRETE);
        for (int x : new int[]{-16,-11}) {
            s.box(x,y+1,-11,x+3,y+1,-7,STRIPPED_OAK_WOOD);
            for(int z=-11; z<=-7; z+=2) s.box(x,y+2,z,x+3,y+3,z,IRON_BARS);
            s.box(x,y+4,-11,x+3,y+4,-7,DARK_OAK_PLANKS);
        }
    }
}
