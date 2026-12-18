// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui;

import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;

public final class ChestPanel {
    public static UiArt art(Object screen) {
        // Modded subclasses may have their own slot geometry.
        if (screen.getClass() != ContainerScreen.class) return null;
        return switch (((ContainerScreen) screen).getMenu().getRowCount()) {
            case 3 -> UiArt.CHEST_3;
            case 6 -> UiArt.CHEST_6;
            default -> null;
        };
    }

    private ChestPanel() {}
}
