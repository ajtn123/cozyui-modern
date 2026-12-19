// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import org.jspecify.annotations.Nullable;

/** Art slots for vanilla Creative Inventory backgrounds and sprites. */
public final class CreativeInventoryArt {
    private static final String SPRITE_PREFIX = "container/creative_inventory/";
    private static final Map<Identifier, UiArt> TABS = indexTabs();

    private CreativeInventoryArt() {}

    public static @Nullable UiArt panelFor(Identifier texture, CreativeModeTab.Type type, int width, int height) {
        if (!texture.getNamespace().equals("minecraft")) return null;
        UiArt panel = switch (texture.getPath()) {
            case "textures/gui/container/creative_inventory/tab_inventory.png" -> type == CreativeModeTab.Type.INVENTORY ? UiArt.CREATIVE_INVENTORY : null;
            case "textures/gui/container/creative_inventory/tab_items.png" -> UiArt.CREATIVE_ITEMS;
            case "textures/gui/container/creative_inventory/tab_item_search.png" -> UiArt.CREATIVE_SEARCH;
            default -> null;
        };
        return panel != null && width == panel.width() && height == panel.height() ? panel : null;
    }

    public static void drawPanel(GuiGraphicsExtractor graphics, UiArt panel, int x, int y) {
        if (panel.draw(graphics, x, y) && panel == UiArt.CREATIVE_INVENTORY) {
            TablerGlyph.TRASH_X.drawCentered(graphics, x + 181, y + 120, TablerGlyph.Size.STANDARD, 0xffffeeed, true);
        }
    }

    public static boolean drawTab(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        return drawSprite(graphics, TABS.get(sprite), x, y, width, height);
    }

    public static boolean drawScroller(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y,
                                       int width, int height, boolean canScroll) {
        if (!sprite.getNamespace().equals("minecraft")) return false;
        UiArt art = switch (sprite.getPath()) {
            case SPRITE_PREFIX + "scroller" -> canScroll ? UiArt.CREATIVE_SCROLLER : UiArt.CREATIVE_SCROLLER_DISABLED;
            case SPRITE_PREFIX + "scroller_disabled" -> UiArt.CREATIVE_SCROLLER_DISABLED;
            default -> null;
        };
        return drawSprite(graphics, art, x, y, width, height);
    }

    private static boolean drawSprite(GuiGraphicsExtractor graphics, @Nullable UiArt art, int x, int y, int width, int height) {
        if (art == null || width != art.width() || height != art.height()) return false;
        art.draw(graphics, x, y);
        return true;
    }

    private static Map<Identifier, UiArt> indexTabs() {
        var tabs = new HashMap<Identifier, UiArt>();
        for (int i = 1; i <= 7; i++) {
            tabs.put(Identifier.withDefaultNamespace(SPRITE_PREFIX + "tab_top_unselected_" + i), UiArt.CREATIVE_TAB_TOP);
            tabs.put(Identifier.withDefaultNamespace(SPRITE_PREFIX + "tab_top_selected_" + i), UiArt.CREATIVE_TAB_TOP_SELECTED);
            tabs.put(Identifier.withDefaultNamespace(SPRITE_PREFIX + "tab_bottom_unselected_" + i), UiArt.CREATIVE_TAB_BOTTOM);
            tabs.put(Identifier.withDefaultNamespace(SPRITE_PREFIX + "tab_bottom_selected_" + i), UiArt.CREATIVE_TAB_BOTTOM_SELECTED);
        }
        return Map.copyOf(tabs);
    }
}
