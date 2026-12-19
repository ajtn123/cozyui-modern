// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;

/** Whole-sprite art for World Selection overlays and the Statistics item headers. */
public final class ListWidgetArt {
    private ListWidgetArt() {}

    public static boolean drawWorldAction(GuiGraphicsExtractor graphics, String path, int x, int y, int width, int height, int tint) {
        if (width != 32 || height != 32) return false;
        var art = switch (path) {
            case "world_list/join" -> UiArt.WORLD_LIST_JOIN;
            case "world_list/join_highlighted" -> UiArt.WORLD_LIST_JOIN_HIGHLIGHTED;
            case "world_list/marked_join" -> UiArt.WORLD_LIST_MARKED_JOIN;
            case "world_list/marked_join_highlighted" -> UiArt.WORLD_LIST_MARKED_JOIN_HIGHLIGHTED;
            case "world_list/error", "world_list/warning" -> UiArt.WORLD_LIST_NOTICE;
            case "world_list/error_highlighted" -> UiArt.WORLD_LIST_ERROR_HIGHLIGHTED;
            case "world_list/warning_highlighted" -> UiArt.WORLD_LIST_WARNING_HIGHLIGHTED;
            default -> null;
        };
        if (art == null) return false;
        art.drawTinted(graphics, x, y, tint);
        return true;
    }

    public static boolean drawStatistic(GuiGraphicsExtractor graphics, String path, int x, int y, int width, int height, int tint) {
        if (width != 18 || height != 18) return false;
        if (path.equals("statistics/header")) {
            UiArt.STATISTICS_HEADER.drawTinted(graphics, x, y, tint);
            return true;
        }
        var glyph = switch (path) {
            case "statistics/block_mined" -> TablerGlyph.PICK;
            case "statistics/item_broken" -> TablerGlyph.HAMMER_OFF;
            case "statistics/item_crafted" -> TablerGlyph.HAMMER;
            case "statistics/item_used" -> TablerGlyph.HAND_CLICK;
            case "statistics/item_picked_up" -> TablerGlyph.ARROW_UP_TO_ARC;
            case "statistics/item_dropped" -> TablerGlyph.ARROW_DOWN_TO_ARC;
            case "statistics/sort_up" -> TablerGlyph.CHEVRON_UP;
            case "statistics/sort_down" -> TablerGlyph.CHEVRON_DOWN;
            default -> null;
        };
        if (glyph == null) return false;
        boolean sort = path.startsWith("statistics/sort_");
        glyph.drawCentered(graphics, x + 9, y + 8.65f, sort ? TablerGlyph.Size.STANDARD : TablerGlyph.Size.LARGE,
                ARGB.multiply(tint, sort ? 0xffd1c5ff : 0xfff5f1f8), true);
        return true;
    }
}
