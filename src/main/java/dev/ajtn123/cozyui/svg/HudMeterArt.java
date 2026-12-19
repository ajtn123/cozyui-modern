// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

/** Visual meter states indexed by vanilla sprite ID; Minecraft owns the state of each pip. */
public final class HudMeterArt {
    private static final int EMPTY = 0xff565b65;
    private static final int EMPTY_BLINKING = 0xff9da4af;
    private static final int ARMOR = 0xffdce7f3;
    private static final Map<String, Pip> PIPS = buildPips();
    private static final Map<String, UiArt> PINGS = buildPings();

    private HudMeterArt() {}

    private record Pip(UiArt art, int color, int from, int to, boolean emptyArmorHalf) {}

    private static Map<String, Pip> buildPips() {
        var pips = new HashMap<String, Pip>();
        for (boolean hardcore : new boolean[] {false, true}) {
            var art = hardcore ? UiArt.PIP_HEART_HARDCORE : UiArt.PIP_HEART;
            var suffix = hardcore ? "_hardcore" : "";
            put(pips, "heart/container" + suffix, art, EMPTY);
            put(pips, "heart/container" + suffix + "_blinking", art, EMPTY_BLINKING);
            for (var entry : Map.of("", 0xfff66d75, "poisoned_", 0xff8dc967, "withered_", 0xff333038,
                                     "absorbing_", 0xffffcd5d, "frozen_", 0xff91d4ff).entrySet()) {
                String prefix = "heart/" + entry.getKey() + (hardcore ? "hardcore_" : "");
                int normal = entry.getValue(), blink = ARGB.srgbLerp(0.5f, normal, -1);
                put(pips, prefix + "full", art, normal);
                put(pips, prefix + "full_blinking", art, blink);
                pips.put("hud/" + prefix + "half", new Pip(art, normal, 0, 5, false));
                pips.put("hud/" + prefix + "half_blinking", new Pip(art, blink, 0, 5, false));
            }
        }
        put(pips, "heart/vehicle_container", UiArt.PIP_HEART, EMPTY);
        put(pips, "heart/vehicle_full", UiArt.PIP_HEART, 0xffd7866e);
        pips.put("hud/heart/vehicle_half", new Pip(UiArt.PIP_HEART, 0xffd7866e, 0, 5, false));
        put(pips, "armor_empty", UiArt.PIP_ARMOR, EMPTY);
        put(pips, "armor_full", UiArt.PIP_ARMOR, ARMOR);
        pips.put("hud/armor_half", new Pip(UiArt.PIP_ARMOR, ARMOR, 0, 5, true));
        for (boolean hungry : new boolean[] {false, true}) {
            String suffix = hungry ? "_hunger" : "";
            int color = hungry ? 0xff9ec854 : 0xfff5bc8a;
            put(pips, "food_empty" + suffix, UiArt.PIP_FOOD, hungry ? 0xff596344 : EMPTY);
            put(pips, "food_full" + suffix, UiArt.PIP_FOOD, color);
            pips.put("hud/food_half" + suffix, new Pip(UiArt.PIP_FOOD, color, 4, 9, false));
        }
        put(pips, "air", UiArt.PIP_AIR, -1);
        put(pips, "air_bursting", UiArt.PIP_AIR_BURST, -1);
        put(pips, "air_empty", UiArt.PIP_AIR_EMPTY, -1);
        return Map.copyOf(pips);
    }

    private static void put(Map<String, Pip> pips, String path, UiArt art, int color) {
        pips.put("hud/" + path, new Pip(art, color, 0, 9, false));
    }

    public static boolean pip(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        return pip(graphics, sprite, x, y, width, height, -1);
    }

    public static boolean pip(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height, int tint) {
        if (width != 9 || height != 9 || !sprite.getNamespace().equals("minecraft")) return false;
        Pip pip = PIPS.get(sprite.getPath());
        if (pip == null) return false;
        if (pip.art.drawTintedSlice(graphics, x, y, pip.from, pip.to, ARGB.multiply(pip.color, tint)) && pip.emptyArmorHalf) {
            pip.art.drawTintedSlice(graphics, x, y, pip.to, 9, ARGB.multiply(EMPTY, tint));
        }
        return true;
    }

    private static Map<String, UiArt> buildPings() {
        UiArt[] levels = {UiArt.PING_LEVEL_1, UiArt.PING_LEVEL_2, UiArt.PING_LEVEL_3, UiArt.PING_LEVEL_4, UiArt.PING_LEVEL_5};
        UiArt[] pending = {UiArt.PING_PENDING_1, UiArt.PING_PENDING_2, UiArt.PING_PENDING_3, UiArt.PING_PENDING_4, UiArt.PING_PENDING_5};
        var pings = new HashMap<String, UiArt>();
        for (int i = 0; i < levels.length; i++) {
            pings.put("icon/ping_" + (i + 1), levels[i]);
            pings.put("server_list/ping_" + (i + 1), levels[i]);
            pings.put("server_list/pinging_" + (i + 1), pending[i]);
        }
        return Map.copyOf(pings);
    }

    public static boolean ping(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        return ping(graphics, sprite, x, y, width, height, -1);
    }

    static boolean ping(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height, int tint) {
        if (width != 10 || height != 8 || !sprite.getNamespace().equals("minecraft")) return false;
        String path = sprite.getPath();
        switch (path) {
            case "icon/ping_unknown", "server_list/unreachable", "server_list/incompatible" -> {
                TablerGlyph.X.drawCentered(graphics, x + 5, y + 4, TablerGlyph.Size.COMPACT, ARGB.multiply(0xffff8275, tint), false);
                return true;
            }
        }
        UiArt art = PINGS.get(path);
        if (art == null) return false;
        art.drawTinted(graphics, x, y, tint);
        return true;
    }
}
