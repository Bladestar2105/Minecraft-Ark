package de.ark.atlas;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

final class AtlasRules {
    static final int EXTENT = 10240;
    static final Layout LEGACY = new Layout(0, 0, EXTENT, List.of(1, 4, 8));
    record Layout(double originX, double originZ, int extent, List<Integer> zooms) {
        Layout {
            if (!Double.isFinite(originX) || !Double.isFinite(originZ) || extent < 64 || extent > 15000000
                    || Math.abs(originX) + extent > 30000000 || Math.abs(originZ) + extent > 30000000
                    || zooms == null || zooms.isEmpty() || zooms.size() > 8 || zooms.getFirst() == null || zooms.getFirst() != 1
                    || zooms.stream().anyMatch(z -> z == null || z < 1 || z > extent / 64 || (2 * extent) % z != 0)
                    || zooms.stream().distinct().count() != zooms.size()) throw new IllegalArgumentException("Invalid atlas origin, extent or zoom-divisors");
            zooms = List.copyOf(zooms);
        }
    }
    record Window(double centerX, double centerZ, int span) {
        boolean contains(double x, double z) {
            return Math.abs(x - centerX) <= span / 2.0 && Math.abs(z - centerZ) <= span / 2.0;
        }
    }
    enum Grant { NONE, WAIT, RECORD, GIVE, RECORD_LOCAL, GIVE_LOCAL }
    static Window window(int zoom, double x, double z) {
        return window(LEGACY, zoom, x, z);
    }
    static Window window(Layout layout, int zoom, double x, double z) {
        zoom = restoreZoom(layout, zoom);
        if (zoom == 1) return new Window(layout.originX(), layout.originZ(), 2 * layout.extent());
        int span = 2 * layout.extent() / zoom;
        double step = span / 128.0;
        double limit = layout.extent() - span / 2.0;
        return new Window(layout.originX() + clamp(Math.rint((x - layout.originX()) / step) * step, -limit, limit),
                layout.originZ() + clamp(Math.rint((z - layout.originZ()) / step) * step, -limit, limit), span);
    }
    static int restoreZoom(Layout layout, int saved) {
        return layout.zooms().contains(saved) ? saved : 1;
    }

    static int stepZoom(Layout layout, int zoom, boolean out) {
        int next = zoom;
        for (int level : layout.zooms()) {
            if (out ? level < zoom && (next == zoom || level > next)
                    : level > zoom && (next == zoom || level < next)) next = level;
        }
        return next;
    }

    static Window viewWindow(Layout layout, int zoom, Window previous, boolean inWorld, double x, double z) {
        if (inWorld) return window(layout, zoom, x, z);
        // A map carried through a portal must not follow coordinates in another world.
        return previous != null ? previous : window(layout, zoom, layout.originX(), layout.originZ());
    }
    static final class ZoomClick {
        private Integer previous;
        boolean accept(int tick) {
            // Held use sends another interaction about every four ticks. Each
            // repeat restarts the quiet period, including suppressed clicks.
            boolean fresh = previous == null || tick - previous >= 8;
            previous = tick;
            return fresh;
        }
    }

    static final class Markers {
        // Native cursor coordinates are half-pixels. Java draws an 8px icon
        // and a caption up to 25 x 6px, starting 4px below its center.
        private final List<Rectangle> occupied = new ArrayList<>();
        boolean icon(int x, int y) { return reserve(new Rectangle(x - 8, y - 8, 16, 16)); }
        boolean caption(int x, int y) {
            if (x < -102 || x > 102 || y > 106) return false;
            return reserve(new Rectangle(x - 26, y + 8, 52, 14));
        }
        private boolean reserve(Rectangle area) {
            for (Rectangle other : occupied) if (other.intersects(area)) return false;
            occupied.add(area);
            return true;
        }
    }

    static int mapColor(int argb, int x, int y) {
        if ((argb >>> 24) != 0) return argb;
        // The survey leaves unknown chunks transparent. Keep them distinct
        // from verified colors, including black blocks and open water.
        return (x & 15) == 0 || (y & 15) == 0 ? 0xff63543f : 0xff897459;
    }
    static int sourceIndex(Window window, int pixel, boolean xAxis, int imageSize) {
        return sourceIndex(LEGACY, window, pixel, xAxis, imageSize);
    }
    static int sourceIndex(Layout layout, Window window, int pixel, boolean xAxis, int imageSize) {
        double center = xAxis ? window.centerX() : window.centerZ();
        double coordinate = center - window.span() / 2.0 + (pixel + 0.5) * window.span() / 128.0;
        double origin = xAxis ? layout.originX() : layout.originZ();
        return (int) clamp(Math.floor((coordinate - origin + layout.extent()) * imageSize / (2.0 * layout.extent())), 0, imageSize - 1);
    }
    static byte cursor(Window window, double coordinate, boolean xAxis) {
        double center = xAxis ? window.centerX() : window.centerZ();
        return (byte) clamp(Math.floor((coordinate - center) * 256.0 / window.span()), -128, 127);
    }
    static byte direction(float yaw) { return (byte) Math.floorMod(Math.round(yaw * 16 / 360), 16); }
    static boolean canRequest(boolean inArk, boolean survival) { return inArk && survival; }
    static boolean atlasMatches(String itemWorld, String currentWorld) { return (itemWorld == null ? "ark" : itemWorld).equals(currentWorld); }
    static Grant autoGrant(boolean eligible, boolean recorded, boolean hasAtlas, boolean ready, boolean space) {
        if (!eligible || recorded) return Grant.NONE;
        if (hasAtlas) return ready ? Grant.RECORD : Grant.RECORD_LOCAL;
        if (!space) return Grant.WAIT;
        return ready ? Grant.GIVE : Grant.GIVE_LOCAL;
    }
    private static double clamp(double value, double min, double max) { return Math.max(min, Math.min(max, value)); }
}
