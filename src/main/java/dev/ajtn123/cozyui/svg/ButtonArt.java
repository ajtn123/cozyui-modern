// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Fixed-size button faces with separate artwork centered above the bottom ledge. */
public record ButtonArt(UiArt normal, UiArt highlighted, UiArt icon, int ledge) {
    public static final ButtonArt ACCESSIBILITY = new ButtonArt(
            UiArt.ACCESSIBILITY_NORMAL, UiArt.ACCESSIBILITY_HIGHLIGHTED, UiArt.ACCESSIBILITY_ICON, 2);

    public boolean fits(int width, int height) {
        return width == normal.width() && height == normal.height();
    }

    public void draw(GuiGraphicsExtractor graphics, int x, int y, boolean focused, int tint) {
        (focused ? highlighted : normal).drawTinted(graphics, x, y, tint);
        int iconX = x + (normal.width() - icon.width()) / 2;
        int iconY = y + (normal.height() - ledge - icon.height()) / 2;
        icon.drawTinted(graphics, iconX, iconY, tint);
    }
}
