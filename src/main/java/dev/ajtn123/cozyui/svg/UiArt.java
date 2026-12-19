// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Fixed-layout slots with an active vanilla draw hook. Reserved paths do not belong here until wired. */
public enum UiArt {
    CHEST_3("gui/container/chest/three_rows", 176, 168), CHEST_6("gui/container/chest/six_rows", 176, 222),
    SLOT_HOVER("gui/container/chest/slot_hover", 20, 20), HOTBAR("hud/hotbar/background", 182, 22),
    XP_TRACK("hud/experience/track", 182, 5), XP_FILL("hud/experience/fill", 182, 5, 1),
    ACCESSIBILITY_NORMAL("gui/widget/accessibility/normal", 20, 20),
    ACCESSIBILITY_HIGHLIGHTED("gui/widget/accessibility/highlighted", 20, 20),
    ACCESSIBILITY_ICON("gui/widget/accessibility/hand_stop", 12, 12);

    private static final UiArt[] ALL = values();
    private final Identifier id;
    private final int width, height, errorRow;
    private SvgResources.Entry lastEntry;
    private int lastScale;
    private SvgPicture.Prepared prepared;
    private Component error;

    UiArt(String name, int width, int height) { this(name, width, height, 0); }

    UiArt(String name, int width, int height, int errorRow) {
        id = SvgResources.id(name);
        this.width = width;
        this.height = height;
        this.errorRow = errorRow;
    }

    static void warm() {
        for (UiArt art : ALL) art.update();
    }

    private void update() {
        var entry = SvgResources.lookup(id);
        int scale = Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
        if (entry == lastEntry && scale == lastScale) return;
        lastEntry = entry;
        lastScale = scale;
        prepared = null;
        error = null;
        switch (entry) {
            case SvgResources.Ready asset -> {
                try {
                    prepared = asset.picture().prepare(width, height, scale);
                } catch (IllegalArgumentException ex) {
                    error = SvgResources.Problem.UNPREPARABLE.label(id);
                    LogUtils.getLogger().warn("Cannot prepare CozyUI Modern SVG {} at GUI scale {}: {}", id, scale, ex.getMessage());
                }
            }
            case SvgResources.Problem problem -> error = problem.label(id);
        }
    }

    int width() { return width; }
    int height() { return height; }

    public boolean draw(GuiGraphicsExtractor graphics, int x, int y) { return draw(graphics, x, y, width); }

    /** Returns true only if the picture, rather than its diagnostic, was submitted. */
    public boolean draw(GuiGraphicsExtractor graphics, int x, int y, int clipWidth) {
        return draw(graphics, x, y, clipWidth, -1);
    }

    void drawTinted(GuiGraphicsExtractor graphics, int x, int y, int tint) {
        draw(graphics, x, y, width, tint);
    }

    private boolean draw(GuiGraphicsExtractor graphics, int x, int y, int clipWidth, int tint) {
        update();
        if (prepared != null) {
            GuiSvg.draw(graphics, prepared, x, y, tint, clipWidth);
            return true;
        }
        var font = Minecraft.getInstance().font;
        int line = font.lineHeight + 3;
        int textY = switch (this) {
            case CHEST_3, CHEST_6 -> Math.max(0, y - line);
            // Leave room for the status icons above the XP bar and separate the track/fill errors.
            case XP_TRACK, XP_FILL -> y - 12 - (errorRow + 1) * line;
            default -> y + 2;
        };
        int textX = x + 2;
        graphics.fill(textX - 1, textY - 1, textX + font.width(error) + 1, textY + font.lineHeight + 1, 0xe6000000);
        graphics.text(font, error, textX, textY, 0xffff8080);
        return false;
    }
}
