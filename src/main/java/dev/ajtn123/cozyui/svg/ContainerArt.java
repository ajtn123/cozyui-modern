// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.Slot;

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
            TablerGlyph.HAMMER.draw(graphics, x + 12, y + 4, 4, 0xff28333f, false);
            TablerGlyph.PLUS.draw(graphics, x + 53, y + 48, 1.7f, ICON_COLOR, true);
            if ((!menu.getSlot(0).hasItem() && !menu.getSlot(1).hasItem()) || menu.getSlot(menu.getResultSlot()).hasItem()) {
                drawAnvilStatus(graphics, x + 113, y + 55, false);
            }
        }
        drawPlayerInventory(graphics, x, y, menu.getSlot(3));
    }

    /** Align both status glyphs by their visible bounds, not by the font's text origin. */
    public static void drawAnvilStatus(GuiGraphicsExtractor graphics, int centerX, int centerY, boolean invalid) {
        if (invalid) {
            TablerGlyph.X.draw(graphics, centerX - 4.75f, centerY - 7.5f, 2, 0xfff07161, true);
        } else {
            TablerGlyph.ARROW_RIGHT.draw(graphics, centerX - 5, centerY - 7.25f, 1.9f, ICON_COLOR, true);
        }
    }

    public static void drawCartographyIcons(GuiGraphicsExtractor graphics, int x, int y, boolean invalid) {
        TablerGlyph.PLUS.draw(graphics, x + 18.75f, y + 35, 1.7f, ICON_COLOR, true);
        if (invalid) {
            TablerGlyph.X.draw(graphics, x + 44.25f, y + 34.5f, 2, 0xfff07161, true);
        } else {
            TablerGlyph.ARROW_RIGHT.draw(graphics, x + 43.25f, y + 33.5f, 2.2f, ICON_COLOR, true);
        }
    }

    public static void drawBeacon(GuiGraphicsExtractor graphics, int x, int y, BeaconMenu menu) {
        drawPlayerInventory(graphics, x, y, menu.getSlot(1));
        if (UiArt.BEACON_WORKSTATION.draw(graphics, x, y)) {
            var font = Minecraft.getInstance().font;
            for (int tier = 0; tier < BEACON_TIERS.length; tier++) {
                int left = x + (tier == 3 ? 157 : 17);
                int top = y + 25 + (tier == 3 ? 0 : tier * 25);
                TablerGlyph.PYRAMID.draw(graphics, left, top, 1.55f, 0xffbce2dd, false);
                graphics.text(font, BEACON_TIERS[tier], left + 13, top + 2, ICON_COLOR, false);
            }
        }
    }
}
