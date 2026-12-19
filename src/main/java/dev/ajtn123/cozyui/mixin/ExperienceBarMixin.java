// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.ExperienceBarRenderer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ExperienceBarRenderer.class)
abstract class ExperienceBarMixin {
    @Shadow @Final private static Identifier EXPERIENCE_BAR_BACKGROUND_SPRITE;
    @Shadow @Final private static Identifier EXPERIENCE_BAR_PROGRESS_SPRITE;

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$track(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                 int x, int y, int width, int height) {
        if (pipeline != RenderPipelines.GUI_TEXTURED || !EXPERIENCE_BAR_BACKGROUND_SPRITE.equals(sprite)
                || !UiArt.XP_TRACK.matchesSize(width, height)) return true;
        UiArt.XP_TRACK.draw(graphics, x, y);
        return false;
    }

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"))
    private boolean cozyui$fill(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                int spriteWidth, int spriteHeight, int u, int v, int x, int y, int width, int height) {
        if (pipeline != RenderPipelines.GUI_TEXTURED || !EXPERIENCE_BAR_PROGRESS_SPRITE.equals(sprite)
                || !UiArt.XP_FILL.matchesSize(spriteWidth, spriteHeight) || u != 0 || v != 0 || height != spriteHeight) return true;
        UiArt.XP_FILL.draw(graphics, x, y, width);
        return false;
    }
}
