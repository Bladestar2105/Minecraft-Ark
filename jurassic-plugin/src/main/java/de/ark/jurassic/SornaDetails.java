package de.ark.jurassic;

import static org.bukkit.Material.*;

/** Original Sorna additions, on the same level pads as the main structures. */
final class SornaDetails {
    static void paint(Details s) {
        switch (s.id()) {
            case "sorna_airstrip" -> hangar(s, s.ground(0,0));
            case "sorna_collection_camp" -> loadingBay(s, s.ground(0,0));
            case "sorna_ingen_lab" -> laboratory(s, s.ground(0,0));
            case "sorna_worker_village" -> waterworks(s, s.ground(0,0));
        }
    }

    private static void hangar(Details s, int y) {
        // Runway ends at x=22. The open bay faces the apron, well south of the old shed.
        s.box(23,y,-15,47,y,15,SMOOTH_STONE);
        s.box(46,y+1,-13,46,y+8,13,LIGHT_GRAY_CONCRETE);
        s.box(46,y+4,-11,46,y+6,11,CYAN_STAINED_GLASS);
        for (int side : new int[]{-1,1}) {
            int z=side*13;
            s.box(29,y+1,z,45,y+7,z,LIGHT_GRAY_CONCRETE);
            s.box(31,y+4,z,44,y+6,z,CYAN_STAINED_GLASS);
            s.box(23,y,side*11,45,y,side*11,YELLOW_CONCRETE);
            for (int x=28;x<=46;x+=6) {
                s.box(x,y+1,z-1,x,y+8,z+1,DEEPSLATE_BRICKS);
                s.box(x,y+2,z-1,x,y+3,z+1,ORANGE_CONCRETE);
            }
            s.box(29,y+7,side*10,44,y+7,side*10,SEA_LANTERN);
            s.box(28,y+8,side*10,45,y+9,side*10,POLISHED_ANDESITE);
        }
        for (int z=-14;z<=14;z++) {
            int rise=(14-Math.abs(z))/3;
            s.box(27,y+9+rise,z,47,y+9+rise,z,z%5==0?WAXED_OXIDIZED_CUT_COPPER:WAXED_WEATHERED_CUT_COPPER);
            s.block(27,y+8+rise,z,POLISHED_DEEPSLATE);
            s.box(46,y+8,z,46,y+8+rise,z,POLISHED_ANDESITE);
        }
        s.box(28,y+8,-12,28,y+8,12,POLISHED_DEEPSLATE);
        for (int z=-8;z<=8;z+=8) s.block(28,y+8,z,SEA_LANTERN);

        // Airfield tug, glazed cab and loaded baggage cart.
        s.box(24,y+1,4,31,y+1,6,POLISHED_BLACKSTONE);
        s.box(24,y+2,4,31,y+2,6,YELLOW_CONCRETE);
        for (int z : new int[]{3,7}) {
            for (int x : new int[]{25,30}) s.box(x,y+1,z,x+1,y+2,z,BLACK_CONCRETE);
            s.block(24,y+2,z,SEA_LANTERN);
        }
        s.box(27,y+3,4,29,y+4,6,GRAY_STAINED_GLASS);
        s.box(27,y+5,4,29,y+5,6,YELLOW_CONCRETE);
        s.box(32,y+1,5,35,y+1,5,POLISHED_ANDESITE);
        s.box(36,y+1,3,41,y+1,7,POLISHED_DEEPSLATE);
        s.box(37,y+2,4,40,y+3,6,STRIPPED_SPRUCE_WOOD);
        s.box(26,y+1,-20,26,y+11,-20,IRON_BARS);
        for (int x=27;x<=33;x++) {
            int h=y+(x<30?11:10);
            s.box(x,h,-20,x,h+(x<33?1:0),-20,x%2==0?WHITE_WOOL:RED_WOOL);
        }
    }

    private static void loadingBay(Details s, int y) {
        // Timber ribs carry the stepped tent fabric down to the deck.
        for (int x : new int[]{-21,21}) for (int center=-25;center<=25;center+=25) {
            for (int end : new int[]{center-8,center+8}) {
                for (int dx=-7;dx<=7;dx++) s.block(x+dx,y+8-Math.abs(dx),end,STRIPPED_SPRUCE_LOG);
            }
        }

        // The nine-block passage under the hoist stays open at both ends.
        s.box(7,y,35,36,y,48,COARSE_DIRT);
        s.box(17,y,35,25,y,48,GRAVEL);
        for (int z : new int[]{36,47}) {
            for (int a : new int[]{7,26}) {
                int end=a==7?16:36;
                for (int h=2;h<=6;h+=2) s.box(a,y+h,z,end,y+h,z,POLISHED_ANDESITE);
                for (int x : new int[]{a,a+5,end}) {
                    s.box(x,y+1,z,x,y+7,z,POLISHED_DEEPSLATE);
                    s.block(x,y+5,z,YELLOW_CONCRETE);
                }
            }
        }
        for (int x : new int[]{7,36}) {
            for (int h=2;h<=6;h+=2) s.box(x,y+h,37,x,y+h,46,POLISHED_ANDESITE);
            s.box(x,y+1,41,x,y+7,41,POLISHED_DEEPSLATE);
        }
        for (int x : new int[]{16,26}) {
            for (int z : new int[]{36,47}) {
                s.box(x,y+8,z,x,y+11,z,POLISHED_DEEPSLATE);
                s.block(x,y+8,z,SEA_LANTERN);
            }
            s.box(x,y+11,35,x,y+11,48,BLACK_CONCRETE);
            s.box(x,y+12,35,x,y+12,48,ORANGE_CONCRETE);
        }
        s.box(15,y+13,39,27,y+14,41,ORANGE_CONCRETE);
        s.box(18,y+14,38,21,y+15,42,POLISHED_BLACKSTONE);
        for (int x : new int[]{18,21}) s.box(x,y+7,40,x,y+12,40,IRON_BARS);
        s.box(17,y+6,39,22,y+6,41,YELLOW_CONCRETE);
        for (int x=18;x<=22;x+=2) s.box(x,y+6,39,x,y+6,41,BLACK_CONCRETE);

        // Two empty, open-ended transport frames.
        for (int a : new int[]{9,29}) {
            s.box(a,y+1,38,a+4,y+1,44,POLISHED_DEEPSLATE);
            for (int z=38;z<=44;z+=3) {
                for (int x : new int[]{a,a+4}) s.box(x,y+2,z,x,y+4,z,IRON_BARS);
                s.box(a,y+5,z,a+4,y+5,z,DARK_OAK_PLANKS);
            }
            s.box(a+2,y+5,38,a+2,y+5,44,SPRUCE_PLANKS);
        }
    }

    private static void laboratory(Details s, int y) {
        // Project a glazed entrance over the existing five-block-wide approach.
        for (int side : new int[]{-1,1}) {
            int x=8*side;
            s.box(x-1,y+1,39,x+1,y+2,41,MOSSY_STONE_BRICKS);
            s.box(x,y+3,40,x,y+8,40,POLISHED_ANDESITE);
            s.box(x-1,y+8,34,x+1,y+8,42,DEEPSLATE_TILES);
            for (int dx=12;dx<=44;dx+=16) {
                int rib=side*dx;
                s.box(rib-1,y+1,33,rib+1,y+15,33,POLISHED_ANDESITE);
                s.box(rib,y+3,34,rib,y+12,34,DEEPSLATE_BRICKS);
                for (int z=-30;z<=30;z++) {
                    if (rib==28 && z>=-24 && z<=-9) continue; // Collapsed skylight
                    int roof=y+15+(33-Math.abs(z))/3;
                    s.block(rib,roof-1,z,POLISHED_ANDESITE);
                    if (z>=0) s.block(rib,roof+1,z,WAXED_WEATHERED_CUT_COPPER);
                }
            }
        }
        s.box(-10,y+9,33,10,y+9,42,WAXED_OXIDIZED_CUT_COPPER);
        for (int x=-6;x<=6;x+=3) {
            s.box(x,y+9,34,x+1,y+9,40,LIGHT_BLUE_STAINED_GLASS);
            s.block(x,y+9,42,SEA_LANTERN);
        }
        s.box(-10,y+10,42,10,y+10,42,DEEPSLATE_TILES);
        s.box(-4,y+1,33,-4,y+5,33,TINTED_GLASS);
        s.box(4,y+1,33,4,y+5,33,TINTED_GLASS);
        s.box(-4,y+6,33,4,y+6,33,TINTED_GLASS);

        // A pair of clipped-corner coolant tanks with a common return pipe.
        s.box(-38,y,35,-18,y,44,CRACKED_STONE_BRICKS);
        for (int x : new int[]{-33,-23}) {
            for (int dz=-3;dz<=3;dz++) {
                int w=Math.abs(dz)==3?2:3;
                s.box(x-w,y+1,39+dz,x+w,y+2,39+dz,POLISHED_DEEPSLATE);
                s.box(x-w,y+3,39+dz,x+w,y+7,39+dz,CYAN_STAINED_GLASS);
                s.box(x-w,y+8,39+dz,x+w,y+9,39+dz,WAXED_WEATHERED_CUT_COPPER);
            }
            s.box(x,y+3,39,x,y+7,39,SEA_LANTERN);
            s.box(x,y+10,39,x,y+11,39,IRON_BLOCK);
            for (int dx : new int[]{-3,3}) s.box(x+dx,y+3,39,x+dx,y+7,39,POLISHED_ANDESITE);
        }
        s.box(-33,y+12,39,-17,y+12,39,WAXED_EXPOSED_CUT_COPPER);
        s.box(-17,y+12,33,-17,y+12,38,WAXED_EXPOSED_CUT_COPPER);
        // Corroded condenser fins, partially buried by moss and fallen cladding.
        s.box(16,y+1,33,37,y+5,37,GRAY_CONCRETE);
        for (int x=16;x<=37;x+=3) {
            s.box(x,y+2,38,x+1,y+5,38,IRON_BARS);
            s.box(x,y+6,33,x+1,y+6,38,WAXED_WEATHERED_CUT_COPPER);
        }
        s.box(17,y+1,39,24,y+2,41,MOSSY_COBBLESTONE);
        s.box(20,y+3,38,23,y+4,40,MOSS_BLOCK);
        s.box(34,y+1,39,37,y+1,40,CRACKED_STONE_BRICKS);
        for (int x : new int[]{-44,-38,-15,11,14,16,29,30,31,42}) {
            int length=3+Math.floorMod(x*7,9);
            s.box(x,y+16-length,34,x,y+16,34,MOSS_BLOCK);
            s.box(x,y+16,31,x,y+16,33,MOSS_BLOCK);
        }
    }

    private static void waterworks(Details s, int y) {
        // Tank sits in the western alley, clear of the main road and radio mast.
        for (int side : new int[]{-1,1}) {
            int x=-11+3*side;
            s.box(x,y+1,-1,x,y+12,-1,POLISHED_DEEPSLATE);
            s.box(x,y+1,5,x,y+12,5,POLISHED_DEEPSLATE);
            for (int step=0;step<=6;step++) {
                int offset=side*(step-3);
                s.box(x,y+3+step,2+offset,x,y+4+step,2+offset,POLISHED_ANDESITE);
                s.box(-11+offset,y+3+step,5,-11+offset,y+4+step,5,POLISHED_ANDESITE);
            }
        }
        s.box(-11,y+1,2,-11,y+12,2,WAXED_EXPOSED_CUT_COPPER);
        s.box(-15,y+12,-2,-7,y+12,6,DEEPSLATE_TILES);
        for (int dz=-3;dz<=3;dz++) {
            int w=Math.abs(dz)==3?2:3;
            s.box(-11-w,y+13,2+dz,-11+w,y+20,2+dz,RED_TERRACOTTA);
            s.box(-11-w,y+15,2+dz,-11+w,y+16,2+dz,WHITE_TERRACOTTA);
            for (int h : new int[]{13,19}) s.box(-11-w,y+h,2+dz,-11+w,y+h,2+dz,POLISHED_BLACKSTONE);
            s.box(-12-w,y+21,2+dz,-10+w,y+21,2+dz,WAXED_WEATHERED_CUT_COPPER);
        }
        s.box(-13,y+22,0,-9,y+22,4,WAXED_WEATHERED_CUT_COPPER);
        s.box(-12,y+23,1,-10,y+23,3,POLISHED_DEEPSLATE);
        s.box(-11,y+24,2,-11,y+26,2,IRON_BARS);

        // Slatted loft ends face the main road and the two service alleys.
        for (int x : new int[]{-55,-15,15,55}) for (int center=-60;center<=60;center+=40) {
            for (int dz=-12;dz<=12;dz++) {
                int top=y+8+(15-Math.abs(dz))/3;
                s.box(x,y+9,center+dz,x,top,center+dz,STRIPPED_DARK_OAK_WOOD);
                if (Math.abs(dz)<=3 && dz%2==0) s.box(x,y+10,center+dz,x,y+11,center+dz,IRON_BARS);
            }
        }

        // Service pipes join two facing buildings above the carriageway.
        s.box(-14,y+8,-17,14,y+8,-13,POLISHED_DEEPSLATE);
        s.box(-14,y+9,-16,14,y+9,-16,WAXED_OXIDIZED_CUT_COPPER);
        s.box(-14,y+9,-14,14,y+9,-14,WAXED_EXPOSED_CUT_COPPER);
        for (int side : new int[]{-1,1}) {
            int x=10*side;
            s.box(x-1,y+1,-16,x+1,y+2,-14,MOSSY_STONE_BRICKS);
            s.box(x,y+3,-15,x,y+7,-15,DEEPSLATE_BRICKS);
            s.box(x-2,y+7,-17,x+2,y+7,-13,POLISHED_ANDESITE);
            s.block(x,y+6,-14,SEA_LANTERN);
        }
        for (int x=-12;x<=12;x+=6) s.block(x,y+9,-17,IRON_BLOCK);
    }
}
