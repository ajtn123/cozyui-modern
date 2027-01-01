// SPDX-License-Identifier: GPL-3.0-only
package cc.aoii.cozyui.svg;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

/** Selected draw slots from the GTOCEuM pack's pinned mod builds. Unknown sprites and atlas regions stay native. */
public final class PackModArt {
    private PackModArt() {}

    public static boolean drawSprite(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height, int tint) {
        return switch (sprite.getNamespace()) {
            case "jade" -> drawJade(graphics, sprite.getPath(), x, y, width, height, tint);
            case "jei" -> drawJei(graphics, sprite, x, y, width, height, tint);
            default -> false;
        };
    }

    private static boolean drawJade(GuiGraphicsExtractor graphics, String path, int x, int y, int width, int height, int tint) {
        // Leave unusually small draws native: two 8-unit gutters and a 4-unit corner radius need 24 units.
        if (width < 24 || height < 24) return false;
        var art = switch (path) {
            case "tooltip/dark_background" -> InsetPanelArt.JADE_DARK;
            case "tooltip/waila_background" -> InsetPanelArt.JADE_WAILA;
            case "tooltip/create_background" -> InsetPanelArt.JADE_CREATE;
            default -> null;
        };
        return art != null && drawPanel(graphics, art, x, y, width, height, tint);
    }

    public static boolean drawJei(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height, int tint) {
        if (!sprite.getNamespace().equals("jei")) return false;
        switch (sprite.getPath()) {
            case "tab_selected", "tab_unselected" -> {
                if (width != 24 || height != 24) return false;
                var tab = sprite.getPath().equals("tab_selected") ? UiArt.JEI_TAB_SELECTED : UiArt.JEI_TAB_UNSELECTED;
                tab.drawTinted(graphics, x, y, tint);
                return true;
            }
            case "catalyst_tab_v2", "recipe_options_tab_v2" -> {
                // Skip the side backplates; JEI draws the slots and buttons separately.
                return true;
            }
        }
        var art = switch (sprite.getPath()) {
            case "gui_background_v2", "single_recipe_background_v2", "recipe_preview_background_v2" -> InsetPanelArt.JEI_RECIPE_PANEL;
            case "bookmark_list_background_v2", "ingredient_list_background_v2" -> InsetPanelArt.JEI_LIST_PANEL;
            case "bookmark_list_slot_background_v2", "ingredient_list_slot_background_v2", "recipe_catalyst_slot_background_v2" -> InsetPanelArt.JEI_SLOT;
            case "button_enabled_v2" -> InsetPanelArt.BUTTON_NORMAL;
            case "button_highlight_v2" -> InsetPanelArt.BUTTON_HIGHLIGHTED;
            case "button_disabled_v2" -> InsetPanelArt.BUTTON_DISABLED;
            case "button_pressed_v2" -> InsetPanelArt.JEI_PRESSED;
            case "button_pressed_highlight_v2" -> InsetPanelArt.JEI_PRESSED_HIGHLIGHTED;
            case "search_background_v2" -> InsetPanelArt.WIDGET_TEXT_FIELD;
            case "scrollbar_background_v2" -> InsetPanelArt.WIDGET_SCROLLER_BACKGROUND;
            case "scrollbar_marker_v2" -> InsetPanelArt.WIDGET_SCROLLER;
            default -> null;
        };
        if (art != null) return drawPanel(graphics, art, x, y, width, height, tint);
        if (width != 9 || height != 7) return false;
        var glyph = switch (sprite.getPath()) {
            case "icons/arrow_previous_v2" -> TablerGlyph.CHEVRON_LEFT;
            case "icons/arrow_next_v2" -> TablerGlyph.CHEVRON_RIGHT;
            default -> null;
        };
        if (glyph == null) return false;
        // The face ends above the lower ledge. Center the ink on the face without an offset shadow.
        glyph.drawCentered(graphics, x + 4.5f, y + 2.7f, TablerGlyph.Size.MINI, ARGB.multiply(tint, 0xfffaf7ff), false);
        return true;
    }

    private static boolean drawPanel(GuiGraphicsExtractor graphics, InsetPanelArt art, int x, int y, int width, int height, int tint) {
        if (width < 8 || height < 8) return false;
        art.drawTinted(graphics, x, y, width, height, tint);
        return true;
    }
}
