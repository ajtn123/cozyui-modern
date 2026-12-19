// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

/** Identifies the sidebar search box for the render-only sprite hook. */
public final class RecipeBookSearchBox extends EditBox {
    public RecipeBookSearchBox(Font font, int x, int y, int width, int height, Component narration) {
        super(font, x, y, width, height, narration);
    }
}
