// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.ajtn123.cozyui.svg.InsetPanelArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.client.gui.Gui;

@Mixin(Gui.class)
abstract class ScoreboardBackdropMixin {
    @WrapWithCondition(method = "displayScoreboardSidebar", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V", ordinal = 0))
    private boolean cozyui$header(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, int color) {
        InsetPanelArt.SCOREBOARD_HEADER.drawBackdrop(graphics, x0, y0, x1, y1, color);
        return false;
    }

    @WrapWithCondition(method = "displayScoreboardSidebar", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V", ordinal = 1))
    private boolean cozyui$body(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, int color) {
        InsetPanelArt.SCOREBOARD_BODY.drawBackdrop(graphics, x0, y0, x1, y1, color);
        return false;
    }
}
