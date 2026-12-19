// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.SmithingMenu;

public final class ContainerArt {
    private static final String[] BEACON_TIERS = {"1", "2", "3", "4"};
    private static final int ICON_COLOR = 0xfff3f5fa;

    private ContainerArt() {}

    /** The 9×3 storage grid plus hotbar, anchored to Minecraft's first storage item. */
    public static void drawPlayerInventory(GuiGraphicsExtractor graphics, int x, int y, Slot firstStorage) {
        UiArt.PLAYER_INVENTORY.draw(graphics, x + firstStorage.x - 8, y + firstStorage.y - 8);
    }

    public static void drawAnvil(GuiGraphicsExtractor graphics, int x, int y, AnvilMenu menu) {
        if (UiArt.ANVIL_WORKSTATION.draw(graphics, x, y)) {
            TablerGlyph.HAMMER.drawCentered(graphics, x + 25, y + 19.5f, TablerGlyph.Size.DISPLAY, 0xff28333f, false);
            TablerGlyph.PLUS.drawCentered(graphics, x + 58, y + 55, TablerGlyph.Size.STANDARD, ICON_COLOR, true);
            if ((!menu.getSlot(0).hasItem() && !menu.getSlot(1).hasItem()) || menu.getSlot(menu.getResultSlot()).hasItem()) {
                drawStatus(graphics, x + 113, y + 55, false);
            }
        }
        drawPlayerInventory(graphics, x, y, menu.getSlot(3));
    }

    public static void drawSmithing(GuiGraphicsExtractor graphics, int x, int y, SmithingMenu menu) {
        drawPlayerInventory(graphics, x, y, menu.getSlot(4));
        if (UiArt.SMITHING_WORKSTATION.draw(graphics, x, y)) {
            TablerGlyph.HAMMER.drawCentered(graphics, x + 24, y + 23, TablerGlyph.Size.DISPLAY, 0xff382e47, false);
            drawStatus(graphics, x + 79, y + 56, menu.hasRecipeError());
        }
    }

    /** Align both status glyphs by their visible bounds, not by the font's text origin. */
    public static void drawStatus(GuiGraphicsExtractor graphics, float centerX, float centerY, boolean invalid) {
        if (invalid) {
            TablerGlyph.X.drawCentered(graphics, centerX, centerY, TablerGlyph.Size.STANDARD, 0xfff07161, true);
        } else {
            TablerGlyph.ARROW_RIGHT.drawCentered(graphics, centerX, centerY, TablerGlyph.Size.STANDARD, ICON_COLOR, true);
        }
    }

    public static void drawCartographyIcons(GuiGraphicsExtractor graphics, int x, int y, boolean invalid) {
        TablerGlyph.PLUS.drawCentered(graphics, x + 23, y + 41.5f, TablerGlyph.Size.STANDARD, ICON_COLOR, true);
        drawStatus(graphics, x + 49, y + 41.5f, invalid);
    }

    public static void drawBeacon(GuiGraphicsExtractor graphics, int x, int y, BeaconMenu menu) {
        drawPlayerInventory(graphics, x, y, menu.getSlot(1));
        if (UiArt.BEACON_WORKSTATION.draw(graphics, x, y)) {
            var font = Minecraft.getInstance().font;
            for (int tier = 0; tier < BEACON_TIERS.length; tier++) {
                int left = x + (tier == 3 ? 157 : 17);
                int top = y + 25 + (tier == 3 ? 0 : tier * 25);
                TablerGlyph.PYRAMID.drawCentered(graphics, left + 6, top + 6, TablerGlyph.Size.LARGE, 0xffbce2dd, false);
                graphics.text(font, BEACON_TIERS[tier], left + 13, top + 2, ICON_COLOR, false);
            }
        }
    }
}
