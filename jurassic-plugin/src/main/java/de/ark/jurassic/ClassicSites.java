package de.ark.jurassic;

import org.bukkit.Material;
import static org.bukkit.Material.*;

/** Walkable, original field sites for the three classic island expeditions. */
final class ClassicSites {
    static void paint(Details d) {
        switch (d.id()) {
            case "nublar_perimeter" -> perimeter(d, d.ground(0, 0));
            case "sorna_high_hide" -> highHide(d, d.ground(0, 0));
            case "sorna_refuge" -> refuge(d, d.ground(0, 0));
        }
    }

    private static void trails(Details d, int y, int west, int east) {
        d.box(-2,y,-31,2,y,40,COARSE_DIRT);
        d.box(west-1,y,15,east+1,y,17,ROOTED_DIRT);
        d.box(-1,y,-31,1,y,40,GRAVEL);
        for (int x : new int[]{west,east}) {
            d.box(x-1,y,0,x+1,y,14,COARSE_DIRT);
            d.box(x-2,y+1,19,x-2,y+2,19,DARK_OAK_LOG);
            d.block(x-2,y+3,19,SHROOMLIGHT);
        }
        // Break up the clearing edge with staggered hummocks and young ferns.
        for (int side : new int[]{-1,1}) for (int i=0; i<7; i++) {
            int x=side*(40+i%3*2), z=-34+11*i;
            d.box(x-3,y,z-1,x+3,y,z+1,PODZOL);
            d.box(x-2,y+1,z-1,x+2,y+1,z+1,MOSS_BLOCK);
            d.box(x-1,y+2,z,x+1,y+2,z,MOSSY_COBBLESTONE);
            d.block(x+2,y+2,z,FERN);
            d.block(x-2,y+2,z+1,AZALEA);
        }
    }

    // Three clear cells across. The outer stringers double as guardrails.
    private static void steps(Details d, int x, int y, int front, int rise, Material tread, Material edge) {
        for (int h=1; h<=rise; h++) {
            int z=front+rise-h+1;
            d.box(x-1,y+h-1,z,x+1,y+h,z,tread);
            for (int dx : new int[]{-2,2}) d.box(x+dx,y+h-1,z,x+dx,y+h+1,z,edge);
        }
    }

    private static void crown(Details d, int x, int y, int z, int radius, Material leaves) {
        for (int dy=-2; dy<=2; dy++) for (int dz=-radius; dz<=radius; dz++) {
            int span=radius*radius - dz*dz - 4*dy*dy;
            if (span < 0) continue;
            int w=(int)Math.sqrt(span);
            d.box(x-w,y+dy,z+dz,x+w,y+dy,z+dz,leaves);
        }
    }

    private static void perimeter(Details d, int y) {
        trails(d,y,-21,23);
        // Long cable runs terminate on either side of a clear inspection lane.
        for (int side : new int[]{-1,1}) {
            for (int h=2; h<=10; h+=2)
                d.box(side*25-20,y+h,-27,side*25+20,y+h,-27,GRAY_CONCRETE);
            for (int i=5; i<=45; i+=10) {
                int x=side*i;
                d.box(x-1,y,-28,x+1,y+1,-26,SMOOTH_STONE);
                d.box(x,y+2,-28,x,y+11,-28,POLISHED_DEEPSLATE);
                for (int h=2; h<=10; h+=2) d.block(x,y+h,-27,QUARTZ_BLOCK);
                d.block(x,y+12,-28,RED_STAINED_GLASS);
                d.block(x,y+11,-28,SHROOMLIGHT);
            }
        }
        d.box(-5,y+11,-27,5,y+11,-27,YELLOW_CONCRETE);
        for (int x=-4; x<=4; x+=2) if (x!=0) d.block(x,y+11,-27,BLACK_CONCRETE);

        // Raised service cabin with cross bracing, a wraparound balcony and a radio aerial.
        for (int x : new int[]{18,28}) for (int z : new int[]{-23,-15}) {
            d.box(x-1,y,z-1,x+1,y+1,z+1,STONE_BRICKS);
            d.box(x,y+2,z,x,y+12,z,POLISHED_DEEPSLATE);
        }
        for (int i=0; i<=8; i++) for (int x : new int[]{18,28}) {
            d.box(x,y+2+i,-23+i,x,y+3+i,-23+i,POLISHED_ANDESITE);
            d.box(x,y+2+i,-15-i,x,y+3+i,-15-i,POLISHED_ANDESITE);
        }
        d.box(17,y+12,-24,29,y+12,-14,POLISHED_ANDESITE);
        for (int x : new int[]{17,29}) d.box(x,y+13,-24,x,y+13,-14,IRON_BARS);
        for (int z : new int[]{-24,-14}) d.box(18,y+13,z,28,y+13,z,IRON_BARS);
        d.box(22,y+13,-14,24,y+13,-14,AIR);
        d.box(19,y+13,-22,27,y+17,-16,CYAN_STAINED_GLASS);
        d.box(19,y+13,-22,27,y+13,-16,GRAY_CONCRETE);
        d.box(20,y+13,-21,26,y+17,-17,AIR);
        d.box(22,y+13,-16,24,y+16,-16,AIR);
        d.box(20,y+13,-21,26,y+13,-21,DARK_OAK_PLANKS);
        d.block(21,y+14,-21,CARTOGRAPHY_TABLE);
        d.box(18,y+18,-23,28,y+18,-15,DEEPSLATE_TILES);
        d.box(19,y+19,-22,27,y+19,-16,WAXED_WEATHERED_CUT_COPPER);
        d.block(23,y+18,-19,SEA_LANTERN);
        d.box(26,y+20,-21,26,y+24,-21,IRON_BARS);
        d.block(26,y+25,-21,REDSTONE_BLOCK);
        steps(d,23,y,-14,12,SPRUCE_PLANKS,POLISHED_DEEPSLATE);

        // A sleeping ledge tucked between the trunk and two spreading boughs.
        for (int side : new int[]{-1,1}) {
            for (int i=1; i<=9; i++) {
                int x=-21+i*side;
                d.box(x,y,-12,x,y+Math.max(1,7-i),-10,JUNGLE_WOOD);
                d.box(x,y+13+i/2,-12,x,y+15+i/2,-10,JUNGLE_WOOD);
            }
            crown(d,-21+side*9,y+19,-11,7,JUNGLE_LEAVES);
            crown(d,-21+side*5,y+22,-5,6,JUNGLE_LEAVES);
            d.box(-21+side*12,y+10,-8,-21+side*12,y+18,-8,JUNGLE_LEAVES);
        }
        crown(d,-21,y+25,-12,9,JUNGLE_LEAVES);
        d.box(-27,y+10,-15,-15,y+10,-4,JUNGLE_PLANKS);
        d.box(-23,y,-13,-19,y+24,-9,JUNGLE_LOG);
        for (int x : new int[]{-27,-15}) d.box(x,y+11,-15,x,y+11,-4,JUNGLE_WOOD);
        for (int z : new int[]{-15,-4}) d.box(-26,y+11,z,-16,y+11,z,JUNGLE_WOOD);
        d.box(-22,y+11,-4,-20,y+11,-4,AIR);
        d.box(-25,y+11,-9,-24,y+11,-6,GREEN_WOOL);
        d.box(-25,y+11,-10,-24,y+11,-10,WHITE_WOOL);
        d.block(-17,y+11,-10,BARREL);
        steps(d,-21,y,-4,10,JUNGLE_PLANKS,JUNGLE_WOOD);
    }

    private static void redwood(Details d, int x, int y, int z, int top) {
        for (int i=0; i<4; i++) crown(d,x,y+top-i*3,z,i+2,SPRUCE_LEAVES);
        d.box(x-1,y,z-1,x+1,y+top-1,z+1,SPRUCE_LOG);
        for (int side : new int[]{-1,1}) for (int i=2; i<=4; i++) {
            d.box(x+i*side,y,z,x+i*side,y+9-2*i,z,SPRUCE_WOOD);
            d.box(x,y,z+i*side,x,y+9-2*i,z+i*side,SPRUCE_WOOD);
        }
    }

    private static void highHide(Details d, int y) {
        trails(d,y,-24,19);
        for (int side : new int[]{-1,1}) {
            redwood(d,side*12,y,-4,29);
            redwood(d,side*37,y,-24,26);
            redwood(d,side*19,y,-32,23);
            redwood(d,side*41,y,19,28);
            redwood(d,side*16,y,33,24);
            for (int z : new int[]{-9,1}) {
                d.box(side*6,y+11,z,side*6,y+17,z,POLISHED_DEEPSLATE);
                d.box(side*6,y+18,z,side*6,y+21,z,IRON_BARS);
            }
            d.box(side*6,y+12,-8,side*6,y+12,0,IRON_BARS);
            d.box(side*6,y+17,-9,side*6,y+17,1,POLISHED_DEEPSLATE);
            d.box(side*6,y+22,-9,side*6,y+22,1,POLISHED_DEEPSLATE);
        }
        // Four hangers and a lifting beam suspend the hide between two redwoods.
        d.box(-12,y+22,-4,12,y+22,-4,POLISHED_DEEPSLATE);
        d.box(-6,y+11,-9,6,y+11,1,WAXED_OXIDIZED_CUT_COPPER);
        for (int z : new int[]{-9,1}) {
            d.box(-5,y+12,z,5,y+12,z,IRON_BARS);
            d.box(-6,y+17,z,6,y+17,z,POLISHED_DEEPSLATE);
            for (int x=-4; x<=4; x+=2) d.box(x,y+13,z,x,y+16,z,IRON_BARS);
        }
        d.box(3,y+12,1,5,y+16,1,AIR);
        d.box(-5,y+17,-8,5,y+17,0,GREEN_WOOL);
        d.box(-5,y+17,-5,5,y+17,-3,GRAY_STAINED_GLASS);
        d.box(-4,y+12,-8,-1,y+12,-8,SPRUCE_PLANKS);
        d.block(-3,y+13,-8,TINTED_GLASS);
        d.block(-3,y+13,-7,OBSERVER);
        d.block(-5,y+12,-2,BARREL);
        steps(d,4,y,1,11,SPRUCE_PLANKS,STRIPPED_DARK_OAK_WOOD);

        // Outboard winch with a cable run, and a field mapping table under canvas.
        d.box(13,y+22,-4,19,y+22,-4,POLISHED_ANDESITE);
        d.box(19,y+4,-4,19,y+21,-4,IRON_BARS);
        d.box(16,y+1,-5,22,y+2,-3,POLISHED_DEEPSLATE);
        d.box(17,y+3,-5,21,y+4,-3,WAXED_EXPOSED_CUT_COPPER);
        for (int x : new int[]{16,22}) d.box(x,y+3,-6,x,y+5,-2,IRON_BLOCK);
        d.box(-32,y,4,-16,y,14,SPRUCE_PLANKS);
        for (int x : new int[]{-32,-16}) for (int z : new int[]{4,14})
            d.box(x,y+1,z,x,y+5,z,SPRUCE_LOG);
        for (int z=3; z<=15; z++) {
            int roof=y+8-Math.abs(z-9)/2;
            d.box(-33,roof,z,-15,roof,z,z%3==0 ? GREEN_WOOL : GREEN_TERRACOTTA);
            if (roof>y+5) for (int x : new int[]{-32,-16}) d.box(x,y+5,z,x,roof-1,z,SPRUCE_WOOD);
        }
        d.box(-31,y+1,5,-29,y+2,9,BARREL);
        d.box(-26,y+1,10,-22,y+1,11,DARK_OAK_PLANKS);
        d.block(-24,y+1,11,CARTOGRAPHY_TABLE);
        d.block(-24,y+7,9,SHROOMLIGHT);
    }

    private static void refuge(Details d, int y) {
        trails(d,y,-23,20);
        for (int x : new int[]{-38,36}) {
            redwood(d,x,y,-27,25);
            redwood(d,x,y,27,22);
        }
        // Stranded towboat in a shallow pocket of water, with a torn canopy snagged ashore.
        for (int z=-25; z<=12; z++) {
            int w=Math.min(17,Math.min(z+30,17-z));
            d.box(-23-w,y,z,-23+w,y,z,SAND);
            if (w>8) {
                d.box(-18-w,y-1,z,-28+w,y-1,z,SAND);
                d.box(-18-w,y,z,-28+w,y,z,WATER);
            }
        }
        for (int z=-16; z<=9; z++) {
            int w=Math.min(5,1+(z+16)/2);
            d.box(-23-w,y,z,-23+w,y+1,z,WHITE_CONCRETE);
            d.box(-23-w,y+2,z,-23+w,y+2,z,BIRCH_PLANKS);
            for (int side : new int[]{-1,1}) {
                int x=-23+w*side;
                d.block(x,y+1,z,LIGHT_BLUE_CONCRETE);
                if (side<0 || z<1 || z>5) d.block(x,y+3,z,WHITE_CONCRETE);
            }
        }
        d.box(-26,y+3,-8,-20,y+4,-7,SMOOTH_QUARTZ);
        d.box(-26,y+5,-8,-20,y+5,-8,LIGHT_BLUE_STAINED_GLASS);
        for (int x : new int[]{-27,-19}) d.box(x,y+3,-4,x,y+7,-4,IRON_BLOCK);
        d.box(-26,y+7,-4,-20,y+7,-4,ORANGE_CONCRETE);
        d.box(-26,y+3,4,-25,y+4,6,WAXED_EXPOSED_CUT_COPPER);
        steps(d,-23,y,9,2,SPRUCE_PLANKS,DARK_OAK_WOOD);
        for (int x : new int[]{-30,-14}) d.box(x,y+1,26,x,y+8,26,SPRUCE_WOOD);
        for (int i=0; i<=16; i++) {
            int h=y+4+Math.abs(i-8)/2;
            if (i==6 || i==7) continue;
            Material cloth=switch ((i/3)%3) {
                case 0 -> YELLOW_WOOL;
                case 1 -> ORANGE_WOOL;
                default -> RED_WOOL;
            };
            d.box(-30+i,h-2,25,-30+i,h,27,cloth);
            d.box(-30+i,h-3,28,-30+i,h-2,29,cloth);
        }

        // Derelict supply truck. A round, ribbed body conceals a dry sleeping space.
        d.box(16,y+2,-25,24,y+2,5,POLISHED_DEEPSLATE);
        for (int x : new int[]{15,25}) for (int z : new int[]{-22,-11,0,3}) {
            d.box(x,y+1,z-1,x,y+3,z+1,BLACK_CONCRETE);
            d.block(x,y+2,z,GRAY_CONCRETE);
        }
        d.box(16,y+3,-25,24,y+5,-18,GREEN_TERRACOTTA);
        d.box(16,y+6,-23,24,y+7,-18,GRAY_STAINED_GLASS);
        d.box(16,y+8,-23,24,y+8,-18,MOSS_BLOCK);
        d.box(18,y+3,-25,22,y+4,-25,IRON_BARS);
        for (int x : new int[]{17,23}) d.block(x,y+4,-25,SEA_LANTERN);
        for (int h=3; h<=11; h++) {
            int w=switch (Math.abs(h-7)) { case 4 -> 2; case 3 -> 4; default -> 5; };
            d.box(20-w,y+h,-16,20+w,y+h,5,WEATHERED_CUT_COPPER);
            if (h>3 && h<11) d.box(21-w,y+h,-15,19+w,y+h,4,AIR);
            for (int z=-15; z<=5; z+=5) for (int side : new int[]{-1,1})
                d.block(20+side*w,y+h,z,MOSSY_COBBLESTONE);
        }
        d.box(17,y+3,-15,23,y+3,5,SPRUCE_PLANKS);
        d.box(19,y+4,5,21,y+7,5,AIR);
        steps(d,20,y,5,3,DARK_OAK_PLANKS,SPRUCE_WOOD);
        d.box(17,y+4,-14,18,y+5,-11,BARREL);
        d.box(22,y+4,-12,23,y+4,-7,GREEN_WOOL);
        d.box(22,y+4,-13,23,y+4,-13,WHITE_WOOL);
        d.block(17,y+4,-7,CRAFTING_TABLE);
        for (int z=-15; z<=4; z+=3) {
            crown(d,20,y+12,z,3,SPRUCE_LEAVES);
            int x=z%2==0 ? 14 : 26;
            d.box(x,y+1,z,x,y+8,z+1,MOSS_BLOCK);
            int edge=x<20 ? 17 : 23;
            d.box(Math.min(x,edge),y+9,z,Math.max(x,edge),y+10,z+1,SPRUCE_LEAVES);
        }
        d.block(20,y+10,-12,SHROOMLIGHT);
    }
}
