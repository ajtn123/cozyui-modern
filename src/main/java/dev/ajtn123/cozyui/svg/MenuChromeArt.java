// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;

/** Shared separator rules for scrolling lists, tab bars and screen footers. */
public final class MenuChromeArt {
    private MenuChromeArt() {}

    /** Returns true when the authored separator, possibly clipped to a tab gap, owns the draw. */
    public static boolean drawSeparator(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, float u, float v,
                                        int width, int height, int textureWidth, int textureHeight) {
        if (height != 2 || u != 0 || v != 0 || textureWidth != 32 || textureHeight != 2) return false;
        boolean header = texture.equals(Screen.HEADER_SEPARATOR) || texture.equals(Screen.INWORLD_HEADER_SEPARATOR);
        boolean footer = texture.equals(Screen.FOOTER_SEPARATOR) || texture.equals(Screen.INWORLD_FOOTER_SEPARATOR);
        if (!header && !footer) return false;
        int visibleWidth = Math.min(width, graphics.guiWidth() - x);
        if (visibleWidth <= 0) return true;
        if (Minecraft.getInstance().level != null) {
            // Do not draw a stray dash in a space too small for both insets and a two-unit pill.
            if (visibleWidth >= 14) InsetPanelArt.INWORLD_LIST_SEPARATOR.draw(graphics, x, y, visibleWidth, height);
        } else if (header) {
            InsetPanelArt.LIST_SEPARATOR_SOLID.draw(graphics, x, y, visibleWidth, 1);
        } else {
            InsetPanelArt.LIST_SEPARATOR_SOFT.draw(graphics, x, y + 1, visibleWidth, 1);
        }
        return true;
    }
}
