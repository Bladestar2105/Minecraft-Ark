package de.ark.jurassic;

import static org.bukkit.Material.*;

/** Original outposts on the four outer islands. All passages remain open to wildlife. */
final class IslandDetails {
    static void paint(Details s) {
        switch (s.id()) {
            case "matanceros_bay" -> lagoon(s);
            case "muerta_mangrove_station" -> expedition(s);
            case "tacano_basin_trail" -> {
                crossing(s);
                observationDeck(s);
            }
            case "pena_cliff_landing" -> rescue(s);
        }
    }

    private static void lagoon(Details s) {
        // The west finger pier continues into a ribbed glass gallery over the water.
        s.box(-30,64,-51,-14,64,-26,DARK_PRISMARINE);
        s.box(-28,64,-50,-16,64,-26,BAMBOO_MOSAIC);
        for (int z=-50;z<=-26;z+=6) {
            for (int x : new int[]{-29,-15}) {
                s.box(x,60,z,x,63,z,PRISMARINE_BRICKS);
                s.box(x,65,z,x,70,z,SMOOTH_QUARTZ);
                s.block(x,69,z,SEA_LANTERN);
            }
            if (z<-26) {
                s.box(-28,64,z+1,-25,64,z+5,LIGHT_BLUE_STAINED_GLASS);
                s.box(-19,64,z+1,-16,64,z+5,LIGHT_BLUE_STAINED_GLASS);
                // Raked seats face the open western pen. Leave the glass floor and aisles clear.
                for (int row=0; row<4; row++) {
                    int x=-24+row;
                    s.box(x,65,z+1,x,65+row,z+4,STRIPPED_BAMBOO_BLOCK);
                    s.box(x,65+row,z+1,x,65+row,z+4,BLUE_CONCRETE);
                }
            }
        }
        for (int x=-7;x<=7;x++) {
            int roof=74-Math.max(0,Math.abs(x)-3);
            s.box(x-22,roof,-51,x-22,roof,-25,LIGHT_BLUE_STAINED_GLASS);
            s.box(x-22,65,-50,x-22,roof-1,-50,GLASS);
            for (int z=-50;z<=-26;z+=6) s.box(x-22,roof,z,x-22,roof+1,z,SMOOTH_QUARTZ);
        }
        for (int x : new int[]{-29,-15}) {
            s.box(x,65,-49,x,65,-27,CYAN_CONCRETE);
            for (int z=-49;z<-26;z+=6) s.box(x,66,z,x,69,z+4,GLASS);
        }
        // Segmented sea fence with a wide opening to the north.
        for (int i=0;i<8;i++) {
            int x=-30-6*Math.min(i,4), z=-26-6*Math.max(0,i-4);
            if (i<4) s.box(x-6,64,z,x,65,z,IRON_BARS);
            else s.box(x,64,z-6,x,65,z,IRON_BARS);
            s.box(x-1,60,z-1,x+1,66,z+1,PRISMARINE_BRICKS);
            s.box(x-1,66,z-1,x+1,66,z+1,YELLOW_CONCRETE);
            s.block(x,67,z,SEA_LANTERN);
        }
        s.box(-55,60,-51,-53,66,-49,PRISMARINE_BRICKS);
        s.block(-54,67,-50,SEA_LANTERN);
    }

    private static void expedition(Details s) {
        // A stepped bow, raised wheelhouse, radar and an open stern work deck.
        for (int z=-36;z<=-7;z++) {
            int w=Math.min(5,1+(z+36)/2);
            s.box(11-w,62,z,11+w,63,z,GRAY_CONCRETE);
            s.box(11-w,64,z,11+w,64,z,STRIPPED_SPRUCE_WOOD);
            for (int side : new int[]{-1,1}) {
                int x=11+side*w;
                s.block(x,63,z,z%7==0 ? TERRACOTTA : RED_TERRACOTTA);
                s.block(x,64,z,z%7==0 ? EXPOSED_CUT_COPPER : WHITE_CONCRETE);
                s.block(x,65,z,IRON_BARS);
                if (w==5 && z%5==0) s.box(x+side,63,z,x+side,64,z,BLACK_CONCRETE);
            }
        }
        s.box(10,65,-36,12,65,-36,IRON_BARS);
        s.box(8,65,-26,14,66,-18,WHITE_CONCRETE);
        s.box(8,67,-26,14,69,-18,CYAN_STAINED_GLASS);
        s.box(9,65,-25,13,69,-19,AIR);
        s.box(10,65,-18,12,68,-18,AIR);
        for (int x : new int[]{8,14}) for (int z : new int[]{-26,-22,-18})
            s.box(x,67,z,x,69,z,SMOOTH_QUARTZ);
        s.box(7,70,-27,15,70,-17,WHITE_CONCRETE);
        s.box(9,71,-25,13,71,-20,ORANGE_CONCRETE);
        s.box(11,72,-23,11,77,-23,IRON_BARS);
        s.box(8,75,-23,14,75,-23,WHITE_CONCRETE);
        s.block(11,78,-23,REDSTONE_BLOCK);
        s.box(16,65,-16,16,65,-14,AIR);
        s.box(17,64,-16,19,64,-14,SPRUCE_PLANKS);
        s.box(13,65,-12,15,66,-9,WAXED_OXIDIZED_CUT_COPPER);
        // Sampler on a cable clear of the port gunwale.
        s.box(7,65,-12,8,72,-11,YELLOW_CONCRETE);
        s.box(0,72,-12,9,73,-11,YELLOW_CONCRETE);
        for (int i=1;i<=4;i++) s.block(7-i,68+i,-12,BLACK_CONCRETE);
        s.box(1,68,-12,1,71,-12,IRON_BARS);
        s.box(0,64,-13,2,67,-11,SMOOTH_STONE);
        s.box(0,65,-13,2,66,-11,LIME_STAINED_GLASS);
        s.box(1,65,-12,1,66,-12,SEA_LANTERN);
    }

    private static void crossing(Details s) {
        // Wildlife walks east-west on a shallow planted grade. Traffic passes below.
        for (int x=-23;x<=23;x++) {
            int distance=Math.abs(x);
            int top=78-Math.max(0,(distance-6)/2);
            int base=distance<6 ? 76 : distance==6 ? 75 : distance==7 ? 74 : 70;
            s.box(x,base,24,x,top,36,STONE_BRICKS);
            if (distance>=8) {
                for (int z=24;z<=36;z++) {
                    int ground=s.ground(x,z);
                    if (ground<base) s.box(x,ground,z,x,base-1,z,ANDESITE);
                }
            }
            s.box(x,top,24,x,top,36,GRASS_BLOCK);
            for (int z : new int[]{24,36}) {
                s.block(x,base,z,POLISHED_DEEPSLATE);
                s.block(x,top+1,z,MOSS_BLOCK);
                if ((x+z)%3==0) s.block(x,top+2,z,FLOWERING_AZALEA);
            }
            int trail=30+(int)Math.round(1.7*Math.sin(x*.31));
            s.box(x,top,trail-1,x,top,trail+1,distance%4==0 ? ROOTED_DIRT : COARSE_DIRT);
        }
        for (int x : new int[]{-8,8}) {
            s.box(x,70,23,x,76,23,POLISHED_ANDESITE);
            for (int y=71;y<=75;y+=2) s.block(x,y,23,YELLOW_CONCRETE);
            s.box(x,70,37,x,76,37,POLISHED_ANDESITE);
            for (int y=71;y<=75;y+=2) s.block(x,y,37,YELLOW_CONCRETE);
        }
        s.box(-6,77,24,6,77,24,WAXED_WEATHERED_CUT_COPPER);
        s.box(-6,77,36,6,77,36,WAXED_WEATHERED_CUT_COPPER);
        for (int z : new int[]{26,34}) s.box(-2,76,z,2,76,z,SEA_LANTERN);
        // Paired trail cameras look along the crossing.
        for (int side : new int[]{-1,1}) {
            // Both banks drop into the side channels. Curve back to dry land
            // north of the span and retain the outside edge above the water.
            for (int i=24;i<=28;i++) for (int z=21;z<=36;z++) {
                int dx=side*i;
                int ground=s.ground(dx,z);
                if (ground<70) s.box(dx,ground,z,dx,69,z,ANDESITE);
                boolean path=i<=26 && z<=31;
                s.block(dx,70,z,path ? COARSE_DIRT : GRASS_BLOCK);
                s.box(dx,71,z,dx,75,z,AIR);
                if (i==28 || z==36) s.box(dx,71,z,dx,72,z,MOSS_BLOCK);
            }
            int x=side*12,z=30-side*5;
            s.box(x,76,z,x,79,z,DARK_OAK_LOG);
            s.block(x,80,z,GRAY_CONCRETE);
            s.block(x-side,80,z,BLACK_CONCRETE);
        }
    }

    private static void observationDeck(Details s) {
        // A lantern-lit lookout on a single pier, out over the side channel.
        for (int x=13;x<=15;x++) for (int z=43;z<=45;z++)
            s.box(x,s.ground(x,z),z,x,77,z,POLISHED_DEEPSLATE);
        for (int z=-5;z<=5;z++) {
            int r=Math.min(5,8-Math.abs(z));
            s.box(14-r,78,44+z,14+r,78,44+z,SPRUCE_PLANKS);
            s.box(14-r,84,44+z,14+r,84,44+z,WAXED_WEATHERED_CUT_COPPER);
            for (int side : new int[]{-1,1}) s.block(14+side*r,79,44+z,IRON_BARS);
        }
        for (int x : new int[]{11,17}) for (int z : new int[]{39,49}) {
            s.box(x,79,z,x,83,z,STRIPPED_DARK_OAK_LOG);
            s.block(x,83,z,SHROOMLIGHT);
        }
        s.box(11,79,49,17,79,49,IRON_BARS);
        for (int i=0;i<4;i++) {
            s.box(13,75+i,36+i,15,75+i,36+i,SPRUCE_PLANKS);
            s.box(13,76+i,36+i,15,78+i,36+i,AIR);
        }
    }

    private static void rescue(Details s) {
        // Vaulted rescue shelter beyond the helipad rim, open on its south side.
        int y=s.ground(0,0);
        s.box(0,y,-32,7,y,-24,GRAVEL);
        s.box(4,y,-43,30,y,-25,POLISHED_ANDESITE);
        for (int x=4;x<=30;x++) {
            int roof=y+11-Math.max(0,Math.abs(x-17)-7);
            s.box(x,y+1,-43,x,roof,-43,WHITE_CONCRETE);
            s.box(x,roof,-44,x,roof,-24,WHITE_CONCRETE);
            for (int z : new int[]{-43,-35,-26}) s.box(x,roof,z,x,roof+1,z,ORANGE_CONCRETE);
        }
        for (int x : new int[]{4,30}) {
            s.box(x,y+1,-42,x,y+5,-25,LIGHT_GRAY_CONCRETE);
            for (int z : new int[]{-41,-33}) s.box(x,y+2,z,x,y+4,z+5,LIGHT_BLUE_STAINED_GLASS);
        }
        for (int x : new int[]{8,26}) {
            s.box(x,y+1,-26,x,y+8,-26,ORANGE_CONCRETE);
            s.block(x,y+7,-25,SEA_LANTERN);
            s.box(x-2,y+1,-42,x+2,y+3,-40,RED_CONCRETE);
            s.box(x-2,y+2,-40,x+2,y+2,-40,WHITE_CONCRETE);
        }
        s.box(8,y+9,-26,26,y+9,-26,POLISHED_DEEPSLATE);
        for (int x : new int[]{11,22}) {
            for (int z : new int[]{-36,-31}) s.box(x,y+1,z,x+2,y+1,z,IRON_BLOCK);
            s.box(x,y+2,-36,x+2,y+2,-31,ORANGE_WOOL);
            s.box(x,y+3,-36,x+2,y+3,-36,WHITE_WOOL);
            s.box(x,y+8,-26,x+2,y+8,-26,SEA_LANTERN);
        }
        s.box(31,y,-32,34,y+2,-29,STONE_BRICKS);
        s.box(32,y+3,-31,32,y+21,-31,IRON_BARS);
        for (int h : new int[]{12,18}) s.box(29,y+h,-31,35,y+h,-31,ORANGE_CONCRETE);
        s.block(32,y+22,-31,REDSTONE_BLOCK);
    }
}
