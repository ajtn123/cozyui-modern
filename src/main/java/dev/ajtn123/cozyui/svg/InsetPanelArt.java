// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Resource-backed rectangular panels with fixed radii and insets at the caller's layout size. */
public enum InsetPanelArt {
    JADE_DARK("compat/jade/dark"),
    JADE_WAILA("compat/jade/waila"),
    JADE_CREATE("compat/jade/create"),
    JEI_RECIPE_PANEL("compat/jei/recipe_panel"),
    JEI_LIST_PANEL("compat/jei/list_panel"),
    JEI_SIDE_TAB("compat/jei/side_tab"),
    JEI_SLOT("compat/jei/slot"),
    JEI_PRESSED("compat/jei/pressed"),
    JEI_PRESSED_HIGHLIGHTED("compat/jei/pressed_highlighted"),
    CHAT_LINE("hud/chat/line"),
    CHAT_INPUT("hud/chat/input"),
    SCOREBOARD_HEADER("hud/scoreboard/header"),
    SCOREBOARD_BODY("hud/scoreboard/body"),
    PLAYER_LIST_PANEL("hud/player_list/panel"),
    PLAYER_LIST_ROW("hud/player_list/row"),
    SUBTITLE_BACKDROP("hud/subtitles/backdrop"),
    BUNDLE_FILL("gui/container/bundle/fill"),
    BUNDLE_FULL("gui/container/bundle/full"),
    RECIPE_CHOICES("gui/overlay/recipe_book/choices"),
    POPUP_BACKGROUND("gui/overlay/popup/background"),
    TOAST_ADVANCEMENT("gui/overlay/toast/advancement"),
    TOAST_NOW_PLAYING("gui/overlay/toast/now_playing"),
    TOAST_RECIPE("gui/overlay/toast/recipe"),
    TOAST_SYSTEM("gui/overlay/toast/system"),
    TOAST_TUTORIAL("gui/overlay/toast/tutorial"),
    BUTTON_NORMAL("gui/widget/button/normal"),
    BUTTON_DISABLED("gui/widget/button/disabled"),
    BUTTON_HIGHLIGHTED("gui/widget/button/highlighted"),
    BUTTON_FOCUS_RIM("gui/widget/button/focus_rim"),
    BUTTON_SILHOUETTE("gui/widget/button/silhouette"),
    SOCIAL_PANEL("gui/screen/social/panel"),
    WIDGET_SCROLLER("gui/widget/shared/scroller"),
    WIDGET_SCROLLER_BACKGROUND("gui/widget/shared/scroller_background"),
    WIDGET_TEXT_FIELD("gui/widget/shared/text_field"),
    WIDGET_TEXT_FIELD_HIGHLIGHTED("gui/widget/shared/text_field_highlighted"),
    WIDGET_PREEDIT("gui/widget/shared/preedit"),
    WIDGET_TAB("gui/widget/shared/tab"),
    WIDGET_TAB_HIGHLIGHTED("gui/widget/shared/tab_highlighted"),
    WIDGET_TAB_SELECTED("gui/widget/shared/tab_selected"),
    WIDGET_TAB_SELECTED_HIGHLIGHTED("gui/widget/shared/tab_selected_highlighted"),
    WIDGET_SLOT_FRAME("gui/widget/shared/slot_frame"),
    SLIDER_TRACK("gui/widget/slider/track"),
    SLIDER_TRACK_FOCUSED("gui/widget/slider/track_focused"),
    SLIDER_HANDLE("gui/widget/slider/handle"),
    SLIDER_HANDLE_HIGHLIGHTED("gui/widget/slider/handle_highlighted"),
    CARD("gui/screen/advancements/widget/card"),
    OBTAINED("gui/screen/advancements/widget/bar_obtained"),
    UNOBTAINED("gui/screen/advancements/widget/bar_unobtained"),
    INVENTORY_EFFECT("gui/container/inventory/effect_background"),
    INVENTORY_EFFECT_AMBIENT("gui/container/inventory/effect_background_ambient"),
    LIST_SEPARATOR_SOLID("gui/widget/list_separator/solid"),
    LIST_SEPARATOR_SOFT("gui/widget/list_separator/soft"),
    INWORLD_LIST_SEPARATOR("gui/widget/list_separator/inworld"),
    LOADING_GRID("gui/screen/world_loading/grid"),
    LOADING_TRACK("gui/screen/world_loading/track"),
    LOADING_FILL("gui/screen/world_loading/fill"),
    LOADING_MESSAGE("gui/screen/world_loading/message"),
    LOADING_MESSAGE_FOCUSED("gui/screen/world_loading/message_focused"),
    MENU_BACKGROUND("gui/screen/menu/background"),
    MENU_LIST_BACKGROUND("gui/screen/menu/list_background"),
    MENU_TAB_HEADER("gui/screen/menu/tab_header"),
    INWORLD_MENU_BACKGROUND("gui/screen/inworld/menu_background"),
    INWORLD_LIST_BACKGROUND("gui/screen/inworld/list_background");

    private final Identifier id;
    private SvgResources.Entry lastEntry;
    private SvgPicture template;
    private Component sourceError, error;
    private int lastWidth, lastHeight, lastScale;
    private SvgPicture.Prepared prepared;

    InsetPanelArt(String name) {
        id = SvgResources.id(name);
    }

    private void update(int width, int height) {
        var entry = SvgResources.lookup(id);
        int scale = Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
        if (entry == lastEntry && width == lastWidth && height == lastHeight && scale == lastScale) return;
        if (entry != lastEntry) {
            lastEntry = entry;
            template = null;
            sourceError = null;
            if (entry instanceof SvgResources.Ready ready) {
                try {
                    template = ready.picture().asInsetPanel();
                } catch (IllegalArgumentException ex) {
                    sourceError = report(ex);
                }
            } else if (entry instanceof SvgResources.Problem problem) {
                sourceError = problem.label(id);
            }
        }
        lastWidth = width;
        lastHeight = height;
        lastScale = scale;
        prepared = null;
        error = sourceError;
        if (template != null) {
            try {
                prepared = template.prepare(width, height, scale);
            } catch (IllegalArgumentException ex) {
                error = report(ex);
            }
        }
    }

    private Component report(IllegalArgumentException ex) {
        LogUtils.getLogger().warn("Cannot prepare CozyUI Modern inset panel {}: {}", id, ex.getMessage());
        return SvgResources.Problem.UNPREPARABLE.label(id);
    }

    public void draw(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        drawSlice(graphics, x, y, width, height, x, width);
    }

    boolean drawTinted(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int tint) {
        return drawSlice(graphics, x, y, width, height, x, width, tint);
    }

    /** Replace a vanilla fill's RGB while keeping its exact option- and fade-controlled alpha. */
    public void drawBackdrop(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, int vanillaColor) {
        drawTinted(graphics, x0, y0, x1 - x0, y1 - y0, vanillaColor | 0x00ffffff);
    }

    /** Draw disjoint edge strips of a panel, without painting into the native content opening. */
    void drawFrame(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int edge, boolean bottom, int tint) {
        if (tint >>> 24 == 0) return;
        update(width, height);
        if (prepared == null) {
            UiArt.drawDiagnostic(graphics, error, x + 2, y + 2);
            return;
        }
        int right = x + width, lower = y + height;
        int sideEnd = bottom ? lower - edge : lower;
        drawFrameStrip(graphics, x, y, x, y, right, y + edge, tint);
        drawFrameStrip(graphics, x, y, x, y + edge, x + edge, sideEnd, tint);
        drawFrameStrip(graphics, x, y, right - edge, y + edge, right, sideEnd, tint);
        if (bottom) drawFrameStrip(graphics, x, y, x, sideEnd, right, lower, tint);
    }

    private void drawFrameStrip(GuiGraphicsExtractor graphics, int x, int y, int left, int top, int right, int bottom, int tint) {
        graphics.enableScissor(left, top, right, bottom);
        try {
            GuiSvg.draw(graphics, prepared, x, y, tint, lastWidth);
        } finally {
            graphics.disableScissor();
        }
    }

    public void drawSlice(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int clipX, int clipWidth) {
        drawSlice(graphics, x, y, width, height, clipX, clipWidth, -1);
    }

    boolean drawSlice(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int clipX, int clipWidth, int tint) {
        if (clipWidth <= 0 || width <= 0 || height <= 0 || tint >>> 24 == 0) return false;
        update(width, height);
        if (prepared == null) {
            UiArt.drawDiagnostic(graphics, error, clipX + 2, y + 2);
            return false;
        }
        // Intersect the slice in GuiSvg instead of pushing another GUI scissor.
        int from = clipX - x;
        GuiSvg.draw(graphics, prepared, x, y, tint, from, from + clipWidth);
        return true;
    }
}
