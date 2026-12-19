// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/** The modern draw slots corresponding to the legacy recipe-book sheet. */
public final class RecipeBookArt {
    private RecipeBookArt() {}

    public static boolean drawSearch(GuiGraphicsExtractor graphics, int x, int y, int width, int height, boolean focused) {
        if (width != 81 || height != 14) return false;
        UiArt face = focused ? UiArt.RECIPE_SEARCH_FOCUSED : UiArt.RECIPE_SEARCH;
        if (face.draw(graphics, x - 15, y - 2)) {
            TablerGlyph.SEARCH.drawCentered(graphics, x - 6.5f, y + 7, TablerGlyph.Size.COMPACT, 0xffdadbe4, true);
        }
        return true;
    }

    public static boolean drawFilter(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft")) return false;
        UiArt face = switch (sprite.getPath()) {
            case "recipe_book/filter_enabled", "recipe_book/furnace_filter_enabled" -> UiArt.RECIPE_FILTER_ON;
            case "recipe_book/filter_enabled_highlighted", "recipe_book/furnace_filter_enabled_highlighted" -> UiArt.RECIPE_FILTER_ON_FOCUS;
            case "recipe_book/filter_disabled", "recipe_book/furnace_filter_disabled" -> UiArt.RECIPE_FILTER_OFF;
            case "recipe_book/filter_disabled_highlighted", "recipe_book/furnace_filter_disabled_highlighted" -> UiArt.RECIPE_FILTER_OFF_FOCUS;
            default -> null;
        };
        // Expand one unit above and below the native filter so its face aligns with the search well.
        if (face == null || !face.matchesSize(width, height + 2)) return false;
        if (face.draw(graphics, x, y - 1)) {
            boolean enabled = face == UiArt.RECIPE_FILTER_ON || face == UiArt.RECIPE_FILTER_ON_FOCUS;
            int color = enabled ? 0xffb0ed95 : 0xffffa299;
            (enabled ? TablerGlyph.CHECK : TablerGlyph.X).drawCentered(graphics, x + 7.5f, y + 7.5f, TablerGlyph.Size.COMPACT, color, true);
            TablerGlyph.BOX.drawCentered(graphics, x + 18, y + 7.5f, TablerGlyph.Size.STANDARD, color, true);
        }
        return true;
    }

    public static boolean drawPage(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height, int tint) {
        if (!sprite.getNamespace().equals("minecraft")) return false;
        UiArt face = switch (sprite.getPath()) {
            case "recipe_book/page_backward", "recipe_book/page_forward" -> UiArt.RECIPE_PAGE;
            case "recipe_book/page_backward_highlighted", "recipe_book/page_forward_highlighted" -> UiArt.RECIPE_PAGE_FOCUS;
            default -> null;
        };
        if (face == null || !face.matchesSize(width, height)) return false;
        if (face.drawTinted(graphics, x, y, tint)) {
            TablerGlyph arrow = sprite.getPath().startsWith("recipe_book/page_backward") ? TablerGlyph.CHEVRON_LEFT : TablerGlyph.CHEVRON_RIGHT;
            arrow.drawCentered(graphics, x + 6, y + 8, TablerGlyph.Size.COMPACT, tint, true);
        }
        return true;
    }

    public static boolean drawTab(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft")) return false;
        UiArt face = switch (sprite.getPath()) {
            case "recipe_book/tab" -> UiArt.RECIPE_TAB;
            case "recipe_book/tab_selected" -> UiArt.RECIPE_TAB_SELECTED;
            default -> null;
        };
        return drawFace(graphics, face, x, y, width, height);
    }

    public static boolean drawSlot(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft")) return false;
        UiArt face = switch (sprite.getPath()) {
            case "recipe_book/slot_craftable" -> UiArt.RECIPE_SLOT_READY;
            case "recipe_book/slot_many_craftable" -> UiArt.RECIPE_SLOT_READY_GROUP;
            case "recipe_book/slot_uncraftable" -> UiArt.RECIPE_SLOT_MISSING;
            case "recipe_book/slot_many_uncraftable" -> UiArt.RECIPE_SLOT_MISSING_GROUP;
            default -> null;
        };
        return drawFace(graphics, face, x, y, width, height);
    }

    public static boolean drawChoice(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft")) return false;
        UiArt face = switch (sprite.getPath()) {
            case "recipe_book/crafting_overlay", "recipe_book/furnace_overlay" -> UiArt.RECIPE_CHOICE_READY;
            case "recipe_book/crafting_overlay_highlighted", "recipe_book/furnace_overlay_highlighted" -> UiArt.RECIPE_CHOICE_READY_FOCUS;
            case "recipe_book/crafting_overlay_disabled", "recipe_book/furnace_overlay_disabled" -> UiArt.RECIPE_CHOICE_MISSING;
            case "recipe_book/crafting_overlay_disabled_highlighted", "recipe_book/furnace_overlay_disabled_highlighted" -> UiArt.RECIPE_CHOICE_MISSING_FOCUS;
            default -> null;
        };
        return drawFace(graphics, face, x, y, width, height);
    }

    private static boolean drawFace(GuiGraphicsExtractor graphics, UiArt face, int x, int y, int width, int height) {
        if (face == null || !face.matchesSize(width, height)) return false;
        face.draw(graphics, x, y);
        return true;
    }
}
