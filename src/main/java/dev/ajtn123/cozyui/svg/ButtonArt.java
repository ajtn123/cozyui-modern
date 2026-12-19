// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/** Fixed-size SVG faces with a font glyph centered above the bottom ledge. */
public record ButtonArt(UiArt normal, UiArt highlighted, TablerGlyph icon, int ledge) {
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
            TablerGlyph.BOOK.drawCentered(graphics, x + width / 2f, y + height / 2f - 1, TablerGlyph.Size.LARGE, tint, true);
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
