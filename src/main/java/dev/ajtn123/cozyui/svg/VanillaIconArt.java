// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import static dev.ajtn123.cozyui.svg.TablerGlyph.Size.*;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

/** Shared whole-sprite icons. Buttons and their state remain owned by Minecraft. */
public final class VanillaIconArt {
    private record Face(TablerGlyph glyph, TablerGlyph.Size size, int width, int height, int color) {
        Face(TablerGlyph glyph, TablerGlyph.Size size, int extent, int color) {
            this(glyph, size, extent, extent, color);
        }

        void draw(GuiGraphicsExtractor graphics, int x, int y, int tint) {
            glyph.drawCentered(graphics, x + width / 2f, y + height / 2f, size, ARGB.multiply(color, tint), true);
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

    private static final Face ACCEPT = new Face(TablerGlyph.CHECK, LARGE, 18, 0xff8de2a8);
    private static final Face ACCEPT_FOCUS = new Face(TablerGlyph.CHECK, LARGE, 18, 0xffcefce0);
    private static final Face REJECT = new Face(TablerGlyph.X, LARGE, 18, 0xffff8275);
    private static final Face REJECT_FOCUS = new Face(TablerGlyph.X, LARGE, 18, 0xffffc8bf);
    private static final Face MEMBER = new Face(TablerGlyph.CROWN, MINI, 8, 7, 0xffbbb6c3);
    private static final Face OPERATOR = new Face(TablerGlyph.CROWN, MINI, 8, 7, 0xffffca78);
    private static final Face REMOVE_PLAYER = new Face(TablerGlyph.X, MINI, 8, 7, 0xffff8275);

    private static final Face SPECTATOR_CLOSE = new Face(TablerGlyph.BAN, LARGE, 16, 0xfff3f3fa);
    private static final Face SPECTATOR_PREVIOUS = new Face(TablerGlyph.CHEVRON_LEFT, STANDARD, 16, 0xfff3f3fa);
    private static final Face SPECTATOR_NEXT = new Face(TablerGlyph.CHEVRON_RIGHT, STANDARD, 16, 0xfff3f3fa);
    private static final Face SPECTATOR_PLAYER = new Face(TablerGlyph.USER, LARGE, 16, 0xffbfe5ff);
    private static final Face SPECTATOR_TEAM = new Face(TablerGlyph.USERS, LARGE, 16, 0xffddd1ff);

    private VanillaIconArt() {}

    public static boolean drawNotification(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft") || !UiArt.REALMS_NOTIFICATION_DOT.matchesSize(width, height)) return false;
        return switch (sprite.getPath()) {
            case "notification/1", "notification/2", "notification/3", "notification/4", "notification/5", "notification/more" -> {
                UiArt.REALMS_NOTIFICATION_DOT.draw(graphics, x, y);
                yield true;
            }
            default -> false;
        };
    }

    public static boolean draw(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height, int tint) {
        if (!sprite.getNamespace().equals("minecraft")) return false;
        if (tint >>> 24 == 0) return false;
        String path = sprite.getPath();
        if (path.equals("popup/background") && width >= 12 && height >= 12) {
            InsetPanelArt.POPUP_BACKGROUND.drawTinted(graphics, x, y, width, height, tint);
            return true;
        }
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
        if (path.startsWith("realm_status/")) {
            UiArt status = switch (path) {
                case "realm_status/closed" -> UiArt.REALMS_STATUS_CLOSED;
                case "realm_status/expired" -> UiArt.REALMS_STATUS_EXPIRED;
                case "realm_status/expires_soon" -> UiArt.REALMS_STATUS_EXPIRES_SOON;
                case "realm_status/open" -> UiArt.REALMS_STATUS_OPEN;
                default -> null;
            };
            if (status == null || !status.matchesSize(width, height)) return false;
            status.drawTinted(graphics, x, y, tint);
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
            case "pending_invite/accept" -> ACCEPT;
            case "pending_invite/accept_highlighted" -> ACCEPT_FOCUS;
            case "pending_invite/reject" -> REJECT;
            case "pending_invite/reject_highlighted" -> REJECT_FOCUS;
            case "player_list/make_operator" -> MEMBER;
            case "player_list/remove_operator" -> OPERATOR;
            case "player_list/remove_player" -> REMOVE_PLAYER;
            case "spectator/close" -> SPECTATOR_CLOSE;
            case "spectator/scroll_left" -> SPECTATOR_PREVIOUS;
            case "spectator/scroll_right" -> SPECTATOR_NEXT;
            case "spectator/teleport_to_player" -> SPECTATOR_PLAYER;
            case "spectator/teleport_to_team" -> SPECTATOR_TEAM;
            default -> null;
        };
        if (icon == null || width != icon.width || height != icon.height) return false;
        icon.draw(graphics, x, y, tint);
        return true;
    }
}
