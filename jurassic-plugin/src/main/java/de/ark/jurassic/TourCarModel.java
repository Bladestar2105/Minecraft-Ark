package de.ark.jurassic;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Material;

import static org.bukkit.Material.*;

/** Four-seat electric tour wagon. Centres are in blocks, with the road at y=0 and the nose at +Z. */
final class TourCarModel {
    record Part(Material material, double x, double y, double z, double width, double height, double length) {}

    static final List<Part> PARTS = parts();

    private static List<Part> parts() {
        var car = new ArrayList<Part>();

        // Battery tray, deep front valance, short bonnet and upright split tailgate.
        car.add(new Part(GRAY_CONCRETE, 0, .48, 0, 1.68, .28, 4.08));
        car.add(new Part(YELLOW_CONCRETE, 0, .82, 1.60, 1.84, .40, .88));
        car.add(new Part(GREEN_CONCRETE, 0, 1.20, 1.60, 1.84, .36, .88));
        car.add(new Part(YELLOW_CONCRETE, 0, .82, -1.72, 1.84, .40, .64));
        car.add(new Part(GREEN_CONCRETE, 0, 1.20, -1.72, 1.84, .36, .64));
        for (int end : new int[]{-1, 1}) {
            car.add(new Part(POLISHED_DEEPSLATE, 0, .56, end*2.135, 2.10, .22, .19));
            car.add(new Part(IRON_BLOCK, 0, .68, end*2.10, 2.02, .04, .12));
        }
        car.add(new Part(BLACK_CONCRETE, 0, 1.045, 2.07, 1.04, .47, .06));
        for (double y : new double[]{.94, 1.12}) {
            car.add(new Part(IRON_BLOCK, 0, y, 2.12, .94, .05, .04));
        }
        car.add(new Part(POLISHED_DEEPSLATE, 0, .78, 2.18, 1.96, .08, .08));
        car.add(new Part(YELLOW_CONCRETE, 0, 1.05, -2.07, .56, .26, .06));
        car.add(new Part(BLACK_CONCRETE, 0, 1.28, -2.07, .74, .06, .06));

        // Dashboard, inset route screen, steering yoke and centre tunnel.
        car.add(new Part(GRAY_CONCRETE, 0, 1.02, 1.08, 1.80, .80, .16));
        car.add(new Part(BLACK_CONCRETE, 0, 1.28, .96, .46, .32, .08));
        car.add(new Part(CYAN_CONCRETE, 0, 1.28, .91, .36, .22, .02));
        car.add(new Part(POLISHED_ANDESITE, -.51, 1.23, .95, .10, .10, .10));
        car.add(new Part(BLACK_CONCRETE, -.51, 1.26, .86, .46, .10, .08));
        car.add(new Part(BROWN_TERRACOTTA, 0, .78, -.20, .22, .32, 2.32));

        // Clear windscreen below a raised smoke-glass canopy. The front rail sits above the gate sightline.
        car.add(new Part(GLASS, 0, 1.94, 1.17, 1.80, 1.04, .04));
        car.add(new Part(GLASS, 0, 1.92, -1.92, 1.80, 1.08, .04));
        car.add(new Part(GREEN_CONCRETE, 0, 2.51, 1.17, 1.80, .10, .14));
        car.add(new Part(GREEN_CONCRETE, 0, 2.51, -1.92, 1.80, .10, .14));
        car.add(new Part(GRAY_STAINED_GLASS, 0, 2.57, -.375, 1.80, .22, 2.95));

        for (int side : new int[]{-1, 1}) {
            // Front and rear saddles leave the rider's feet at .74, with a clear aisle between rows.
            for (double seat : new double[]{.52, -.83}) {
                car.add(new Part(TERRACOTTA, side*.51, .68, seat, .78, .12, .66));
                car.add(new Part(BROWN_TERRACOTTA, side*.51, 1.055, seat-.40, .76, .87, .14));
                car.add(new Part(TERRACOTTA, side*.51, 1.59, seat-.40, .40, .20, .16));
            }

            // Overlapping tyre sections step the corners without coplanar faces. Red steel rims and metal hubs.
            for (double axle : new double[]{-1.42, 1.42}) {
                car.add(new Part(BLACK_CONCRETE, side*.97, .46, axle, .34, .92, .60));
                car.add(new Part(BLACK_CONCRETE, side*.97, .46, axle, .36, .60, .92));
                car.add(new Part(RED_CONCRETE, side*1.17, .46, axle, .04, .50, .50));
                car.add(new Part(IRON_BLOCK, side*1.204, .46, axle, .028, .18, .18));
                car.add(new Part(YELLOW_CONCRETE, side*1.06, 1.005, axle, .30, .11, 1.12));
            }
            car.add(new Part(YELLOW_CONCRETE, side*.95, .72, 0, .22, .46, 1.90));
            car.add(new Part(GREEN_CONCRETE, side*.97, 1.18, 0, .10, .46, 4.08));
            car.add(new Part(GRAY_CONCRETE, side*.99, .445, 0, .40, .09, 1.86));

            // Flush glazing, slim pillars, roof runners and offset mirror pods.
            car.add(new Part(GLASS, side*.94, 1.935, -.375, .04, 1.05, 2.97));
            for (double z : new double[]{-1.92, -.16, 1.17}) {
                car.add(new Part(GREEN_CONCRETE, side*.96, 1.935, z, .12, 1.05, .12));
            }
            car.add(new Part(BLACK_CONCRETE, side*.96, 2.53, -.375, .12, .14, 3.23));
            car.add(new Part(BLACK_CONCRETE, side*1.119, 1.59, 1.11, .198, .18, .14));
            car.add(new Part(IRON_BLOCK, side*1.12, 1.59, 1.03, .16, .14, .02));

            car.add(new Part(SEA_LANTERN, side*.72, 1.13, 2.09, .34, .20, .10));
            car.add(new Part(ORANGE_CONCRETE, side*.72, .96, 2.08, .34, .12, .08));
            car.add(new Part(REDSTONE_BLOCK, side*.79, 1.08, -2.09, .26, .42, .10));
            car.add(new Part(POLISHED_DEEPSLATE, side*.53, .96, 2.18, .08, .58, .08));

            // Reserve the front door's white panel for a per-vehicle fleet number.
            car.add(new Part(WHITE_CONCRETE, side*1.03, 1.15, .42, .02, .40, .54));
            for (int end : new int[]{-1, 1}) {
                for (int step=0; step<3; step++) {
                    car.add(new Part(RED_CONCRETE, side*1.035, 1.34-step*.11,
                            end*(1.46-step*.07), .03, .11, .80-step*.30));
                }
            }
        }
        return List.copyOf(car);
    }
}
