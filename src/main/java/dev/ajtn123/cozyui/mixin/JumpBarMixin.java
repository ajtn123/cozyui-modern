// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.JumpableVehicleBarRenderer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(JumpableVehicleBarRenderer.class)
abstract class JumpBarMixin {
    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$track(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                  int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft")) return true;
        var art = switch (sprite.getPath()) {
            case "hud/jump_bar_background" -> UiArt.JUMP_TRACK;
            case "hud/jump_bar_cooldown" -> UiArt.JUMP_COOLDOWN;
            default -> null;
        };
        if (art == null || !art.matchesSize(width, height)) return true;
        art.draw(graphics, x, y);
        return false;
    }

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"))
    private boolean cozyui$charge(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                   int spriteWidth, int spriteHeight, int u, int v, int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft") || !sprite.getPath().equals("hud/jump_bar_progress")
                || !UiArt.JUMP_CHARGE.matchesSize(spriteWidth, spriteHeight) || u != 0 || v != 0 || height != spriteHeight) return true;
        UiArt.JUMP_CHARGE.draw(graphics, x, y, width);
        return false;
    }
}
