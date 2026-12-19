// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Resource-backed rectangular panels with fixed radii and insets at Minecraft's layout size. */
public enum InsetPanelArt {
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
    INWORLD_MENU_BACKGROUND("gui/screen/inworld/menu_background");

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

    public void drawSlice(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int clipX, int clipWidth) {
        drawSlice(graphics, x, y, width, height, clipX, clipWidth, -1);
    }

    private boolean drawSlice(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int clipX, int clipWidth, int tint) {
        if (clipWidth <= 0 || width <= 0 || height <= 0 || tint >>> 24 == 0) return false;
        update(width, height);
        if (prepared == null) {
            UiArt.drawDiagnostic(graphics, error, clipX + 2, y + 2);
            return false;
        }
        boolean slice = clipWidth != width || clipX != x;
        if (slice) graphics.enableScissor(clipX, y, clipX + clipWidth, y + height);
        try {
            GuiSvg.draw(graphics, prepared, x, y, tint, width);
        } finally {
            if (slice) graphics.disableScissor();
        }
        return true;
    }
}
