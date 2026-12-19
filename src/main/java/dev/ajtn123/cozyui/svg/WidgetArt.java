// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;

/** Exact whole-sprite replacements; scroll geometry, text, caret and input stay in the native widgets. */
public final class WidgetArt {
    private WidgetArt() {}

    public static boolean draw(GuiGraphicsExtractor graphics, String path, int x, int y, int width, int height, int tint) {
        return switch (path) {
            case "widget/cross_button", "widget/cross_button_highlighted" -> drawIcon(graphics, x, y, width, height, tint,
                    path.endsWith("_highlighted") ? UiArt.WIDGET_CROSS_HIGHLIGHTED : UiArt.WIDGET_CROSS,
                    TablerGlyph.X, TablerGlyph.Size.COMPACT, 0xfff5f2fa);
            case "widget/locked_button", "widget/locked_button_disabled", "widget/locked_button_highlighted",
                 "widget/unlocked_button", "widget/unlocked_button_disabled", "widget/unlocked_button_highlighted" -> {
                boolean disabled = path.endsWith("_disabled");
                var face = disabled ? UiArt.WIDGET_LOCK_DISABLED
                        : path.endsWith("_highlighted") ? UiArt.WIDGET_LOCK_HIGHLIGHTED : UiArt.WIDGET_LOCK;
                var glyph = path.startsWith("widget/locked_") ? TablerGlyph.LOCK : TablerGlyph.LOCK_OPEN;
                yield drawIcon(graphics, x, y, width, height, tint, face, glyph, TablerGlyph.Size.LARGE,
                        disabled ? 0xffa29ca9 : 0xfff5f2fa);
            }
            case "widget/page_backward", "widget/page_backward_highlighted", "widget/page_forward", "widget/page_forward_highlighted" -> {
                if (width != 23 || height != 13) yield false;
                var glyph = path.startsWith("widget/page_backward") ? TablerGlyph.ARROW_BACK_UP : TablerGlyph.ARROW_FORWARD_UP;
                glyph.drawCentered(graphics, x + 11.5f, y + 6, TablerGlyph.Size.LARGE,
                        ARGB.multiply(path.endsWith("_highlighted") ? 0xffa83b30 : 0xff60442e, tint), false);
                yield true;
            }
            case "widget/scroller" -> width == 6 && drawPanel(graphics, InsetPanelArt.WIDGET_SCROLLER, x, y, width, height, tint);
            case "widget/scroller_background" -> width == 6 && drawPanel(graphics, InsetPanelArt.WIDGET_SCROLLER_BACKGROUND, x, y, width, height, tint);
            case "widget/text_field" -> drawPanel(graphics, InsetPanelArt.WIDGET_TEXT_FIELD, x, y, width, height, tint);
            case "widget/text_field_highlighted" -> drawPanel(graphics, InsetPanelArt.WIDGET_TEXT_FIELD_HIGHLIGHTED, x, y, width, height, tint);
            case "widget/preedit" -> height == 19 && drawPanel(graphics, InsetPanelArt.WIDGET_PREEDIT, x, y, width, height, tint);
            case "widget/tab" -> height == 24 && drawPanel(graphics, InsetPanelArt.WIDGET_TAB, x, y, width, height, tint);
            case "widget/tab_highlighted" -> height == 24 && drawPanel(graphics, InsetPanelArt.WIDGET_TAB_HIGHLIGHTED, x, y, width, height, tint);
            case "widget/tab_selected", "widget/tab_selected_highlighted" -> {
                if (width < 6 || height != 24) yield false;
                var frame = path.endsWith("_highlighted") ? InsetPanelArt.WIDGET_TAB_SELECTED_HIGHLIGHTED : InsetPanelArt.WIDGET_TAB_SELECTED;
                frame.drawFrame(graphics, x, y, width, height, 2, false, tint);
                yield true;
            }
            case "widget/slot_frame" -> {
                int edge = switch (width) {
                    case 40 -> 1; // Template selector
                    case 60 -> 2; // World reset choices
                    case 80 -> 3; // World slots and broken-world picker
                    default -> 0;
                };
                if (width != height || edge == 0) yield false;
                InsetPanelArt.WIDGET_SLOT_FRAME.drawFrame(graphics, x, y, width, height, edge, true, tint);
                yield true;
            }
            default -> false;
        };
    }

    private static boolean drawIcon(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int tint,
                                    UiArt face, TablerGlyph glyph, TablerGlyph.Size size, int color) {
        if (!face.matchesSize(width, height)) return false;
        if (face.drawTinted(graphics, x, y, tint)) {
            glyph.drawCentered(graphics, x + width / 2f, y + height / 2f - .55f, size, ARGB.multiply(color, tint), true);
        }
        return true;
    }

    private static boolean drawPanel(GuiGraphicsExtractor graphics, InsetPanelArt art, int x, int y, int width, int height, int tint) {
        if (width < 6 || height < 6) return false;
        art.drawTinted(graphics, x, y, width, height, tint);
        return true;
    }
}
