// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

/** Render-only glyphs from the bundled Tabler subset; not used as narration or tooltip text. */
public final class TablerGlyph {
    private static final FontDescription FONT = new FontDescription.Resource(
            Identifier.fromNamespaceAndPath("cozyui_modern", "tabler_icons"));
    static final TablerGlyph HAND_STOP = new TablerGlyph("\uec2e");
    public static final TablerGlyph CHECK = new TablerGlyph("\uea5e");
    public static final TablerGlyph X = new TablerGlyph("\ueb55");
    public static final TablerGlyph QUESTION_MARK = new TablerGlyph("\uec9d");
    static final TablerGlyph HAMMER = new TablerGlyph("\uef91");
    static final TablerGlyph PLUS = new TablerGlyph("\ueb0b");
    static final TablerGlyph ARROW_RIGHT = new TablerGlyph("\uea1f");
    static final TablerGlyph ARROW_DOWN = new TablerGlyph("\uea16");
    static final TablerGlyph PYRAMID = new TablerGlyph("\ueec5");
    static final TablerGlyph FLAME = new TablerGlyph("\uec2c");
    static final TablerGlyph BOOK = new TablerGlyph("\uea39");

    private final Component text;

    private TablerGlyph(String character) {
        text = Component.literal(character).withStyle(style -> style.withFont(FONT));
    }

    public void draw(GuiGraphicsExtractor graphics, float x, float y, float scale, int tint, boolean shadow) {
        // Modern UI ignores TTF provider sizing. Size the glyph with the GUI pose.
        var pose = graphics.pose();
        pose.pushMatrix().translate(x, y).scale(scale, scale);
        graphics.text(Minecraft.getInstance().font, text, 0, 0, tint, shadow);
        pose.popMatrix();
    }
}
