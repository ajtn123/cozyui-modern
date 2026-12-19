// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;

/** Whole toast sprites only; Minecraft still lays out the text, items, progress, and queue. */
public final class ToastArt {
    private ToastArt() {}

    public static boolean draw(GuiGraphicsExtractor graphics, String path, int x, int y, int width, int height, int tint) {
        InsetPanelArt panel = switch (path) {
            case "toast/advancement" -> width == 160 && height == 32 ? InsetPanelArt.TOAST_ADVANCEMENT : null;
            case "toast/recipe" -> width == 160 && height == 32 ? InsetPanelArt.TOAST_RECIPE : null;
            case "toast/tutorial" -> width == 160 && height >= 32 ? InsetPanelArt.TOAST_TUTORIAL : null;
            case "toast/system" -> width >= 160 && height >= 32 ? InsetPanelArt.TOAST_SYSTEM : null;
            case "toast/now_playing" -> width >= 37 && height == 30 ? InsetPanelArt.TOAST_NOW_PLAYING : null;
            default -> null;
        };
        if (panel != null) {
            if (panel.drawTinted(graphics, x, y, width, height, tint) && panel == InsetPanelArt.TOAST_SYSTEM) {
                TablerGlyph.EXCLAMATION_MARK.drawCentered(graphics, x + 9, y + 10, TablerGlyph.Size.STANDARD,
                        ARGB.multiply(0xffffe38b, tint), true);
            }
            return true;
        }
        if (width != 20 || height != 20) return false;
        UiArt icon = switch (path) {
            case "toast/movement_keys" -> UiArt.TOAST_MOVEMENT_KEYS;
            case "toast/mouse" -> UiArt.TOAST_MOUSE;
            case "toast/right_click" -> UiArt.TOAST_RIGHT_CLICK;
            case "toast/wooden_planks" -> UiArt.TOAST_WOODEN_PLANKS;
            default -> null;
        };
        if (icon != null) {
            icon.drawTinted(graphics, x, y, tint);
            return true;
        }
        var glyph = switch (path) {
            case "toast/tree" -> TablerGlyph.TREE;
            case "toast/recipe_book" -> TablerGlyph.BOOK;
            case "toast/social_interactions" -> TablerGlyph.MESSAGE_CIRCLE;
            default -> null;
        };
        if (glyph == null) return false;
        int color = path.equals("toast/social_interactions") ? 0xff374c73 : 0xff325f46;
        glyph.drawCentered(graphics, x + 10, y + 10, TablerGlyph.Size.PROGRESS, ARGB.multiply(color, tint), false);
        return true;
    }
}
