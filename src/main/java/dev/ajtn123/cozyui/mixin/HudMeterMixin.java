// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.HudMeterArt;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Gui.class)
abstract class HudMeterMixin {
    @WrapWithCondition(method = {"extractHeart", "extractArmor", "extractFood", "extractAirBubbles", "extractVehicleHealth"},
            at = @At(value = "INVOKE", target =
                    "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private static boolean cozyui$pip(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                       int x, int y, int width, int height) {
        return !HudMeterArt.pip(graphics, sprite, x, y, width, height);
    }
}
