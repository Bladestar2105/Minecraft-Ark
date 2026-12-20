package de.ark.jurassic;

import java.util.ArrayList;
import java.util.List;

/** Chainage in horizontal blocks along the painted roads, starting at the visitor centre. */
final class TourRoute {
    static final double GAP = 10;
    record Point(double x, double z) {
        double distance(Point b) { return Math.hypot(b.x-x, b.z-z); }
        Point mix(Point b, double t) { return new Point(x+t*(b.x-x), z+t*(b.z-z)); }
    }

    private final List<Point> nodes = new ArrayList<>();
    private double length;

    TourRoute() {
        int[][] approach = site("nublar_tour_road"), gate = site("nublar_main_gate");
        // The last waypoint straddles a step. Both cars wait on the level forecourt above it.
        int[] end = approach[approach.length-1];
        int[] stop = {end[0],end[1]+6};
        add(stop);
        for (int i=approach.length-1;i>=0;i--) add(approach[i]);
        add(gate[0]);
        // East past the lagoon, west along the valley, then south to the same gate.
        for (int[] p: TerrainData.TRAILS[2]) add(p);
        int[][] valley = TerrainData.TRAILS[1];
        for (int i=valley.length-2;i>=0;i--) add(valley[i]);
        boolean joined = false;
        for (int[] p: TerrainData.TRAILS[0]) {
            if (joined) add(p);
            if (java.util.Arrays.equals(p,valley[0])) joined = true;
        }
        if (!joined || !nodes.getLast().equals(point(gate[0]))) throw new IllegalStateException("Disconnected tour road");
        for (int[] p: approach) add(p);
        add(stop);
    }

    private static int[][] site(String id) {
        for (Terrain.Site site: TerrainData.SITES) if (site.id().equals(id)) return site.access();
        throw new IllegalStateException("Missing tour stop " + id);
    }
    private static Point point(int[] p) { return new Point(p[0]+.5, p[1]+.5); }
    private void add(int[] p) {
        Point next = point(p);
        if (!nodes.isEmpty()) length += nodes.getLast().distance(next);
        nodes.add(next);
    }
    double length() { return length; }
    Point at(double distance) {
        if (distance<0 || distance>=length) {
            Point start=nodes.getFirst();
            return new Point(start.x,start.z+(distance<0 ? -distance : distance-length));
        }
        double remaining = distance;
        for (int i=1;i<nodes.size();i++) {
            Point a=nodes.get(i-1), b=nodes.get(i);
            double span=a.distance(b);
            if (remaining<=span) return a.mix(b, remaining/span);
            remaining-=span;
        }
        return nodes.getLast();
    }
    double step(double distance) {
        if (distance>=length) return Math.min(length+GAP, distance+.27);
        Point here=at(distance);
        double gate=Math.abs(here.z-4300.5);
        // Slow for both crossings, bends and the terminal. Never skip an entire block.
        double speed=Math.min(.85, .27 + Math.min(distance,length-distance)*.021);
        if (Math.abs(here.x-8000.5)<60) speed=Math.min(speed,.27+Math.max(0,gate-41)*.018);
        if (at(distance-6).distance(at(distance+6))<11.95) speed=Math.min(speed,.3);
        return Math.min(length, distance+speed);
    }
}
