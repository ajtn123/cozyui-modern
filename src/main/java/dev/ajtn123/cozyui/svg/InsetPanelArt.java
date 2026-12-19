// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Resource-backed rectangular panels with fixed radii and insets at Minecraft's layout size. */
public enum InsetPanelArt {
    RECIPE_CHOICES("gui/overlay/recipe_book/choices"),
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

    public void drawSlice(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int clipX, int clipWidth) {
        if (clipWidth <= 0 || width <= 0 || height <= 0) return;
        update(width, height);
        if (prepared == null) {
            UiArt.drawDiagnostic(graphics, error, clipX + 2, y + 2);
            return;
        }
        boolean slice = clipWidth != width || clipX != x;
        if (slice) graphics.enableScissor(clipX, y, clipX + clipWidth, y + height);
        try {
            GuiSvg.draw(graphics, prepared, x, y, -1, width);
        } finally {
            if (slice) graphics.disableScissor();
        }
    }
}
