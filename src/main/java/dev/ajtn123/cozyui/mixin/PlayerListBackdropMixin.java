// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.ajtn123.cozyui.svg.InsetPanelArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.client.gui.components.PlayerTabOverlay;

@Mixin(PlayerTabOverlay.class)
abstract class PlayerListBackdropMixin {
    @WrapWithCondition(method = "extractRenderState", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V"))
    private boolean cozyui$backdrop(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, int color) {
        // Individual entries are eight units tall; header, footer, and list sheets are at least ten.
        var art = y1 - y0 == 8 ? InsetPanelArt.PLAYER_LIST_ROW : InsetPanelArt.PLAYER_LIST_PANEL;
        art.drawBackdrop(graphics, x0, y0, x1, y1, color);
        return false;
    }
}
