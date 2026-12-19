// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Fixed-layout slots with an active draw hook. Reserved paths do not belong here until wired. */
public enum UiArt {
    JEI_TAB_SELECTED("compat/jei/tab_selected", 24, 24),
    JEI_TAB_UNSELECTED("compat/jei/tab_unselected", 24, 24),
    APPLESKIN_TOOLTIP_HUNGER("compat/appleskin/tooltip_hunger", 9, 9),
    APPLESKIN_SATURATION("compat/appleskin/saturation", 9, 9),
    APPLESKIN_EXHAUSTION("compat/appleskin/exhaustion", 81, 9),
    PLAYER_INVENTORY("gui/container/shared/player_inventory", 176, 91),
    SURVIVAL_INVENTORY("gui/container/inventory/panel", 176, 166),
    NAUTILUS_PANEL("gui/container/nautilus/panel", 176, 78),
    BOOK_PAGE("gui/screen/book/page", 192, 192),
    HANGING_SIGN_OAK("gui/screen/hanging_sign/oak", 72, 72),
    HANGING_SIGN_SPRUCE("gui/screen/hanging_sign/spruce", 72, 72),
    HANGING_SIGN_BIRCH("gui/screen/hanging_sign/birch", 72, 72),
    HANGING_SIGN_JUNGLE("gui/screen/hanging_sign/jungle", 72, 72),
    HANGING_SIGN_ACACIA("gui/screen/hanging_sign/acacia", 72, 72),
    HANGING_SIGN_DARK_OAK("gui/screen/hanging_sign/dark_oak", 72, 72),
    HANGING_SIGN_MANGROVE("gui/screen/hanging_sign/mangrove", 72, 72),
    HANGING_SIGN_CHERRY("gui/screen/hanging_sign/cherry", 72, 72),
    HANGING_SIGN_BAMBOO("gui/screen/hanging_sign/bamboo", 72, 72),
    HANGING_SIGN_CRIMSON("gui/screen/hanging_sign/crimson", 72, 72),
    HANGING_SIGN_WARPED("gui/screen/hanging_sign/warped", 72, 72),
    HANGING_SIGN_PALE_OAK("gui/screen/hanging_sign/pale_oak", 72, 72),
    HORSE_PANEL("gui/container/horse/panel", 176, 78),
    HORSE_EQUIPMENT_SINGLE("gui/container/horse/equipment_single", 20, 20),
    HORSE_EQUIPMENT_PAIR("gui/container/horse/equipment_pair", 20, 38),
    HORSE_STORAGE_1("gui/container/horse/storage_1", 20, 56),
    HORSE_STORAGE_2("gui/container/horse/storage_2", 38, 56),
    HORSE_STORAGE_3("gui/container/horse/storage_3", 56, 56),
    HORSE_STORAGE_4("gui/container/horse/storage_4", 74, 56),
    HORSE_STORAGE_5("gui/container/horse/storage_5", 92, 56),
    CREATIVE_INVENTORY("gui/container/creative_inventory/tab_inventory", 195, 136),
    CREATIVE_ITEMS("gui/container/creative_inventory/tab_items", 195, 136),
    CREATIVE_SEARCH("gui/container/creative_inventory/tab_item_search", 195, 136),
    CREATIVE_TAB_TOP("gui/container/creative_inventory/tab_top_unselected", 26, 32),
    CREATIVE_TAB_TOP_SELECTED("gui/container/creative_inventory/tab_top_selected", 26, 32),
    CREATIVE_TAB_BOTTOM("gui/container/creative_inventory/tab_bottom_unselected", 26, 32),
    CREATIVE_TAB_BOTTOM_SELECTED("gui/container/creative_inventory/tab_bottom_selected", 26, 32),
    CREATIVE_SCROLLER("gui/container/creative_inventory/scroller", 12, 15),
    CREATIVE_SCROLLER_DISABLED("gui/container/creative_inventory/scroller_disabled", 12, 15),
    DISPENSER_WORKSTATION("gui/container/dispenser/workstation", 176, 78),
    GRINDSTONE_WORKSTATION("gui/container/grindstone/workstation", 176, 76),
    HOPPER_WORKSTATION("gui/container/hopper/workstation", 176, 45),
    SHULKER_WORKSTATION("gui/container/shulker_box/workstation", 176, 79),
    MERCHANT_WORKSTATION("gui/container/merchant/workstation", 276, 166),
    MERCHANT_XP_TRACK("gui/container/merchant/experience/track", 102, 5),
    MERCHANT_XP_FILL("gui/container/merchant/experience/fill", 102, 5, 1),
    MERCHANT_XP_PREVIEW("gui/container/merchant/experience/preview", 102, 5, 2),
    MERCHANT_OFFER("gui/container/merchant/offer", 88, 20),
    MERCHANT_OFFER_HIGHLIGHTED("gui/container/merchant/offer_highlighted", 88, 20),
    MERCHANT_SCROLLER("gui/container/merchant/scroller", 6, 27),
    MERCHANT_SCROLLER_DISABLED("gui/container/merchant/scroller_disabled", 6, 27),
    SMITHING_WORKSTATION("gui/container/smithing/workstation", 176, 82),
    STONECUTTER_WORKSTATION("gui/container/stonecutter/workstation", 176, 80),
    STONECUTTER_SCROLLER("gui/container/stonecutter/scroller", 12, 15),
    STONECUTTER_SCROLLER_DISABLED("gui/container/stonecutter/scroller_disabled", 12, 15),
    STONECUTTER_RECIPE("gui/container/stonecutter/recipe", 16, 18),
    STONECUTTER_RECIPE_HIGHLIGHTED("gui/container/stonecutter/recipe_highlighted", 16, 18),
    STONECUTTER_RECIPE_SELECTED("gui/container/stonecutter/recipe_selected", 16, 18),
    LOOM_WORKSTATION("gui/container/loom/workstation", 176, 81),
    LOOM_SCROLLER("gui/container/loom/scroller", 12, 15),
    LOOM_SCROLLER_DISABLED("gui/container/loom/scroller_disabled", 12, 15),
    LOOM_PATTERN("gui/container/loom/pattern", 14, 14),
    LOOM_PATTERN_HIGHLIGHTED("gui/container/loom/pattern_highlighted", 14, 14),
    LOOM_PATTERN_SELECTED("gui/container/loom/pattern_selected", 14, 14),
    GAMEMODE_SWITCHER_PANEL("gui/container/gamemode_switcher/panel", 125, 75),
    GAMEMODE_SWITCHER_SLOT("gui/container/gamemode_switcher/slot", 26, 26),
    GAMEMODE_SWITCHER_SELECTION("gui/container/gamemode_switcher/selection", 26, 26),
    ENCHANTING_WORKSTATION("gui/container/enchanting_table/workstation", 176, 78),
    ENCHANTING_CHOICE("gui/container/enchanting_table/choice_normal", 108, 19),
    ENCHANTING_CHOICE_DISABLED("gui/container/enchanting_table/choice_disabled", 108, 19),
    ENCHANTING_CHOICE_HIGHLIGHTED("gui/container/enchanting_table/choice_highlighted", 108, 19),
    BUNDLE_SLOT("gui/container/bundle/slot", 26, 26),
    BUNDLE_SLOT_SELECTED("gui/container/bundle/slot_selected", 26, 26),
    BUNDLE_TRACK("gui/container/bundle/track", 98, 15),
    CARTOGRAPHY_PREVIEW_MAP("gui/container/cartography_table/preview_map", 66, 66),
    CARTOGRAPHY_PREVIEW_COPY("gui/container/cartography_table/preview_copy", 50, 66),
    CARTOGRAPHY_PREVIEW_SCALE("gui/container/cartography_table/preview_scale", 66, 66),
    CARTOGRAPHY_WORKSTATION("gui/container/cartography_table/workstation", 176, 76),
    CRAFTING_TABLE_WORKSTATION("gui/container/crafting_table/workstation", 176, 76),
    CRAFTER_WORKSTATION("gui/container/crafter/workstation", 176, 76),
    CRAFTER_DISABLED_SLOT("gui/container/crafter/disabled_slot", 18, 18),
    BREWING_WORKSTATION("gui/container/brewing_stand/workstation", 176, 81),
    BREWING_FUEL("gui/container/brewing_stand/fuel", 18, 4), BREWING_BUBBLES("gui/container/brewing_stand/bubbles", 12, 29),
    FURNACE_WORKSTATION("gui/container/furnace/workstation", 176, 76),
    BLAST_FURNACE_WORKSTATION("gui/container/blast_furnace/workstation", 176, 76),
    SMOKER_WORKSTATION("gui/container/smoker/workstation", 176, 76),
    ANVIL_WORKSTATION("gui/container/anvil/workstation", 176, 76),
    ANVIL_NAME("gui/container/anvil/name", 110, 16), ANVIL_NAME_DISABLED("gui/container/anvil/name_disabled", 110, 16),
    BEACON_WORKSTATION("gui/container/beacon/workstation", 230, 134),
    BEACON_BUTTON_NORMAL("gui/container/beacon/button_normal", 22, 22),
    BEACON_BUTTON_SELECTED("gui/container/beacon/button_selected", 22, 22),
    BEACON_BUTTON_DISABLED("gui/container/beacon/button_disabled", 22, 22),
    BEACON_BUTTON_HIGHLIGHTED("gui/container/beacon/button_highlighted", 22, 22),
    CHEST_3("gui/container/chest/three_rows", 176, 79), CHEST_6("gui/container/chest/six_rows", 176, 133),
    SHARED_SLOT("gui/container/shared/slot", 18, 18),
    SLOT_HOVER("gui/container/shared/slot_hover", 20, 20),
    HOTBAR("hud/hotbar/background", 182, 22),
    HOTBAR_SELECTION("hud/hotbar/selection", 24, 23),
    TOAST_MOVEMENT_KEYS("gui/overlay/toast/movement_keys", 20, 20),
    TOAST_MOUSE("gui/overlay/toast/mouse", 20, 20),
    TOAST_RIGHT_CLICK("gui/overlay/toast/right_click", 20, 20),
    TOAST_WOODEN_PLANKS("gui/overlay/toast/wooden_planks", 20, 20),
    REALMS_NEW_ACCENTS("gui/icon/new_realm_accents", 40, 20),
    REALMS_TRIAL("gui/icon/trial", 8, 8),
    REALMS_NOTIFICATION_DOT("gui/icon/notification_dot", 8, 8),
    REALMS_STATUS_CLOSED("gui/screen/realms/status/closed", 10, 28),
    REALMS_STATUS_EXPIRED("gui/screen/realms/status/expired", 10, 28),
    REALMS_STATUS_EXPIRES_SOON("gui/screen/realms/status/expires_soon", 10, 28),
    REALMS_STATUS_OPEN("gui/screen/realms/status/open", 10, 28),
    HOTBAR_OFFHAND_LEFT("hud/hotbar/offhand_left", 29, 24),
    HOTBAR_OFFHAND_RIGHT("hud/hotbar/offhand_right", 29, 24),
    LOCATOR_TRACK("hud/locator/track", 182, 5),
    LOCATOR_UP("hud/locator/arrow_up", 7, 5),
    LOCATOR_DOWN("hud/locator/arrow_down", 7, 5),
    LOCATOR_DOT_0("hud/locator/dot_0", 9, 9),
    LOCATOR_DOT_1("hud/locator/dot_1", 9, 9),
    LOCATOR_DOT_2("hud/locator/dot_2", 9, 9),
    LOCATOR_DOT_3("hud/locator/dot_3", 9, 9),
    LOCATOR_BOWTIE("hud/locator/bowtie", 9, 9),
    JUMP_TRACK("hud/jump/track", 182, 5),
    JUMP_CHARGE("hud/jump/charge", 182, 5),
    JUMP_COOLDOWN("hud/jump/cooldown", 182, 5),
    PIP_HEART("hud/vitals/heart", 9, 9),
    PIP_HEART_HARDCORE("hud/vitals/heart_hardcore", 9, 9),
    PIP_ARMOR("hud/vitals/armor", 9, 9),
    PIP_FOOD("hud/vitals/food", 9, 9),
    PIP_AIR("hud/vitals/air", 9, 9),
    PIP_AIR_EMPTY("hud/vitals/air_empty", 9, 9),
    PIP_AIR_BURST("hud/vitals/air_burst", 9, 9),
    PING_LEVEL_1("gui/widget/connection/level_1", 10, 8),
    PING_LEVEL_2("gui/widget/connection/level_2", 10, 8),
    PING_LEVEL_3("gui/widget/connection/level_3", 10, 8),
    PING_LEVEL_4("gui/widget/connection/level_4", 10, 8),
    PING_LEVEL_5("gui/widget/connection/level_5", 10, 8),
    PING_PENDING_1("gui/widget/connection/pending_1", 10, 8),
    PING_PENDING_2("gui/widget/connection/pending_2", 10, 8),
    PING_PENDING_3("gui/widget/connection/pending_3", 10, 8),
    PING_PENDING_4("gui/widget/connection/pending_4", 10, 8),
    PING_PENDING_5("gui/widget/connection/pending_5", 10, 8),
    CROSSHAIR("hud/crosshair/reticle", 15, 15),
    CROSSHAIR_ATTACK_TRACK("hud/crosshair/attack_track", 16, 4),
    CROSSHAIR_ATTACK_FILL("hud/crosshair/attack_fill", 16, 4),
    CROSSHAIR_ATTACK_READY("hud/crosshair/attack_ready", 16, 16),
    HOTBAR_ATTACK_TRACK("hud/attack_indicator/hotbar_track", 18, 18),
    HOTBAR_ATTACK_FILL("hud/attack_indicator/hotbar_fill", 18, 18),
    XP_TRACK("hud/experience/track", 182, 5), XP_FILL("hud/experience/fill", 182, 5, 1),
    BOSS_TRACK("hud/boss_bar/track", 182, 5),
    BOSS_PINK("hud/boss_bar/fill_pink", 182, 5), BOSS_BLUE("hud/boss_bar/fill_blue", 182, 5),
    BOSS_RED("hud/boss_bar/fill_red", 182, 5), BOSS_GREEN("hud/boss_bar/fill_green", 182, 5),
    BOSS_YELLOW("hud/boss_bar/fill_yellow", 182, 5), BOSS_PURPLE("hud/boss_bar/fill_purple", 182, 5),
    BOSS_WHITE("hud/boss_bar/fill_white", 182, 5),
    BOSS_NOTCHES_6("hud/boss_bar/notches_6", 182, 5), BOSS_NOTCHES_10("hud/boss_bar/notches_10", 182, 5),
    BOSS_NOTCHES_12("hud/boss_bar/notches_12", 182, 5), BOSS_NOTCHES_20("hud/boss_bar/notches_20", 182, 5),
    HUD_EFFECT("hud/effects/normal", 24, 24),
    HUD_EFFECT_AMBIENT("hud/effects/ambient", 24, 24),
    CHAT_MODIFIED("hud/chat/modified_tag", 9, 9),
    WORLD_LIST_JOIN("gui/screen/world_list/join", 32, 32),
    WORLD_LIST_JOIN_HIGHLIGHTED("gui/screen/world_list/join_highlighted", 32, 32),
    WORLD_LIST_MARKED_JOIN("gui/screen/world_list/marked_join", 32, 32),
    WORLD_LIST_MARKED_JOIN_HIGHLIGHTED("gui/screen/world_list/marked_join_highlighted", 32, 32),
    WORLD_LIST_NOTICE("gui/screen/world_list/notice", 32, 32),
    WORLD_LIST_ERROR_HIGHLIGHTED("gui/screen/world_list/error_highlighted", 32, 32),
    WORLD_LIST_WARNING_HIGHLIGHTED("gui/screen/world_list/warning_highlighted", 32, 32),
    STATISTICS_HEADER("gui/screen/statistics/header", 18, 18),
    WIDGET_CROSS("gui/widget/shared/cross", 14, 14),
    WIDGET_CROSS_HIGHLIGHTED("gui/widget/shared/cross_highlighted", 14, 14),
    WIDGET_LOCK("gui/widget/shared/lock", 20, 20),
    WIDGET_LOCK_HIGHLIGHTED("gui/widget/shared/lock_highlighted", 20, 20),
    WIDGET_LOCK_DISABLED("gui/widget/shared/lock_disabled", 20, 20),
    BUTTON_FOCUS_POINTER("gui/widget/button/focus_pointer", 26, 9),
    CHECKBOX_NORMAL("gui/widget/checkbox/normal", 17, 17),
    CHECKBOX_HIGHLIGHTED("gui/widget/checkbox/highlighted", 17, 17),
    CHECKBOX_SELECTED("gui/widget/checkbox/selected", 17, 17),
    LIST_ACTION_RIGHT("gui/widget/list_action/right", 16, 22),
    LIST_ACTION_RIGHT_HIGHLIGHTED("gui/widget/list_action/right_highlighted", 16, 22),
    LIST_ACTION_LEFT("gui/widget/list_action/left", 16, 22),
    LIST_ACTION_LEFT_HIGHLIGHTED("gui/widget/list_action/left_highlighted", 16, 22),
    LIST_ACTION_UP("gui/widget/list_action/up", 12, 13),
    LIST_ACTION_UP_HIGHLIGHTED("gui/widget/list_action/up_highlighted", 12, 13),
    LIST_ACTION_DOWN("gui/widget/list_action/down", 12, 13),
    LIST_ACTION_DOWN_HIGHLIGHTED("gui/widget/list_action/down_highlighted", 12, 13),
    SOCIAL_BUTTON("gui/screen/social/button", 20, 20),
    SOCIAL_BUTTON_HIGHLIGHTED("gui/screen/social/button_highlighted", 20, 20),
    SOCIAL_REPORT_DISABLED("gui/screen/social/report_disabled", 20, 20),
    DIALOG_WARNING("gui/screen/dialog/warning_button", 20, 20),
    DIALOG_WARNING_HIGHLIGHTED("gui/screen/dialog/warning_button_highlighted", 20, 20),
    DIALOG_WARNING_DISABLED("gui/screen/dialog/warning_button_disabled", 20, 20),
    RECIPE_SIDEBAR("gui/overlay/recipe_book/sidebar", 147, 166),
    RECIPE_SEARCH("gui/overlay/recipe_book/search", 98, 18),
    RECIPE_SEARCH_FOCUSED("gui/overlay/recipe_book/search_focused", 98, 18),
    RECIPE_FILTER_OFF("gui/overlay/recipe_book/filter_off", 26, 18),
    RECIPE_FILTER_OFF_FOCUS("gui/overlay/recipe_book/filter_off_focus", 26, 18),
    RECIPE_FILTER_ON("gui/overlay/recipe_book/filter_on", 26, 18),
    RECIPE_FILTER_ON_FOCUS("gui/overlay/recipe_book/filter_on_focus", 26, 18),
    RECIPE_PAGE("gui/overlay/recipe_book/page", 12, 17),
    RECIPE_PAGE_FOCUS("gui/overlay/recipe_book/page_focus", 12, 17),
    RECIPE_TAB("gui/overlay/recipe_book/tab", 35, 27),
    RECIPE_TAB_SELECTED("gui/overlay/recipe_book/tab_selected", 35, 27),
    RECIPE_SLOT_READY("gui/overlay/recipe_book/slot_ready", 25, 25),
    RECIPE_SLOT_READY_GROUP("gui/overlay/recipe_book/slot_ready_group", 25, 25),
    RECIPE_SLOT_MISSING("gui/overlay/recipe_book/slot_missing", 25, 25),
    RECIPE_SLOT_MISSING_GROUP("gui/overlay/recipe_book/slot_missing_group", 25, 25),
    RECIPE_CHOICE_READY("gui/overlay/recipe_book/choice_ready", 24, 24),
    RECIPE_CHOICE_READY_FOCUS("gui/overlay/recipe_book/choice_ready_focus", 24, 24),
    RECIPE_CHOICE_MISSING("gui/overlay/recipe_book/choice_missing", 24, 24),
    RECIPE_CHOICE_MISSING_FOCUS("gui/overlay/recipe_book/choice_missing_focus", 24, 24),
    RECIPE_BOOK_BUTTON("gui/widget/recipe_book/normal", 20, 19),
    RECIPE_BOOK_BUTTON_HIGHLIGHTED("gui/widget/recipe_book/highlighted", 20, 19),
    ACCESSIBILITY_NORMAL("gui/widget/accessibility/normal", 20, 20),
    ACCESSIBILITY_HIGHLIGHTED("gui/widget/accessibility/highlighted", 20, 20),
    ADVANCEMENTS_FRAME("gui/screen/advancements/frame", 252, 140),
    ADVANCEMENT_STONE("gui/screen/advancements/map/stone", 48, 48),
    ADVANCEMENT_NETHER("gui/screen/advancements/map/nether", 48, 48),
    ADVANCEMENT_END("gui/screen/advancements/map/end", 48, 48),
    ADVANCEMENT_ADVENTURE("gui/screen/advancements/map/adventure", 48, 48),
    ADVANCEMENT_HUSBANDRY("gui/screen/advancements/map/husbandry", 48, 48),
    TAB_ABOVE("gui/screen/advancements/tab_above", 28, 32),
    TAB_ABOVE_SELECTED("gui/screen/advancements/tab_above_selected", 28, 32),
    TAB_BELOW("gui/screen/advancements/tab_below", 28, 32),
    TAB_BELOW_SELECTED("gui/screen/advancements/tab_below_selected", 28, 32),
    TAB_LEFT("gui/screen/advancements/tab_left", 32, 28),
    TAB_LEFT_SELECTED("gui/screen/advancements/tab_left_selected", 32, 28),
    TAB_RIGHT("gui/screen/advancements/tab_right", 32, 28),
    TAB_RIGHT_SELECTED("gui/screen/advancements/tab_right_selected", 32, 28),
    TASK_OBTAINED("gui/screen/advancements/widget/task_obtained", 26, 26),
    TASK_UNOBTAINED("gui/screen/advancements/widget/task_unobtained", 26, 26),
    GOAL_OBTAINED("gui/screen/advancements/widget/goal_obtained", 26, 26),
    GOAL_UNOBTAINED("gui/screen/advancements/widget/goal_unobtained", 26, 26),
    CHALLENGE_OBTAINED("gui/screen/advancements/widget/challenge_obtained", 26, 26),
    CHALLENGE_UNOBTAINED("gui/screen/advancements/widget/challenge_unobtained", 26, 26);

    private static final UiArt[] ALL = values();
    private static final Map<Identifier, UiArt> ADVANCEMENT_TABS = indexAdvancementTabs();
    private final Identifier id;
    private final int width, height, errorRow;
    private SvgResources.Entry lastEntry;
    private int lastScale;
    private SvgPicture.Prepared prepared;
    private Component error;

    UiArt(String name, int width, int height) { this(name, width, height, 0); }

    UiArt(String name, int width, int height, int errorRow) {
        id = SvgResources.id(name);
        this.width = width;
        this.height = height;
        this.errorRow = errorRow;
    }

    private static Map<Identifier, UiArt> indexAdvancementTabs() {
        var tabs = new HashMap<Identifier, UiArt>();
        registerTabs(tabs, "above", TAB_ABOVE, TAB_ABOVE_SELECTED, "left", "middle", "right");
        registerTabs(tabs, "below", TAB_BELOW, TAB_BELOW_SELECTED, "left", "middle", "right");
        registerTabs(tabs, "left", TAB_LEFT, TAB_LEFT_SELECTED, "top", "middle", "bottom");
        registerTabs(tabs, "right", TAB_RIGHT, TAB_RIGHT_SELECTED, "top", "middle", "bottom");
        return Map.copyOf(tabs);
    }

    private static void registerTabs(Map<Identifier, UiArt> tabs, String side, UiArt normal, UiArt selected, String... positions) {
        for (String position : positions) {
            String sprite = "advancements/tab_" + side + "_" + position;
            tabs.put(Identifier.withDefaultNamespace(sprite), normal);
            tabs.put(Identifier.withDefaultNamespace(sprite + "_selected"), selected);
        }
    }

    /** Returns true when the slot (including any SVG diagnostic) replaces the vanilla sprite. */
    public static boolean drawAdvancementTab(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        var art = ADVANCEMENT_TABS.get(sprite);
        if (art == null || width != art.width || height != art.height) return false;
        art.draw(graphics, x, y);
        return true;
    }

    public static boolean drawAdvancementMap(GuiGraphicsExtractor graphics, Identifier texture, int scrollX, int scrollY) {
        if (!texture.getNamespace().equals("minecraft")) return false;
        UiArt art = switch (texture.getPath()) {
            case "textures/gui/advancements/backgrounds/stone.png" -> ADVANCEMENT_STONE;
            case "textures/gui/advancements/backgrounds/nether.png" -> ADVANCEMENT_NETHER;
            case "textures/gui/advancements/backgrounds/end.png" -> ADVANCEMENT_END;
            case "textures/gui/advancements/backgrounds/adventure.png" -> ADVANCEMENT_ADVENTURE;
            case "textures/gui/advancements/backgrounds/husbandry.png" -> ADVANCEMENT_HUSBANDRY;
            default -> null;
        };
        if (art == null) return false;
        int mapWidth = 234, mapHeight = 113;
        art.update();
        if (art.prepared == null) {
            // A single diagnostic on the panel, not hundreds of error labels in a tile grid.
            graphics.fill(0, 0, mapWidth, mapHeight, 0xff343a43);
            drawDiagnostic(graphics, art.error, 2, 2);
            return true;
        }
        // Start on the first visible tile, including a tile aligned exactly to the clip edge.
        int left = Math.floorMod(scrollX, -art.width);
        int top = Math.floorMod(scrollY, -art.height);
        for (int y = top; y < mapHeight; y += art.height) {
            for (int x = left; x < mapWidth; x += art.width) {
                GuiSvg.draw(graphics, art.prepared, x, y, -1, art.width);
            }
        }
        return true;
    }

    public static boolean drawCheckbox(GuiGraphicsExtractor graphics, Identifier sprite,
                                       int x, int y, int width, int height, int tint) {
        if (!sprite.getNamespace().equals("minecraft")) return false;
        UiArt art = switch (sprite.getPath()) {
            case "widget/checkbox" -> CHECKBOX_NORMAL;
            case "widget/checkbox_highlighted", "widget/checkbox_selected_highlighted" -> CHECKBOX_HIGHLIGHTED;
            case "widget/checkbox_selected" -> CHECKBOX_SELECTED;
            default -> null;
        };
        if (art == null || width != art.width || height != art.height) return false;
        if (art.draw(graphics, x, y, width, tint)) {
            switch (sprite.getPath()) {
                case "widget/checkbox_selected" -> drawCheckmark(graphics, x, y, (tint & 0xff000000) | 0x72df52);
                case "widget/checkbox_selected_highlighted" -> drawCheckmark(graphics, x, y, tint);
            }
        }
        return true;
    }

    private static void drawCheckmark(GuiGraphicsExtractor graphics, int x, int y, int tint) {
        TablerGlyph.CHECK.drawCentered(graphics, x + 8.5f, y + 8.5f, TablerGlyph.Size.STANDARD, tint, false);
    }

    static void warm() {
        for (UiArt art : ALL) art.update();
    }

    private void update() {
        var entry = SvgResources.lookup(id);
        int scale = Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
        if (entry == lastEntry && scale == lastScale) return;
        lastEntry = entry;
        lastScale = scale;
        prepared = null;
        error = null;
        switch (entry) {
            case SvgResources.Ready asset -> {
                try {
                    prepared = this == BOSS_TRACK ? asset.picture().prepareBossTrack(scale) : asset.picture().prepare(width, height, scale);
                } catch (IllegalArgumentException ex) {
                    error = SvgResources.Problem.UNPREPARABLE.label(id);
                    LogUtils.getLogger().warn("Cannot prepare CozyUI Modern SVG {} at GUI scale {}: {}", id, scale, ex.getMessage());
                }
            }
            case SvgResources.Problem problem -> error = problem.label(id);
        }
    }

    public boolean matchesSize(int width, int height) { return this.width == width && this.height == height; }

    int width() { return width; }
    int height() { return height; }

    public boolean draw(GuiGraphicsExtractor graphics, int x, int y) { return draw(graphics, x, y, width); }

    /** Returns true only if the picture, rather than its diagnostic, was submitted. */
    public boolean draw(GuiGraphicsExtractor graphics, int x, int y, int clipWidth) {
        return draw(graphics, x, y, clipWidth, -1);
    }

    public boolean drawTinted(GuiGraphicsExtractor graphics, int x, int y, int tint) {
        return draw(graphics, x, y, width, tint);
    }

    /** Clips to a horizontal interval without moving the artwork's origin. */
    public boolean drawSlice(GuiGraphicsExtractor graphics, int x, int y, int from, int to) {
        return draw(graphics, x, y, from, to, -1);
    }

    boolean drawTintedSlice(GuiGraphicsExtractor graphics, int x, int y, int from, int to, int tint) {
        return draw(graphics, x, y, from, to, tint);
    }

    private boolean draw(GuiGraphicsExtractor graphics, int x, int y, int clipWidth, int tint) {
        return draw(graphics, x, y, 0, clipWidth, tint);
    }

    public boolean drawInverted(GuiGraphicsExtractor graphics, int x, int y, int from, int to) {
        return drawRegion(graphics, x, y, from, to, 0, -1, true);
    }

    public boolean drawBottomSlice(GuiGraphicsExtractor graphics, int x, int y, int firstRow) {
        return drawRegion(graphics, x, y, 0, width, firstRow, -1, false);
    }

    private boolean draw(GuiGraphicsExtractor graphics, int x, int y, int from, int to, int tint) {
        return drawRegion(graphics, x, y, from, to, 0, tint, false);
    }

    private boolean drawRegion(GuiGraphicsExtractor graphics, int x, int y, int from, int to, int fromY, int tint, boolean invert) {
        if (tint >>> 24 == 0) return false;
        update();
        if (prepared != null) {
            GuiSvg.drawRegion(graphics, prepared, x, y, tint, from, to, fromY, invert);
            return true;
        }
        var font = Minecraft.getInstance().font;
        int line = font.lineHeight + 3;
        int textY = switch (this) {
            case CHEST_3, CHEST_6 -> Math.max(0, y - line);
            // Leave room for the status icons above the XP bar and separate the track/fill errors.
            case XP_TRACK, XP_FILL -> y - 12 - (errorRow + 1) * line;
            case MERCHANT_XP_TRACK, MERCHANT_XP_FILL, MERCHANT_XP_PREVIEW -> y + 8 + errorRow * line;
            default -> y + 2;
        };
        drawDiagnostic(graphics, error, x + 2, textY);
        return false;
    }

    static void drawDiagnostic(GuiGraphicsExtractor graphics, Component error, int x, int y) {
        var font = Minecraft.getInstance().font;
        graphics.fill(x - 1, y - 1, x + font.width(error) + 1, y + font.lineHeight + 1, 0xe6000000);
        graphics.text(font, error, x, y, 0xffff8080);
    }
}
