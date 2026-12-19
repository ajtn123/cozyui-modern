// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.MenuButtonArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractButton.class)
abstract class DefaultButtonArtMixin {
    @WrapWithCondition(method = "extractDefaultSprite", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V"))
    private boolean cozyui$face(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                int x, int y, int width, int height, int tint) {
        return pipeline != RenderPipelines.GUI_TEXTURED || !MenuButtonArt.draw((AbstractButton) (Object) this,
                graphics, sprite, x, y, width, height, tint);
    }
}
