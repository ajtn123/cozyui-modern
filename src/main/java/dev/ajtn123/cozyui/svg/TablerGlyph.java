// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

/** Render-only glyphs from the bundled Tabler subset; not used as narration or tooltip text. */
public final class TablerGlyph {
    /** Nominal longest visible side in GUI units, excluding the text shadow. */
    public enum Size {
        BADGE(4), MINI(6), COMPACT(8), STANDARD(10), LARGE(12), PROGRESS(16), DISPLAY(24);

        private final int units;

        Size(int units) {
            this.units = units;
        }
    }

    private static final FontDescription FONT = new FontDescription.Resource(
            Identifier.fromNamespaceAndPath("cozyui_modern", "tabler_icons"));
    private static final float FONT_UNIT = 8f / 1000;
    private static final float BASELINE = 7;

    // Ink width and vertical bounds in the pinned Tabler TTF's font units (all have zero left bearing).
    static final TablerGlyph HAND_STOP = new TablerGlyph("\uec2e", 773, -60, 861);
    public static final TablerGlyph CHECK = new TablerGlyph("\uea5e", 710, 150, 650);
    public static final TablerGlyph X = new TablerGlyph("\ueb55", 588, 106, 693);
    public static final TablerGlyph QUESTION_MARK = new TablerGlyph("\uec9d", 421, 63, 733);
    static final TablerGlyph HAMMER = new TablerGlyph("\uef91", 824, -21, 805);
    static final TablerGlyph PLUS = new TablerGlyph("\ueb0b", 664, 68, 733);
    public static final TablerGlyph ARROW_RIGHT = new TablerGlyph("\uea1f", 667, 107, 692);
    public static final TablerGlyph MINUS = new TablerGlyph("\ueaf2", 664, 358, 442);
    public static final TablerGlyph INFO_CIRCLE = new TablerGlyph("\ueac5", 842, -16, 827);
    static final TablerGlyph ARROW_DOWN = new TablerGlyph("\uea16", 586, 65, 738);
    static final TablerGlyph PYRAMID = new TablerGlyph("\ueec5", 890, -64, 861);
    static final TablerGlyph FLAME = new TablerGlyph("\uec2c", 670, -21, 858);
    public static final TablerGlyph TRASH_X = new TablerGlyph("\uef88", 756, -17, 817);

    static final TablerGlyph BOOK = new TablerGlyph("\uea39", 927, 0, 746);
    static final TablerGlyph TREE = new TablerGlyph("\uef01", 812, -21, 822);
    static final TablerGlyph EXCLAMATION_MARK = new TablerGlyph("\uefb4", 555, 0, 733);
    static final TablerGlyph BAN = new TablerGlyph("\uea2e", 941, -16, 829);
    static final TablerGlyph USER = new TablerGlyph("\ueb4d", 802, -21, 825);
    static final TablerGlyph USERS = new TablerGlyph("\uebf2", 927, -21, 825);
    static final TablerGlyph CROWN = new TablerGlyph("\ued12", 927, 0, 693);
    static final TablerGlyph SEARCH = new TablerGlyph("\ueb1c", 834, -17, 816);
    static final TablerGlyph BOX = new TablerGlyph("\uea45", 750, -17, 817);
    public static final TablerGlyph CHEVRON_LEFT = new TablerGlyph("\uea60", 333, 108, 692);
    public static final TablerGlyph CHEVRON_RIGHT = new TablerGlyph("\uea61", 333, 109, 692);

    static final TablerGlyph ALERT_TRIANGLE = new TablerGlyph("\uea06", 916, 26, 830);
    static final TablerGlyph MESSAGE_CIRCLE = new TablerGlyph("\ueaed", 835, 25, 775);
    static final TablerGlyph MESSAGE_CIRCLE_OFF = new TablerGlyph("\ued40", 835, -17, 817);

    static final TablerGlyph NUMBER_1 = new TablerGlyph("\uedf1", 293, 25, 775);
    static final TablerGlyph NUMBER_2 = new TablerGlyph("\uedf2", 416, 25, 775);
    static final TablerGlyph NUMBER_3 = new TablerGlyph("\uedf3", 416, 24, 775);
    static final TablerGlyph PICK = new TablerGlyph("\ufafc", 927, -18, 817);
    static final TablerGlyph HAMMER_OFF = new TablerGlyph("\uf13c", 931, -19, 821);
    static final TablerGlyph HAND_CLICK = new TablerGlyph("\uef4f", 885, -59, 863);
    static final TablerGlyph ARROW_UP_TO_ARC = new TablerGlyph("\ufd8d", 930, -21, 825);
    static final TablerGlyph ARROW_DOWN_TO_ARC = new TablerGlyph("\ufd87", 928, -19, 821);
    static final TablerGlyph CHEVRON_UP = new TablerGlyph("\uea62", 805, 0, 568);
    static final TablerGlyph CHEVRON_DOWN = new TablerGlyph("\uea5f", 804, 0, 569);
    static final TablerGlyph LOCK_OPEN = new TablerGlyph("\ueae1", 844, -17, 865);
    static final TablerGlyph ARROW_BACK_UP = new TablerGlyph("\ueb77", 893, 0, 695);
    static final TablerGlyph ARROW_FORWARD_UP = new TablerGlyph("\ueb78", 845, 0, 693);
    static final TablerGlyph LOCK = new TablerGlyph("\ueae2", 668, -16, 817);

    static final TablerGlyph ALERT_CIRCLE = new TablerGlyph("\uea05", 927, -16, 827);
    static final TablerGlyph EXTERNAL_LINK = new TablerGlyph("\uea99", 884, 0, 776);
    static final TablerGlyph MAIL = new TablerGlyph("\ueae5", 926, 0, 734);
    static final TablerGlyph MUSIC = new TablerGlyph("\ueafc", 844, 0, 775);
    static final TablerGlyph NEWS = new TablerGlyph("\ueafd", 885, 0, 776);
    static final TablerGlyph WORLD = new TablerGlyph("\ueb54", 934, -19, 819);
    static final TablerGlyph LANGUAGE = new TablerGlyph("\uebbe", 885, 0, 821);
    static final TablerGlyph TV = new TablerGlyph("\uf1d3", 927, 0, 820);
    static final TablerGlyph SKULL = new TablerGlyph("\uf292", 889, 0, 783);
    static final TablerGlyph MAIL_DOWN = new TablerGlyph("\uf93d", 968, -60, 733);

    private final Component text;
    private final float inkCenterX;
    private final float inkCenterY;
    private final float longestSide;

    private TablerGlyph(String character, int inkWidth, int yMin, int yMax) {
        text = Component.literal(character).withStyle(style -> style.withFont(FONT));
        inkCenterX = inkWidth * FONT_UNIT / 2;
        inkCenterY = BASELINE - (yMin + yMax) * FONT_UNIT / 2;
        longestSide = Math.max(inkWidth, yMax - yMin) * FONT_UNIT;
    }

    public void drawCentered(GuiGraphicsExtractor graphics, float centerX, float centerY, Size size, int tint, boolean shadow) {
        if (tint >>> 24 == 0) return;
        // Scale the text uniformly by its ink bounds, not its advance or the ignored TTF provider size.
        float scale = size.units / longestSide;
        var pose = graphics.pose();
        pose.pushMatrix().translate(centerX - inkCenterX * scale, centerY - inkCenterY * scale).scale(scale, scale);
        try {
            graphics.text(Minecraft.getInstance().font, text, 0, 0, tint, shadow);
        } finally {
            pose.popMatrix();
        }
    }
}
