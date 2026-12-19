// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import static dev.ajtn123.cozyui.svg.TablerGlyph.Size.*;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

/** Shared whole-sprite icons. Buttons and their state remain owned by Minecraft. */
public final class VanillaIconArt {
    private record Face(TablerGlyph glyph, TablerGlyph.Size size, int extent, int color) {
        void draw(GuiGraphicsExtractor graphics, int x, int y, int tint) {
            glyph.drawCentered(graphics, x + extent / 2f, y + extent / 2f, size, ARGB.multiply(color, tint), true);
        }
    }

    private static final Face HAND = new Face(TablerGlyph.HAND_STOP, LARGE, 15, 0xffeef2fa);
    private static final Face LANGUAGE = new Face(TablerGlyph.LANGUAGE, LARGE, 15, 0xffeef2fa);
    private static final Face INVITE = new Face(TablerGlyph.MAIL, LARGE, 14, 0xffbfe5ff);
    private static final Face DRAFT = new Face(TablerGlyph.MAIL_DOWN, LARGE, 15, 0xffffb7a2);
    private static final Face NEWS = new Face(TablerGlyph.NEWS, LARGE, 14, 0xfff2edf8);
    private static final Face MUSIC = new Face(TablerGlyph.MUSIC, LARGE, 16, -1);
    private static final Face UNSEEN = new Face(TablerGlyph.ALERT_CIRCLE, COMPACT, 10, 0xffff8e81);
    private static final Face LINK = new Face(TablerGlyph.EXTERNAL_LINK, LARGE, 15, 0xffa5d4ff);
    private static final Face LINK_FOCUS = new Face(TablerGlyph.EXTERNAL_LINK, LARGE, 15, 0xffe3d6ff);
    private static final Face VIDEO = new Face(TablerGlyph.TV, LARGE, 15, 0xffa5d4ff);
    private static final Face VIDEO_FOCUS = new Face(TablerGlyph.TV, LARGE, 15, 0xffe3d6ff);

    private VanillaIconArt() {}

    public static boolean draw(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height, int tint) {
        if (!sprite.getNamespace().equals("minecraft")) return false;
        if (tint >>> 24 == 0) return false;
        String path = sprite.getPath();
        if (path.startsWith("icon/ping_")) return HudMeterArt.ping(graphics, sprite, x, y, width, height, tint);
        if (path.equals("icon/new_realm") && UiArt.REALMS_NEW_ACCENTS.matchesSize(width, height)) {
            if (UiArt.REALMS_NEW_ACCENTS.drawTinted(graphics, x, y, tint)) {
                TablerGlyph.WORLD.drawCentered(graphics, x + width / 2f, y + height / 2f, PROGRESS, ARGB.multiply(0xffb7e7ff, tint), true);
            }
            return true;
        }
        if (path.equals("icon/trial_available") && UiArt.REALMS_TRIAL.matchesSize(width, height)) {
            UiArt.REALMS_TRIAL.drawTinted(graphics, x, y, tint);
            return true;
        }
        Face icon = switch (path) {
            case "icon/accessibility" -> HAND; // Fallback for the labeled button; the title button has its own art.
            case "icon/language" -> LANGUAGE;
            case "icon/invite" -> INVITE;
            case "icon/draft_report" -> DRAFT;
            case "icon/news" -> NEWS;
            case "icon/music_notes" -> MUSIC;
            case "icon/unseen_notification" -> UNSEEN;
            case "icon/link" -> LINK;
            case "icon/link_highlighted" -> LINK_FOCUS;
            case "icon/video_link" -> VIDEO;
            case "icon/video_link_highlighted" -> VIDEO_FOCUS;
            default -> null;
        };
        if (icon == null || width != icon.extent || height != icon.extent) return false;
        icon.draw(graphics, x, y, tint);
        return true;
    }
}
