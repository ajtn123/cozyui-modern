// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.Slot;

/** The brewing stand panel and its three vanilla-clipped indicators. */
public final class BrewingArt {
    private static final int ARROW_X = 78;
    private static final int ARROW_Y = 36;
    private static final int ARROW_SIZE = 18;
    private static final int VANILLA_ARROW_X = 97;
    private static final int VANILLA_ARROW_Y = 16;
    private static final int METER_SHIFT_X = -5; // Center the fuel and bubble clips over the left bottle slot.
    private static final int FUEL_SHIFT_Y = -1; // Leave room for the bar's shadow above the bottle well.

    private BrewingArt() {}

    public static void drawBackground(GuiGraphicsExtractor graphics, int x, int y, Slot firstStorage) {
        ContainerArt.drawPlayerInventory(graphics, x, y, firstStorage);
        if (UiArt.BREWING_WORKSTATION.draw(graphics, x, y)) {
            // Like the SVG meters, the arrow casts one fixed shadow, not another shadow on each clipped fill.
            drawArrow(graphics, x + ARROW_X + 1, y + ARROW_Y + 1, 0xff60473b);
            drawArrow(graphics, x + ARROW_X, y + ARROW_Y, 0xff7d6455);
        }
    }

    public static boolean drawProgress(GuiGraphicsExtractor graphics, String sprite, int spriteWidth, int spriteHeight,
                                       int u, int v, int x, int y, int width, int height) {
        UiArt art = switch (sprite) {
            case "container/brewing_stand/fuel_length" -> UiArt.BREWING_FUEL;
            case "container/brewing_stand/bubbles" -> UiArt.BREWING_BUBBLES;
            default -> null;
        };
        boolean arrow = sprite.equals("container/brewing_stand/brew_progress") && spriteWidth == 9 && spriteHeight == 28;
        if (!arrow && (art == null || art.width() != spriteWidth || art.height() != spriteHeight)) return false;
        if (width <= 0 || height <= 0) return true;
        if (arrow) {
            // Move the vanilla top-to-bottom crop to the square between ingredient and bottle slots.
            int left = x - u - VANILLA_ARROW_X + ARROW_X;
            int top = y - v - VANILLA_ARROW_Y + ARROW_Y;
            int visibleHeight = Mth.ceil(height * (float) ARROW_SIZE / spriteHeight);
            graphics.enableScissor(left, top, left + ARROW_SIZE, top + visibleHeight);
            try {
                drawArrow(graphics, left, top, 0xfffff2db);
            } finally {
                graphics.disableScissor();
            }
        } else {
            int left = x + METER_SHIFT_X;
            int top = y + (art == UiArt.BREWING_FUEL ? FUEL_SHIFT_Y : 0);
            graphics.enableScissor(left, top, left + width, top + height);
            try {
                art.draw(graphics, left - u, top - v);
            } finally {
                graphics.disableScissor();
            }
        }
        return true;
    }

    private static void drawArrow(GuiGraphicsExtractor graphics, int x, int y, int color) {
        TablerGlyph.ARROW_DOWN.drawCentered(graphics, x + ARROW_SIZE / 2f, y + ARROW_SIZE / 2f, TablerGlyph.Size.PROGRESS, color, false);
    }
}
