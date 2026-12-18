// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.ExperienceBarRenderer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ExperienceBarRenderer.class)
abstract class ExperienceBarMixin {
    @Redirect(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private void cozyui$track(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                              int x, int y, int width, int height) {
        UiArt.XP_TRACK.draw(graphics, x, y);
    }

    @Redirect(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"))
    private void cozyui$fill(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                             int spriteWidth, int spriteHeight, int u, int v, int x, int y, int width, int height) {
        UiArt.XP_FILL.draw(graphics, x, y, width);
    }
}
