// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;

/** Shared layout and glyph positions for the three vanilla cooking menus. */
public enum FurnaceArt {
    FURNACE(UiArt.FURNACE_WORKSTATION, 0xff41464d, 0xffffbb58),
    BLAST_FURNACE(UiArt.BLAST_FURNACE_WORKSTATION, 0xff293643, 0xffffcb66),
    SMOKER(UiArt.SMOKER_WORKSTATION, 0xff31271c, 0xffffad56);

    private final UiArt panel;
    private final int idleColor;
    private final int heatColor;

    FurnaceArt(UiArt panel, int idleColor, int heatColor) {
        this.panel = panel;
        this.idleColor = idleColor;
        this.heatColor = heatColor;
    }

    public static FurnaceArt forTexture(Identifier texture) {
        if (!texture.getNamespace().equals("minecraft")) return null;
        return switch (texture.getPath()) {
            case "textures/gui/container/furnace.png" -> FURNACE;
            case "textures/gui/container/blast_furnace.png" -> BLAST_FURNACE;
            case "textures/gui/container/smoker.png" -> SMOKER;
            default -> null;
        };
    }

    public void drawBackground(GuiGraphicsExtractor graphics, int x, int y, Slot firstStorage) {
        if (panel.draw(graphics, x, y)) {
            drawFlame(graphics, x + 56, y + 36, idleColor);
            drawArrow(graphics, x + 79, y + 34, idleColor);
        }
        ContainerArt.drawPlayerInventory(graphics, x, y, firstStorage);
    }

    /** Clip the same full-size glyph with the sprite rectangle already calculated by vanilla. */
    public void drawProgress(GuiGraphicsExtractor graphics, boolean flame, int u, int v,
                             int x, int y, int width, int height) {
        if (width <= 0 || height <= 0) return;
        graphics.enableScissor(x, y, x + width, y + height);
        try {
            if (flame) drawFlame(graphics, x - u, y - v, heatColor);
            else drawArrow(graphics, x - u, y - v, 0xfff7f4ec);
        } finally {
            graphics.disableScissor();
        }
    }

    private static void drawFlame(GuiGraphicsExtractor graphics, int x, int y, int color) {
        TablerGlyph.FLAME.drawCentered(graphics, x + 7.5f, y + 6.25f, TablerGlyph.Size.LARGE, color, false);
    }

    private static void drawArrow(GuiGraphicsExtractor graphics, int x, int y, int color) {
        TablerGlyph.ARROW_RIGHT.drawCentered(graphics, x + 12, y + 8, TablerGlyph.Size.PROGRESS, color, false);
    }
}
