// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.HorseInventoryScreen;
import net.minecraft.client.gui.screens.inventory.NautilusInventoryScreen;
import net.minecraft.world.inventory.HorseInventoryMenu;
import net.minecraft.world.inventory.NautilusInventoryMenu;

public final class InventoryArt {
    private static final UiArt[] HORSE_STORAGE = {
            UiArt.HORSE_STORAGE_1, UiArt.HORSE_STORAGE_2, UiArt.HORSE_STORAGE_3, UiArt.HORSE_STORAGE_4, UiArt.HORSE_STORAGE_5,
    };
    private static final int EQUIPMENT_SLOTS = 2;
    private static final int PLAYER_SLOTS = 36;

    private InventoryArt() {}

    public static void drawSurvival(GuiGraphicsExtractor graphics, int x, int y) {
        if (UiArt.SURVIVAL_INVENTORY.draw(graphics, x, y)) CraftingArt.drawArrow(graphics, x + 143, y + 36, 0xfff3f5fa);
    }

    public static boolean supportsHorse(HorseInventoryScreen screen, int columns) {
        return screen.getImageWidth() == 176 && screen.getImageHeight() == 166 && columns >= 0 && columns <= HORSE_STORAGE.length
                && screen.getMenu().slots.size() == EQUIPMENT_SLOTS + columns * 3 + PLAYER_SLOTS;
    }

    public static boolean supportsHorse(HorseInventoryScreen screen) {
        return supportsHorse(screen, (screen.getMenu().slots.size() - PLAYER_SLOTS - EQUIPMENT_SLOTS) / 3);
    }

    public static void drawHorse(GuiGraphicsExtractor graphics, int x, int y, HorseInventoryMenu menu,
                                 int columns, boolean saddle, boolean armor) {
        ContainerArt.drawPlayerInventory(graphics, x, y, menu.getSlot(EQUIPMENT_SLOTS + columns * 3));
        UiArt.HORSE_PANEL.draw(graphics, x, y);
        if (columns > 0) HORSE_STORAGE[columns - 1].draw(graphics, x + 78, y + 16);
        drawMountEquipment(graphics, x, y, saddle, armor);
    }

    public static boolean supportsNautilus(NautilusInventoryScreen screen) {
        return screen.getImageWidth() == 176 && screen.getImageHeight() == 166
                && screen.getMenu().slots.size() == EQUIPMENT_SLOTS + PLAYER_SLOTS;
    }

    public static void drawNautilus(GuiGraphicsExtractor graphics, int x, int y, NautilusInventoryMenu menu,
                                    boolean saddle, boolean armor) {
        ContainerArt.drawPlayerInventory(graphics, x, y, menu.getSlot(EQUIPMENT_SLOTS));
        UiArt.NAUTILUS_PANEL.draw(graphics, x, y);
        drawMountEquipment(graphics, x, y, saddle, armor);
    }

    private static void drawMountEquipment(GuiGraphicsExtractor graphics, int x, int y, boolean saddle, boolean armor) {
        if (saddle && armor) UiArt.HORSE_EQUIPMENT_PAIR.draw(graphics, x + 6, y + 16);
        else if (saddle || armor) UiArt.HORSE_EQUIPMENT_SINGLE.draw(graphics, x + 6, y + (saddle ? 16 : 34));
    }
}
