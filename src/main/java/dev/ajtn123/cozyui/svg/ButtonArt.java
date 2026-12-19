// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Fixed-size SVG faces with a font glyph centered above the bottom ledge. */
public record ButtonArt(UiArt normal, UiArt highlighted, TablerGlyph icon, int ledge) {
    public static final ButtonArt ACCESSIBILITY = new ButtonArt(
            UiArt.ACCESSIBILITY_NORMAL, UiArt.ACCESSIBILITY_HIGHLIGHTED, TablerGlyph.HAND_STOP, 2);

    // The book is baked into both vanilla button sprites. Sample only its native silhouette:
    // {source x, source y, width, height}, grouping rows with matching horizontal bounds.
    private static final int[][] VANILLA_BOOK_SLICES = {
            {10, 2, 3, 1}, {8, 3, 6, 1}, {6, 4, 9, 1}, {4, 5, 12, 1}, {2, 6, 15, 1},
            {2, 7, 16, 4}, {3, 11, 15, 1}, {4, 12, 12, 1}, {5, 13, 9, 1}, {6, 14, 6, 1}, {7, 15, 3, 1}
    };

    public static boolean drawRecipeBookToggle(GuiGraphicsExtractor graphics, Identifier sprite,
                                               int x, int y, int width, int height, int tint) {
        if (!sprite.getNamespace().equals("minecraft")) return false;
        UiArt face = switch (sprite.getPath()) {
            case "recipe_book/button" -> UiArt.RECIPE_BOOK_BUTTON;
            case "recipe_book/button_highlighted" -> UiArt.RECIPE_BOOK_BUTTON_HIGHLIGHTED;
            default -> null;
        };
        // The ledge extends the artwork downward; the native button and sprite stay 20 × 18.
        if (face == null || width != face.width() || height + 1 != face.height()) return false;
        if (face.drawTinted(graphics, x, y, tint)) {
            for (var slice : VANILLA_BOOK_SLICES) {
                int u = slice[0], v = slice[1];
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, width, height, u, v,
                        x + u, y + v, slice[2], slice[3], tint);
            }
        }
        return true;
    }

    public boolean fits(int width, int height) {
        return width == normal.width() && height == normal.height();
    }

    public void draw(GuiGraphicsExtractor graphics, int x, int y, boolean focused, int tint) {
        (focused ? highlighted : normal).drawTinted(graphics, x, y, tint);
        float centerX = x + normal.width() / 2f;
        float centerY = y + (normal.height() - ledge) / 2f;
        icon.drawCentered(graphics, centerX, centerY, TablerGlyph.Size.LARGE, tint, true);
    }
}
