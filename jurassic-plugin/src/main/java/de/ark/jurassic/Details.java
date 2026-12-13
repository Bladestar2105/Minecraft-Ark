package de.ark.jurassic;

import org.bukkit.Material;

/** Site-relative X/Z with absolute altitude, including for structures crossing shorelines. */
record Details(JurassicGenerator.Painter painter, Terrain terrain, Terrain.Site site) {
    static void paint(JurassicGenerator.Painter p, Terrain terrain, Terrain.Site site) {
        Details details = new Details(p, terrain, site);
        if (site.kind().equals("district")) {
            if (site.id().startsWith("sorna_") || site.id().startsWith("nublar_")) ClassicSites.paint(details);
            else WorldSites.paint(details);
        } else if (site.id().startsWith("sorna_")) SornaDetails.paint(details);
        else if (site.id().startsWith("nublar_")) NublarDetails.paint(details);
        else IslandDetails.paint(details);
    }

    String id() { return site.id(); }

    int ground(int x, int z) {
        return painter.height(terrain, site.x() + x, site.z() + z);
    }

    void block(int x, int y, int z, Material material) {
        painter.block(site.x() + x, y, site.z() + z, material);
    }

    void box(int x0, int y0, int z0, int x1, int y1, int z1, Material material) {
        painter.box(site.x() + x0, y0, site.z() + z0, site.x() + x1, y1, site.z() + z1, material);
    }
}
