package de.ark.jurassic;

import org.bukkit.Material;

import static org.bukkit.Material.*;

/** Original districts inspired by the four later expeditions. Coordinates are relative to the plaza. */
final class WorldSites {
    private final Details site;
    private final int grade;

    private WorldSites(Details site) {
        this.site = site;
        grade = site.ground(0, 0);
    }

    static void paint(Details d) {
        WorldSites district = new WorldSites(d);
        switch (d.id()) {
            case "matanceros_resort" -> district.resort();
            case "pena_evacuation" -> district.evacuation();
            case "tacano_sanctuary" -> district.sanctuary();
            case "muerta_research" -> district.research();
        }
    }

    private void box(int x, int h, int z, int x1, int h1, int z1, Material material) {
        site.box(x, grade + h, z, x1, grade + h1, z1, material);
    }

    private void block(int x, int h, int z, Material material) {
        site.block(x, grade + h, z, material);
    }

    // The south arrival and transverse avenue meet at grade. Two branches serve the outer buildings.
    private void avenues(Material paving, Material trim, Material leaves) {
        box(-5,0,-43,5,0,54,paving);
        box(-65,0,-5,65,0,5,paving);
        for (int side : new int[]{-1,1}) {
            int x = side * 43;
            box(x-3,0,-40,x+3,0,43,paving);
            box(side*5,0,6,side*5,0,54,trim);
            for (int z=10; z<=50; z+=10) {
                int a = side * 8;
                box(a-1,1,z-1,a+1,1,z+1,leaves);
                box(a,1,z,a,3,z,trim);
                block(a,4,z,SEA_LANTERN);
                block(a,5,z,trim);
            }
            for (int i=12; i<=64; i+=4) {
                block(side*i,0,-5,trim);
                block(side*i,0,5,trim);
            }
        }
    }

    private void resort() {
        avenues(SMOOTH_QUARTZ,CYAN_CONCRETE,JUNGLE_LEAVES);
        // A stepped glass atrium with quartz ribs and an illuminated suspended fossil spine.
        box(-19,0,-46,19,0,-10,SMOOTH_SANDSTONE);
        for (int x=-18; x<=18; x++) {
            int h = 19 - Math.abs(x) * 2 / 3;
            Material rib = x%6==0 ? QUARTZ_PILLAR : LIGHT_BLUE_STAINED_GLASS;
            box(x,h,-46,x,h,-10,rib);
            box(x,1,-45,x,h,-45,rib);
            if (Math.abs(x)>4) box(x,1,-11,x,h,-11,rib);
            else box(x,7,-11,x,h,-11,rib);
        }
        box(-1,20,-42,1,20,-14,SEA_LANTERN);
        box(-5,6,-13,5,6,-10,CYAN_CONCRETE);
        box(0,9,-40,0,9,-17,BONE_BLOCK);
        for (int z=-39; z<=-18; z+=3) {
            int span = Math.min(5, 2 + (z+39)/3);
            box(-span,9,z,span,9,z,BONE_BLOCK);
            for (int side : new int[]{-1,1}) {
                int x = side * span;
                box(x,6,z,x,8,z,BONE_BLOCK);
                block(x-side,6,z,BONE_BLOCK);
                box(side*18,1,z,side*18,7,z,QUARTZ_PILLAR);
                box(side*13,1,z,side*13,1,z+1,BAMBOO_MOSAIC);
            }
            if (z%9==0) box(0,10,z,0,18,z,IRON_BARS);
        }

        // Two transparent ride capsules with bucket seats flank a roofed dispatch aisle.
        box(-62,0,-43,-24,0,-11,POLISHED_ANDESITE);
        for (int x : new int[]{-61,-45,-41,-25}) {
            box(x,1,-41,x,5,-41,WHITE_CONCRETE);
            box(x,1,-13,x,5,-13,WHITE_CONCRETE);
            box(x,5,-41,x,5,-13,WHITE_CONCRETE);
        }
        box(-45,6,-41,-41,6,-13,LIGHT_BLUE_STAINED_GLASS);
        for (int z=-41; z<=-13; z+=7) box(-45,5,z,-41,5,z,BLUE_CONCRETE);
        for (int x : new int[]{-53,-33}) {
            box(x-2,0,-43,x+2,0,-11,BLUE_CONCRETE);
            for (int dx=-6; dx<=6; dx++) for (int dz=-6; dz<=6; dz++) {
                int r = dx*dx + dz*dz;
                if (r>36) continue;
                int rise = (int)Math.round(Math.sqrt(36-r));
                Material shell = dz==0 ? BLUE_CONCRETE : GLASS;
                block(x+dx,7+rise,-27+dz,shell);
                block(x+dx,7-rise,-27+dz,shell);
                if (rise<=3) box(x+dx,7-rise,-27+dz,x+dx,7+rise,-27+dz,shell);
            }
            box(x-2,2,-28,x+2,3,-26,SMOOTH_QUARTZ);
            box(x-2,4,-28,x+2,6,-28,BLUE_CONCRETE);
            block(x,4,-26,SEA_LANTERN);
        }

        // Shopping arcade and the opposite dining court, with striped awnings and inset pools.
        for (int side : new int[]{-1,1}) {
            int a = 38 * side;
            box(a-24,0,11,a+24,0,43,BAMBOO_MOSAIC);
            for (int x=a-18; x<=a+18; x+=12) {
                box(x-5,1,31,x+5,6,31,WHITE_CONCRETE);
                box(x-5,1,25,x-5,6,31,QUARTZ_PILLAR);
                box(x-5,7,23,x+5,7,32,CYAN_CONCRETE);
                box(x-4,2,30,x+4,5,30,side<0 ? BLUE_STAINED_GLASS : ORANGE_STAINED_GLASS);
                box(x-3,1,25,x+3,1,25,SMOOTH_QUARTZ);
                for (int dx=-5; dx<=5; dx++) {
                    box(x+dx,6,20,x+dx,6,23,dx%2==0 ? WHITE_CONCRETE : CYAN_CONCRETE);
                }
                block(x,6,26,SEA_LANTERN);
                box(x-3,0,14,x+3,0,16,DARK_PRISMARINE);
                box(x-2,0,15,x+2,0,15,SEA_LANTERN);
                box(x-2,1,15,x+2,1,15,LIGHT_BLUE_STAINED_GLASS);
                box(x-3,1,36,x+3,1,36,STRIPPED_BAMBOO_BLOCK);
            }
        }

        // The gallery descends beside the seats and passes below the surface of the lagoon.
        box(24,-6,-45,62,0,-11,DARK_PRISMARINE);
        box(26,-5,-43,60,-1,-24,WATER);
        box(26,0,-43,60,0,-24,AIR);
        for (int x=36; x<=60; x+=6) {
            box(x,-6,-42,x,-6,-25,PRISMARINE_BRICKS);
            for (int z=-42; z<=-25; z+=4) block(x,-6,z,SEA_LANTERN);
        }
        box(26,-5,-41,32,-2,-24,GLASS);
        box(27,-5,-40,31,-3,-23,AIR);
        for (int z=-39; z<=-23; z+=4) {
            box(27,-6,z,31,-6,z,SMOOTH_QUARTZ);
            block(29,-6,z,SEA_LANTERN);
        }
        for (int step=1; step<=6; step++) {
            int z = -16-step;
            box(27,1-step,z,31,0,z,AIR);
            box(27,-step,z,31,-step,z,SMOOTH_QUARTZ);
        }
        for (int row=0; row<5; row++) for (int x : new int[]{33,46}) {
            int end = x==33 ? 40 : 60;
            box(x,1,-21+row*2,end,row+1,-20+row*2,WHITE_CONCRETE);
            box(x,2+row,-21+row*2,end,2+row,-21+row*2,BLUE_CONCRETE);
        }
    }

    private void evacuation() {
        avenues(POLISHED_ANDESITE,ORANGE_CONCRETE,JUNGLE_LEAVES);
        // Open-ended field hospital. A red cross runs over the canvas ridge.
        box(-60,0,-43,-26,0,-10,SMOOTH_STONE);
        for (int x=-58; x<=-28; x++) {
            int height = 10 - Math.abs(x+43)/3;
            box(x,height,-42,x,height,-10,WHITE_CONCRETE);
            for (int z=-40; z<=-12; z+=7) block(x,height-1,z,STRIPPED_SPRUCE_LOG);
            if (Math.abs(x+43)<=7) {
                int radius = Math.abs(x+43)<=2 ? 8 : 2;
                box(x,height,-25-radius,x,height,-25+radius,RED_CONCRETE);
            }
        }
        for (int side : new int[]{-1,1}) {
            int edge = -43 + side*15;
            box(edge,1,-41,edge,4,-11,WHITE_CONCRETE);
            box(edge,3,-40,edge,3,-12,RED_CONCRETE);
            int x = -43 + side*10;
            for (int z=-39; z<=-15; z+=6) {
                box(x-3,1,z,x+3,1,z+2,WHITE_CONCRETE);
                box(x-3,1,z,x-2,1,z+2,LIGHT_BLUE_CONCRETE);
                box(x+3,2,z,x+3,4,z,IRON_BARS);
                block(x+3,4,z+1,SEA_LANTERN);
            }
        }

        // Two reinforced carriers with open ramps and a shared loading aisle.
        box(22,0,-46,64,0,-9,GRAY_CONCRETE);
        for (int x : new int[]{33,53}) {
            box(x-7,1,-42,x+7,8,-42,IRON_BARS);
            for (int wall : new int[]{x-7,x+7}) {
                box(wall,1,-42,wall,8,-13,IRON_BARS);
                box(wall,2,-42,wall,2,-13,IRON_BLOCK);
                box(wall,0,-12,wall,0,-8,YELLOW_CONCRETE);
            }
            box(x-7,9,-42,x+7,9,-13,GRAY_CONCRETE);
            for (int z=-41; z<=-13; z+=7) {
                for (int wall : new int[]{x-7,x+7}) {
                    box(wall,1,z,wall,9,z,POLISHED_DEEPSLATE);
                    block(wall,6,z,YELLOW_CONCRETE);
                }
                box(x-7,9,z,x+7,9,z,IRON_BLOCK);
                block(x,8,z,SEA_LANTERN);
            }
        }
        for (int z : new int[]{-39,-25,-14}) box(25,10,z,61,10,z,YELLOW_CONCRETE);

        // A mobile gantry straddles the staging pad, between the wards and transport cages.
        box(-17,0,-45,17,0,-11,POLISHED_ANDESITE);
        for (int x : new int[]{-14,14}) {
            box(x-1,1,-37,x+1,2,-15,BLACK_CONCRETE);
            for (int z : new int[]{-34,-18}) {
                box(x-1,3,z-1,x+1,13,z+1,ORANGE_CONCRETE);
                box(-15,14,z-1,15,15,z+1,ORANGE_CONCRETE);
            }
            box(x,14,-37,x,15,-15,ORANGE_CONCRETE);
        }
        for (int x : new int[]{-5,5}) {
            box(x,7,-34,x,13,-34,IRON_BARS);
            box(x,7,-18,x,13,-18,IRON_BARS);
            box(x,7,-34,x,7,-18,IRON_BLOCK);
        }
        box(-5,7,-32,5,7,-20,YELLOW_CONCRETE);

        // Two trucks stand alongside a stack of colour-coded freight containers.
        box(-63,0,11,-20,0,43,GRAY_CONCRETE);
        box(20,0,11,63,0,43,GRAY_CONCRETE);
        for (int x : new int[]{-55,-43,-31}) for (int z : new int[]{18,32}) {
            box(x-4,1,z-5,x+4,5,z+5,z==18 ? CYAN_TERRACOTTA : RED_TERRACOTTA);
            for (int dx=-4; dx<=4; dx+=4) box(x+dx,1,z-5,x+dx,5,z-5,IRON_BLOCK);
            box(x-4,6,z-5,x+4,6,z+5,GRAY_CONCRETE);
        }
        for (int x : new int[]{33,53}) {
            for (int wheel : new int[]{x-4,x+4}) for (int z : new int[]{17,23,36}) {
                box(wheel-1,1,z-1,wheel+1,3,z+1,BLACK_CONCRETE);
                box(wheel-1,2,z,wheel+1,2,z,IRON_BLOCK);
            }
            box(x-4,3,14,x+4,3,39,POLISHED_DEEPSLATE);
            box(x-4,4,14,x+4,7,24,ORANGE_CONCRETE);
            box(x-4,6,16,x+4,7,21,BLACK_STAINED_GLASS);
            box(x-4,8,16,x+4,8,21,ORANGE_CONCRETE);
            box(x-3,4,14,x+3,5,14,IRON_BARS);
            for (int edge : new int[]{x-4,x+4}) {
                block(edge,4,14,SEA_LANTERN);
                box(edge,4,26,edge,6,39,IRON_BARS);
            }
            box(x-3,4,28,x+3,6,35,STRIPPED_SPRUCE_WOOD);
        }
    }

    private void sanctuary() {
        avenues(SMOOTH_STONE,DARK_PRISMARINE,SPRUCE_LEAVES);
        // An open rotunda. A circular eave projects beyond the panoramic windows.
        for (int x=-18; x<=18; x++) {
            int radius = (int)Math.sqrt(324-x*x);
            box(x,0,-28-radius,x,0,-28+radius,SPRUCE_PLANKS);
            box(x,9,-28-radius,x,10,-28+radius,WHITE_CONCRETE);
            if (Math.abs(x)<=14) {
                int r = (int)Math.sqrt(196-x*x);
                box(x,11,-28-r,x,11,-28+r,LIGHT_BLUE_STAINED_GLASS);
                box(x,1,-28-r,x,8,-28-r,CYAN_STAINED_GLASS);
                if (Math.abs(x)>4) box(x,1,-28+r,x,8,-28+r,CYAN_STAINED_GLASS);
            }
        }
        for (int x : new int[]{-12,12}) for (int z : new int[]{-35,-21}) {
            box(x-1,1,z-1,x+1,8,z+1,SMOOTH_QUARTZ);
            box(x-1,7,z-1,x+1,7,z+1,SEA_LANTERN);
        }
        box(-6,12,-34,6,12,-22,DARK_PRISMARINE);
        box(-1,13,-29,1,14,-27,SMOOTH_QUARTZ);
        box(0,15,-28,0,17,-28,IRON_BARS);
        block(0,18,-28,WAXED_LIGHTNING_ROD);
        box(-7,1,-35,7,1,-33,DARK_PRISMARINE);
        box(-6,2,-34,6,2,-34,LIME_STAINED_GLASS);
        for (int x=-6; x<=6; x+=4) block(x,1,-34,SEA_LANTERN);

        // A vaulted amber archive and a covered magnetic transit platform share a rib pattern.
        for (int a : new int[]{-43,43}) {
            box(a-17,0,-44,a+17,0,-9,SMOOTH_STONE);
            for (int dx=-16; dx<=16; dx++) {
                int h = 13 - Math.abs(dx)/2;
                box(a+dx,h,-42,a+dx,h,-10,a<0 ? YELLOW_STAINED_GLASS : GRAY_STAINED_GLASS);
                for (int z=-42; z<=-10; z+=8) {
                    block(a+dx,h,z,WHITE_CONCRETE);
                    if (Math.abs(dx)==16) box(a+dx,1,z,a+dx,h,z,WHITE_CONCRETE);
                }
            }
        }
        for (int x : new int[]{-53,-43,-33}) for (int z : new int[]{-35,-25,-15}) {
            if (x==-43 && z==-15) continue;
            box(x-2,1,z-2,x+2,1,z+2,BLACK_CONCRETE);
            box(x-1,2,z-1,x+1,2,z+1,SEA_LANTERN);
            box(x-1,3,z-1,x+1,6,z+1,HONEY_BLOCK);
            box(x-1,7,z-1,x+1,7,z+1,YELLOW_STAINED_GLASS);
        }
        for (int x : new int[]{40,46}) box(x,0,-46,x,0,-8,IRON_BLOCK);
        box(39,1,-40,47,3,-17,WHITE_CONCRETE);
        box(39,4,-40,47,6,-17,BLACK_STAINED_GLASS);
        box(40,7,-39,46,7,-18,WHITE_CONCRETE);
        for (int z=-38; z<=-20; z+=6) box(39,4,z,47,6,z,WHITE_CONCRETE);
        for (int x : new int[]{40,46}) block(x,3,-17,SEA_LANTERN);

        // Twin alpine nurseries. Clear inspection paths run between specimen beds.
        for (int a : new int[]{-43,43}) for (int x : new int[]{a-12,a+12}) {
            box(x-7,0,12,x+7,0,45,PODZOL);
            for (int z=17; z<=41; z+=12) {
                box(x,1,z,x,9,z,SPRUCE_LOG);
                for (int h=3; h<=11; h++) {
                    int w = (12-h)/2;
                    box(x-w,h,z-w,x+w,h,z+w,SPRUCE_LEAVES);
                    if (h<=9) block(x,h,z,SPRUCE_LOG);
                }
                box(x-6,1,z-2,x-6,1,z+2,SPRUCE_PLANKS);
                block(x-6,2,z,SEA_LANTERN);
            }
        }
    }

    private void research() {
        avenues(CRACKED_STONE_BRICKS,MOSSY_STONE_BRICKS,JUNGLE_LEAVES);
        // Overgrown research hangar, with gaps in the roof glazing and four specimen vessels.
        box(-19,0,-47,19,0,-9,STONE_BRICKS);
        for (int x=-18; x<=18; x++) {
            int h = 17 - Math.abs(x)/2;
            box(x,1,-45,x,h,-45,CRACKED_STONE_BRICKS);
            if (Math.abs(x)>5) box(x,1,-11,x,h,-11,GRAY_STAINED_GLASS);
            for (int z=-46; z<=-10; z+=6) {
                box(x,h,z,x,h+1,z,WAXED_OXIDIZED_COPPER);
                if (z<-10 && (x*7+z)%13!=0) box(x,h,z+1,x,h,z+5,GRAY_STAINED_GLASS);
                if (Math.abs(x)==18) box(x,1,z,x,h,z,MOSSY_STONE_BRICKS);
            }
        }
        for (int x : new int[]{-11,11}) for (int z : new int[]{-37,-20}) {
            box(x-3,1,z-3,x+3,1,z+3,POLISHED_DEEPSLATE);
            box(x-2,2,z-2,x+2,7,z+2,LIME_STAINED_GLASS);
            box(x,2,z,x,6,z,SEA_LANTERN);
            box(x-3,8,z-3,x+3,8,z+3,WAXED_OXIDIZED_COPPER);
            box(x,9,z,x,11,z,IRON_BARS);
            box(x-3,1,z+5,x+3,1,z+5,GRAY_CONCRETE);
            box(x-2,2,z+5,x+2,2,z+5,BLACK_STAINED_GLASS);
        }

        // Two cylindrical pump tanks feed an elevated copper manifold.
        box(-63,0,-45,-23,0,-10,CRACKED_STONE_BRICKS);
        for (int a : new int[]{-54,-32}) {
            for (int dx=-8; dx<=8; dx++) {
                int r = (int)Math.sqrt(64-dx*dx);
                box(a+dx,1,-25-r,a+dx,10,-25+r,WAXED_WEATHERED_COPPER);
                for (int h : new int[]{2,9}) box(a+dx,h,-25-r,a+dx,h,-25+r,IRON_BLOCK);
            }
            box(a-2,11,-27,a+2,12,-23,WAXED_EXPOSED_COPPER);
            box(a,1,-41,a,11,-41,WAXED_EXPOSED_COPPER);
            box(a,11,-41,a,11,-27,WAXED_EXPOSED_COPPER);
        }
        box(-54,8,-26,-32,9,-24,WAXED_EXPOSED_COPPER);
        box(-45,1,-36,-41,3,-34,GRAY_CONCRETE);
        box(-44,3,-34,-42,3,-34,SEA_LANTERN);

        // Tapered relay tower and a low radio hut with a missing front wall.
        box(25,0,-45,61,0,-9,STONE_BRICKS);
        for (int h=1; h<=20; h++) {
            int r = 7-(h-1)/3;
            for (int side : new int[]{-1,1}) {
                int x = 43+side*r;
                int z = -25+side*r;
                box(x,h,-25-r,x,h,-25+r,h%3==0 ? IRON_BLOCK : IRON_BARS);
                if (h%3==0) box(43-r,h,z,43+r,h,z,IRON_BLOCK);
                else for (int dz : new int[]{-r,r}) block(x,h,-25+dz,RED_CONCRETE);
            }
        }
        box(41,21,-27,45,21,-23,IRON_BLOCK);
        block(43,22,-25,RED_CONCRETE);
        block(43,23,-25,SEA_LANTERN);
        box(32,1,-43,54,5,-43,MOSSY_STONE_BRICKS);
        for (int x : new int[]{32,54}) box(x,1,-43,x,5,-35,STONE_BRICKS);
        box(31,6,-44,55,6,-34,WAXED_OXIDIZED_COPPER);
        box(35,1,-41,51,2,-40,GRAY_CONCRETE);
        for (int x=36; x<=50; x+=3) block(x,3,-41,BLACK_STAINED_GLASS);

        // Jungle grows through the service ducts east of the filling station.
        box(23,0,12,63,0,45,MOSSY_STONE_BRICKS);
        for (int z=15; z<=43; z+=7) {
            for (int x : new int[]{27,59}) {
                box(x-1,1,z-1,x+1,5,z+1,CRACKED_STONE_BRICKS);
                box(x-3,5,z-2,x+2,6,z+2,JUNGLE_LEAVES);
                box(x-2,2,z+1,x-2,5,z+1,JUNGLE_LEAVES);
            }
            box(27,6,z,59,6,z,WAXED_OXIDIZED_COPPER);
            block(43,5,z,SEA_LANTERN);
        }

        fillingStation();
    }

    private void fillingStation() {
        box(-63,0,11,-23,0,46,CRACKED_STONE_BRICKS);
        box(-59,1,27,-27,6,44,SMOOTH_STONE);
        box(-58,1,28,-28,6,43,AIR);
        box(-58,2,27,-28,5,27,CYAN_STAINED_GLASS);
        box(-45,1,27,-41,5,27,AIR);
        box(-60,7,25,-26,7,45,WAXED_OXIDIZED_COPPER);
        box(-60,8,25,-26,8,25,ORANGE_CONCRETE);
        box(-58,7,28,-54,9,38,JUNGLE_LEAVES);
        // Glass-fronted refrigerator cases, stocked shelves and check-out desk.
        for (int x : new int[]{-55,-49,-37,-31}) {
            box(x-2,1,41,x+2,5,43,IRON_BLOCK);
            box(x-1,2,42,x+1,4,42,SEA_LANTERN);
            box(x-1,2,41,x+1,4,41,LIGHT_BLUE_STAINED_GLASS);
            box(x+1,2,40,x+1,3,40,IRON_BARS);
        }
        for (int x : new int[]{-54,-49,-37,-32}) {
            box(x,1,32,x,3,37,BOOKSHELF);
            block(x,6,34,SEA_LANTERN);
        }
        box(-39,1,29,-32,1,30,POLISHED_ANDESITE);
        block(-38,2,30,BLACK_CONCRETE);
        // Pump islands leave a clear lane from the road to the shop door.
        box(-60,7,12,-26,7,23,WHITE_CONCRETE);
        box(-60,8,12,-26,8,23,ORANGE_CONCRETE);
        for (int x : new int[]{-52,-34}) {
            box(x-2,1,14,x+2,1,21,SMOOTH_STONE);
            box(x,2,17,x,6,18,IRON_BLOCK);
            for (int z : new int[]{15,20}) {
                box(x-1,2,z,x+1,4,z,RED_CONCRETE);
                block(x,3,z,BLACK_STAINED_GLASS);
                box(x+2,2,z,x+2,4,z,IRON_BARS);
                block(x,6,z,SEA_LANTERN);
            }
        }
    }
}
