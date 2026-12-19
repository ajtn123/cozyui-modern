// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.jspecify.annotations.Nullable;

/** One loading map. Coalesces vertically adjacent cells in vanilla's column-major traversal. */
public final class ChunkLoadingArt {
    private static final int MIN_PANEL_SIZE = 10;
    private static final Object2IntOpenHashMap<ChunkStatus> COLORS = colors();
    private final GuiGraphicsExtractor graphics;
    private int left, top, right, bottom, color;
    private boolean pending;

    public ChunkLoadingArt(GuiGraphicsExtractor graphics, int centerX, int centerY, int size, int margin, int radius) {
        this.graphics = graphics;
        int gridSize = (radius * 2 + 1) * (size + margin) - margin;
        // Keep the five-unit SVG corners valid even when only the center chunk is tracked.
        int pad = Math.max(3, (MIN_PANEL_SIZE - gridSize + 1) / 2);
        InsetPanelArt.LOADING_GRID.draw(graphics, centerX - gridSize / 2 - pad, centerY - gridSize / 2 - pad,
                gridSize + pad * 2, gridSize + pad * 2);
    }

    public boolean uses(GuiGraphicsExtractor graphics) {
        return this.graphics == graphics;
    }

    public void cell(int x0, int y0, int x1, int y1, int vanillaColor, @Nullable ChunkStatus status) {
        // Untracked cells reveal the panel. The coordinate check below prevents merging across a gap.
        if (status == null) return;
        int cellColor = COLORS.getOrDefault(status, vanillaColor);
        if (pending && left == x0 && right == x1 && bottom == y0 && color == cellColor) {
            bottom = y1;
        } else {
            flush();
            left = x0;
            top = y0;
            right = x1;
            bottom = y1;
            color = cellColor;
            pending = true;
        }
    }

    public void flush() {
        if (!pending) return;
        graphics.fill(left, top, right, bottom, color);
        pending = false;
    }

    private static Object2IntOpenHashMap<ChunkStatus> colors() {
        var colors = new Object2IntOpenHashMap<ChunkStatus>(12);
        colors.put(ChunkStatus.EMPTY, 0xff454754);
        colors.put(ChunkStatus.STRUCTURE_STARTS, 0xff5b606e);
        colors.put(ChunkStatus.STRUCTURE_REFERENCES, 0xff666d57);
        colors.put(ChunkStatus.BIOMES, 0xff718764);
        colors.put(ChunkStatus.NOISE, 0xff88869b);
        colors.put(ChunkStatus.SURFACE, 0xff93825e);
        colors.put(ChunkStatus.CARVERS, 0xff676791);
        colors.put(ChunkStatus.FEATURES, 0xff78a193);
        colors.put(ChunkStatus.INITIALIZE_LIGHT, 0xffa39bc0);
        colors.put(ChunkStatus.LIGHT, 0xffc3accb);
        colors.put(ChunkStatus.SPAWN, 0xffc98996);
        colors.put(ChunkStatus.FULL, 0xffd6cbe8);
        return colors;
    }
}
