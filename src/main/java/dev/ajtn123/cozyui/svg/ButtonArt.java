// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

/** Fixed-size SVG faces with a font glyph centered above the bottom ledge. */
public record ButtonArt(UiArt normal, UiArt highlighted, Component icon, int ledge) {
    private static final FontDescription ICON_FONT = new FontDescription.Resource(
            Identifier.fromNamespaceAndPath("cozyui_modern", "tabler_buttons"));
    private static final int ICON_SIZE = 12;
    private static final float ICON_SCALE = 1.5f;
    public static final ButtonArt ACCESSIBILITY = new ButtonArt(
            UiArt.ACCESSIBILITY_NORMAL, UiArt.ACCESSIBILITY_HIGHLIGHTED, glyph("\uec2e"), 2);

    private static Component glyph(String character) {
        // Render-only component: the button's real label still supplies narration.
        return Component.literal(character).withStyle(style -> style.withFont(ICON_FONT));
    }

    public boolean fits(int width, int height) {
        return width == normal.width() && height == normal.height();
    }

    public void draw(GuiGraphicsExtractor graphics, int x, int y, boolean focused, int tint) {
        (focused ? highlighted : normal).drawTinted(graphics, x, y, tint);
        // Nudge the hand right and down to optically center it above the ledge.
        float iconX = x + (normal.width() - ICON_SIZE) / 2f + 1f;
        float iconY = y + (normal.height() - ledge - ICON_SIZE) / 2f + 0.25f;
        // Modern UI ignores TTF provider sizing. Use the GUI pose to size the icon.
        var pose = graphics.pose();
        pose.pushMatrix().translate(iconX, iconY).scale(ICON_SCALE, ICON_SCALE);
        graphics.text(Minecraft.getInstance().font, icon, 0, 0, tint, true);
        pose.popMatrix();
    }
}
