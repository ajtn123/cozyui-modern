// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.inventory.Slot;

/** Shared art for the manual and redstone-powered 3×3 crafting screens. */
public final class CraftingArt {
    private CraftingArt() {}

    public static void drawPanel(GuiGraphicsExtractor graphics, int x, int y, Slot firstStorage, boolean crafter) {
        var panel = crafter ? UiArt.CRAFTER_WORKSTATION : UiArt.CRAFTING_TABLE_WORKSTATION;
        if (panel.draw(graphics, x, y) && !crafter) drawArrow(graphics, x + 101, y + 43, 0xfff3f5fa);
        ContainerArt.drawPlayerInventory(graphics, x, y, firstStorage);
    }

    public static void drawArrow(GuiGraphicsExtractor graphics, int centerX, int centerY, int color) {
        TablerGlyph.ARROW_RIGHT.draw(graphics, centerX - 5.75f, centerY - 8.5f, 2.2f, color, true);
    }
}
