// SPDX-License-Identifier: GPL-3.0-only
package cc.aoii.cozyui.mixin;

import cc.aoii.cozyui.svg.InsetPanelArt;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.client.gui.components.SubtitleOverlay;

@Mixin(SubtitleOverlay.class)
abstract class SubtitleBackdropMixin {
    @WrapWithCondition(method = "extractRenderState", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V"))
    private boolean cozyui$backdrop(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, int color) {
        InsetPanelArt.SUBTITLE_BACKDROP.drawBackdrop(graphics, x0, y0, x1, y1, color);
        return false;
    }
}
