// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/** Remaining container sprite replacements; native slot item hints are deliberately untouched. */
public final class ContainerSpriteArt {
    private ContainerSpriteArt() {}

    public static boolean drawMapPreview(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft")) return false;
        if (width == 10 && height == 14 && sprite.getPath().equals("container/cartography_table/locked")) {
            TablerGlyph.LOCK.drawCentered(graphics, x + 5, y + 7, TablerGlyph.Size.COMPACT, 0xffffdf9c, true);
            return true;
        }
        var art = switch (sprite.getPath()) {
            case "container/cartography_table/map" -> UiArt.CARTOGRAPHY_PREVIEW_MAP;
            case "container/cartography_table/scaled_map" -> UiArt.CARTOGRAPHY_PREVIEW_SCALE;
            case "container/cartography_table/duplicated_map" -> UiArt.CARTOGRAPHY_PREVIEW_COPY;
            default -> null;
        };
        if (art == null || !art.matchesSize(width, height)) return false;
        art.draw(graphics, x, y);
        return true;
    }

    public static boolean drawEnchantingTier(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft") || width != 16 || height != 16) return false;
        String id = sprite.getPath();
        var tier = switch (id) {
            case "container/enchanting_table/level_1", "container/enchanting_table/level_1_disabled" -> TablerGlyph.NUMBER_1;
            case "container/enchanting_table/level_2", "container/enchanting_table/level_2_disabled" -> TablerGlyph.NUMBER_2;
            case "container/enchanting_table/level_3", "container/enchanting_table/level_3_disabled" -> TablerGlyph.NUMBER_3;
            default -> null;
        };
        if (tier == null) return false;
        tier.drawCentered(graphics, x + 8, y + 8, TablerGlyph.Size.STANDARD,
                id.endsWith("_disabled") ? 0xffaaa1ad : 0xfff2d6a3, true);
        return true;
    }
}
