// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Gui.class)
abstract class HotbarMixin {
    @Shadow @Final private static Identifier HOTBAR_SPRITE;

    @Redirect(method = "extractItemHotbar", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private void cozyui$hotbar(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                               int x, int y, int width, int height) {
        if (HOTBAR_SPRITE.equals(sprite)) {
            UiArt.HOTBAR.draw(graphics, x, y);
        } else if (sprite.getNamespace().equals("minecraft") && sprite.getPath().equals("hud/hotbar_attack_indicator_background")
                && UiArt.HOTBAR_ATTACK_TRACK.matchesSize(width, height)) {
            UiArt.HOTBAR_ATTACK_TRACK.draw(graphics, x, y);
        } else {
            graphics.blitSprite(pipeline, sprite, x, y, width, height);
        }
    }

    @WrapWithCondition(method = "extractItemHotbar", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"))
    private boolean cozyui$attackProgress(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                          int spriteWidth, int spriteHeight, int u, int v, int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft") || !sprite.getPath().equals("hud/hotbar_attack_indicator_progress")
                || !UiArt.HOTBAR_ATTACK_FILL.matchesSize(spriteWidth, spriteHeight) || u != 0 || width != spriteWidth
                || v < 0 || height < 0 || height + v != spriteHeight) return true;
        if (height > 0) UiArt.HOTBAR_ATTACK_FILL.drawBottomSlice(graphics, x, y - v, v);
        return false;
    }
}
