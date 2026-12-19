// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

/** Selected draw slots from the GTOCEuM pack's pinned mod builds. Unknown sprites and atlas regions stay native. */
public final class PackModArt {
    private static final Identifier APPLESKIN = Identifier.fromNamespaceAndPath("appleskin", "textures/icons.png");
    private static final int ARMOR = 0xffdce7f3, EMPTY = 0xff565b65, EXTRA_ARMOR = 0xffc6a6ff;

    private PackModArt() {}

    public static boolean drawSprite(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height, int tint) {
        return switch (sprite.getNamespace()) {
            case "appleskin" -> sprite.getPath().equals("tooltip_hunger_outline") && width == 9 && height == 9
                    && drawFixed(graphics, UiArt.APPLESKIN_TOOLTIP_HUNGER, x, y, tint);
            case "overflowingbars" -> width == 9 && height == 9 && drawOverflow(graphics, sprite.getPath(), x, y, tint);
            case "jade" -> drawJade(graphics, sprite.getPath(), x, y, width, height, tint);
            case "jei" -> drawJei(graphics, sprite, x, y, width, height, tint);
            default -> false;
        };
    }

    private static boolean drawOverflow(GuiGraphicsExtractor graphics, String path, int x, int y, int tint) {
        switch (path) {
            case "hud/armor/empty" -> UiArt.PIP_ARMOR.drawTinted(graphics, x, y, ARGB.multiply(tint, EMPTY));
            case "hud/armor/full" -> UiArt.PIP_ARMOR.drawTinted(graphics, x, y, ARGB.multiply(tint, ARMOR));
            case "hud/armor/layer_full" -> UiArt.PIP_ARMOR.drawTinted(graphics, x, y, ARGB.multiply(tint, EXTRA_ARMOR));
            case "hud/armor/half" -> drawArmorHalf(graphics, x, y, tint, ARMOR, EMPTY);
            case "hud/armor/layer_half" -> drawArmorHalf(graphics, x, y, tint, EXTRA_ARMOR, EMPTY);
            case "hud/armor/mixed" -> drawArmorHalf(graphics, x, y, tint, EXTRA_ARMOR, ARMOR);
            case "hud/armor/mixed_mirrored" -> drawArmorHalf(graphics, x, y, tint, ARMOR, EXTRA_ARMOR);
            case "hud/heart/layer_full", "hud/heart/layer_full_blinking", "hud/heart/layer_half", "hud/heart/layer_half_blinking",
                 "hud/heart/layer_hardcore_full", "hud/heart/layer_hardcore_full_blinking", "hud/heart/layer_hardcore_half",
                 "hud/heart/layer_hardcore_half_blinking" -> {
                var art = path.startsWith("hud/heart/layer_hardcore_") ? UiArt.PIP_HEART_HARDCORE : UiArt.PIP_HEART;
                var color = path.endsWith("_blinking") ? 0xffefe0ff : 0xffc78df5;
                art.drawTintedSlice(graphics, x, y, 0, path.contains("_half") ? 5 : 9, ARGB.multiply(tint, color));
            }
            default -> { return false; }
        }
        return true;
    }

    private static void drawArmorHalf(GuiGraphicsExtractor graphics, int x, int y, int tint, int left, int right) {
        if (UiArt.PIP_ARMOR.drawTintedSlice(graphics, x, y, 0, 5, ARGB.multiply(tint, left))) {
            UiArt.PIP_ARMOR.drawTintedSlice(graphics, x, y, 5, 9, ARGB.multiply(tint, right));
        }
    }

    private static boolean drawJade(GuiGraphicsExtractor graphics, String path, int x, int y, int width, int height, int tint) {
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
                if (width < 28 || height < 28 || (width - 12) % 16 != 0 || (height - 12) % 16 != 0) return false;
                // JEI draws these after the main panel and overlaps it by six units. End at the seam.
                int visible = width - 6;
                return InsetPanelArt.JEI_SIDE_TAB.drawSlice(graphics, x, y, visible + 5, height, x, visible, tint);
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

    // The callers supply unscaled source regions in 256-unit atlases. Match the source and destination to avoid catching other icons.
    public static boolean drawAtlasRegion(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, float u, float v,
                                          int width, int height, int tint) {
        if (height == 9 && APPLESKIN.equals(texture)) {
            if (width == 9 && v == 0) {
                int from = u == 0 ? 6 : u == 9 ? 4 : u == 18 ? 2 : u == 27 ? 0 : -1;
                if (from < 0) return false;
                UiArt.APPLESKIN_SATURATION.drawTintedSlice(graphics, x, y, from, 9, tint);
                return true;
            }
            if (width > 0 && width <= 81 && v == 18 && u == 81 - width) {
                UiArt.APPLESKIN_EXHAUSTION.drawTintedSlice(graphics, x - (int) u, y, (int) u, 81, tint);
                return true;
            }
        }
        return false;
    }

    private static boolean drawPanel(GuiGraphicsExtractor graphics, InsetPanelArt art, int x, int y, int width, int height, int tint) {
        if (width < 8 || height < 8) return false;
        art.drawTinted(graphics, x, y, width, height, tint);
        return true;
    }

    private static boolean drawFixed(GuiGraphicsExtractor graphics, UiArt art, int x, int y, int tint) {
        art.drawTinted(graphics, x, y, tint);
        return true;
    }
}
