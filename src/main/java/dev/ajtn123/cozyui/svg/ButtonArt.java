// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/** Fixed-size SVG faces with a font glyph centered above the bottom ledge. */
public record ButtonArt(UiArt normal, UiArt highlighted, TablerGlyph icon, int ledge) {
    private static final int ICON_SIZE = 12;
    private static final float ICON_SCALE = 1.5f;
    public static final ButtonArt ACCESSIBILITY = new ButtonArt(
            UiArt.ACCESSIBILITY_NORMAL, UiArt.ACCESSIBILITY_HIGHLIGHTED, TablerGlyph.HAND_STOP, 2);

    public static boolean drawRecipeBookToggle(GuiGraphicsExtractor graphics, Identifier sprite,
                                               int x, int y, int width, int height, int tint) {
        if (!sprite.getNamespace().equals("minecraft")) return false;
        UiArt face = switch (sprite.getPath()) {
            case "recipe_book/button" -> UiArt.RECIPE_BOOK_BUTTON;
            case "recipe_book/button_highlighted" -> UiArt.RECIPE_BOOK_BUTTON_HIGHLIGHTED;
            default -> null;
        };
        if (face == null || width != face.width() || height != face.height()) return false;
        if (face.drawTinted(graphics, x, y, tint)) {
            TablerGlyph.BOOK.draw(graphics, x + 4.3f, y + 1.65f, 1.7f, tint, true);
        }
        return true;
    }

    public boolean fits(int width, int height) {
        return width == normal.width() && height == normal.height();
    }

    public void draw(GuiGraphicsExtractor graphics, int x, int y, boolean focused, int tint) {
        (focused ? highlighted : normal).drawTinted(graphics, x, y, tint);
        // Nudge the hand right and down to optically center it above the ledge.
        float iconX = x + (normal.width() - ICON_SIZE) / 2f + 1f;
        float iconY = y + (normal.height() - ledge - ICON_SIZE) / 2f + 0.25f;
        icon.draw(graphics, iconX, iconY, ICON_SCALE, tint, true);
    }
}
