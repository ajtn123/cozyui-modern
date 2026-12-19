// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

/** Art replacements for the live sprites split from the legacy menu texture sheets. */
public final class MenuControlArt {
    private MenuControlArt() {}

    private record Action(int x, int y, UiArt normal, UiArt highlighted) {
        void draw(GuiGraphicsExtractor graphics, int rowX, int rowY, boolean focus) {
            (focus ? highlighted : normal).draw(graphics, rowX + x, rowY + y);
        }
    }

    private static final Action JOIN = new Action(16, 5, UiArt.LIST_ACTION_RIGHT, UiArt.LIST_ACTION_RIGHT_HIGHLIGHTED);
    private static final Action SELECT = new Action(8, 5, UiArt.LIST_ACTION_RIGHT, UiArt.LIST_ACTION_RIGHT_HIGHLIGHTED);
    private static final Action UNSELECT = new Action(0, 5, UiArt.LIST_ACTION_LEFT, UiArt.LIST_ACTION_LEFT_HIGHLIGHTED);
    private static final Action SERVER_UP = new Action(2, 2, UiArt.LIST_ACTION_UP, UiArt.LIST_ACTION_UP_HIGHLIGHTED);
    private static final Action SERVER_DOWN = new Action(2, 17, UiArt.LIST_ACTION_DOWN, UiArt.LIST_ACTION_DOWN_HIGHLIGHTED);
    private static final Action PACK_UP = new Action(18, 2, UiArt.LIST_ACTION_UP, UiArt.LIST_ACTION_UP_HIGHLIGHTED);
    private static final Action PACK_DOWN = new Action(18, 17, UiArt.LIST_ACTION_DOWN, UiArt.LIST_ACTION_DOWN_HIGHLIGHTED);

    public static boolean drawListAction(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft") || width != 32 || height != 32) return false;
        String path = sprite.getPath();
        Action action = switch (path) {
            case "server_list/join", "server_list/join_highlighted" -> JOIN;
            case "server_list/move_up", "server_list/move_up_highlighted" -> SERVER_UP;
            case "server_list/move_down", "server_list/move_down_highlighted" -> SERVER_DOWN;
            case "transferable_list/select", "transferable_list/select_highlighted" -> SELECT;
            case "transferable_list/unselect", "transferable_list/unselect_highlighted" -> UNSELECT;
            case "transferable_list/move_up", "transferable_list/move_up_highlighted" -> PACK_UP;
            case "transferable_list/move_down", "transferable_list/move_down_highlighted" -> PACK_DOWN;
            default -> null;
        };
        if (action == null) return false;
        action.draw(graphics, x, y, path.endsWith("_highlighted"));
        return true;
    }

    public static boolean drawSlider(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height, int tint) {
        if (!sprite.getNamespace().equals("minecraft") || width < 8 || height < 12) return false;
        var art = switch (sprite.getPath()) {
            case "widget/slider" -> InsetPanelArt.SLIDER_TRACK;
            case "widget/slider_highlighted" -> InsetPanelArt.SLIDER_TRACK_FOCUSED;
            case "widget/slider_handle" -> width == 8 ? InsetPanelArt.SLIDER_HANDLE : null;
            case "widget/slider_handle_highlighted" -> width == 8 ? InsetPanelArt.SLIDER_HANDLE_HIGHLIGHTED : null;
            default -> null;
        };
        if (art == null) return false;
        art.drawTinted(graphics, x, y, width, height, tint);
        return true;
    }

    public static boolean drawSocialButton(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height, int tint) {
        if (!sprite.getNamespace().equals("minecraft") || width != 20 || height != 20) return false;
        String path = sprite.getPath();
        TablerGlyph icon = switch (path) {
            case "social_interactions/report_button", "social_interactions/report_button_disabled",
                 "social_interactions/report_button_highlighted" -> TablerGlyph.ALERT_TRIANGLE;
            case "social_interactions/mute_button", "social_interactions/mute_button_highlighted" -> TablerGlyph.MESSAGE_CIRCLE_OFF;
            case "social_interactions/unmute_button", "social_interactions/unmute_button_highlighted" -> TablerGlyph.MESSAGE_CIRCLE;
            default -> null;
        };
        if (icon == null) return false;
        boolean disabled = path.endsWith("_disabled");
        UiArt face = disabled ? UiArt.SOCIAL_REPORT_DISABLED
                : path.endsWith("_highlighted") ? UiArt.SOCIAL_BUTTON_HIGHLIGHTED : UiArt.SOCIAL_BUTTON;
        if (face.drawTinted(graphics, x, y, tint)) {
            int color = ARGB.multiply(tint, disabled ? 0xffb0acb2 : 0xfff5f5fb);
            icon.drawCentered(graphics, x + 10, y + 9, TablerGlyph.Size.LARGE, color, true);
        }
        return true;
    }

    public static boolean drawDialogWarning(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height, int tint) {
        if (!sprite.getNamespace().equals("minecraft") || width != 20 || height != 20) return false;
        UiArt face = switch (sprite.getPath()) {
            case "dialog/warning_button" -> UiArt.DIALOG_WARNING;
            case "dialog/warning_button_highlighted" -> UiArt.DIALOG_WARNING_HIGHLIGHTED;
            case "dialog/warning_button_disabled" -> UiArt.DIALOG_WARNING_DISABLED;
            default -> null;
        };
        if (face == null) return false;
        if (face.drawTinted(graphics, x, y, tint)) {
            int color = ARGB.multiply(tint, face == UiArt.DIALOG_WARNING_DISABLED ? 0xffb4a582 : 0xffffdc7b);
            TablerGlyph.ALERT_TRIANGLE.drawCentered(graphics, x + 10, y + 9, TablerGlyph.Size.LARGE, color, true);
        }
        return true;
    }

    public static void drawSocialSearch(GuiGraphicsExtractor graphics, int x, int y) {
        TablerGlyph.SEARCH.drawCentered(graphics, x + 6, y + 6, TablerGlyph.Size.STANDARD, 0xffdadbe4, true);
    }
}
