package de.ark.jurassic;

import com.google.gson.Gson;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.zip.InflaterInputStream;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.structure.StructureRotation;

/** Site-relative copy of the project's gate. Prepare states once on the server thread. */
final class GateModel {
    record Tile(int x, int y, int z, String pixels) {
        byte[] decode() {
            try (var in = new InflaterInputStream(new ByteArrayInputStream(Base64.getDecoder().decode(pixels)))) {
                byte[] colors = in.readNBytes(128 * 128 + 1);
                if (colors.length != 128 * 128) throw new IOException("Wrong gate tile size");
                return colors;
            } catch (IOException e) {
                throw new IllegalStateException("Invalid gate lettering", e);
            }
        }
    }
    private record Model(String[] palette, int[][] blocks, Tile[] tiles) {}
    final Terrain.Site site;
    final int grade;
    final Tile[] tiles;
    private final BlockData[] states;
    private final int[][] blocks;

    GateModel(Terrain terrain) {
        site = Arrays.stream(TerrainData.SITES).filter(s -> s.id().equals("nublar_main_gate")).findFirst().orElseThrow();
        if (site.rotation() != 180) throw new IllegalStateException("South-facing gate required");
        grade = terrain.height(site.x(), site.z());
        try (var reader = new InputStreamReader(GateModel.class.getResourceAsStream("/nublar-gate.json"),
                StandardCharsets.UTF_8)) {
            Model model = new Gson().fromJson(reader, Model.class);
            blocks = model.blocks();
            tiles = model.tiles();
            states = Arrays.stream(model.palette()).map(state -> {
                BlockData data = Bukkit.createBlockData(state);
                data.rotate(StructureRotation.CLOCKWISE_180);
                return data;
            }).toArray(BlockData[]::new);
        } catch (IOException e) {
            throw new IllegalStateException("Missing compiled gate model", e);
        }
    }

    void paint(JurassicGenerator.Painter p) {
        // Fill vacant backing cells for hanging frames. Original beam blocks win.
        for (Tile t : tiles)
            p.block(site.x()+t.x(), grade+t.y(), site.z()+t.z()-1, Material.GRAY_CONCRETE);
        for (int[] b : blocks)
            p.block(site.x()+b[0], grade+b[1], site.z()+b[2], states[b[3]]);
    }
}
