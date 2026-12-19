// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui;

import dev.ajtn123.cozyui.svg.TablerGlyph;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.util.ARGB;
import org.jspecify.annotations.Nullable;

/** NeoForge's original page button, with a chevron in place of its visible ASCII label. */
public final class CreativePageButton extends Button.Plain {
    private final @Nullable TablerGlyph arrow;

    public CreativePageButton(Button.Builder builder) {
        super(builder);
        arrow = switch (getMessage().getString()) {
            case "<" -> TablerGlyph.CHEVRON_LEFT;
            case ">" -> TablerGlyph.CHEVRON_RIGHT;
            default -> null;
        };
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (arrow == null) {
            super.extractContents(graphics, mouseX, mouseY, partialTick);
            return;
        }
        extractDefaultSprite(graphics);
        // Center the ink on the flat face, one unit above the midpoint of the button and its bottom ledge.
        arrow.drawCentered(graphics, getX() + getWidth() / 2f, getY() + getHeight() / 2f - 1,
                TablerGlyph.Size.COMPACT, ARGB.color(this.alpha, getFGColor()), true);
    }
}
