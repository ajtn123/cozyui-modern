// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Gui.class)
abstract class CrosshairMixin {
    @WrapWithCondition(method = "extractCrosshair", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$reticle(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                   int x, int y, int width, int height, @Share("attackTrack") LocalBooleanRef attackTrack) {
        if (pipeline != RenderPipelines.CROSSHAIR || !sprite.getNamespace().equals("minecraft")) return true;
        UiArt art = switch (sprite.getPath()) {
            case "hud/crosshair" -> UiArt.CROSSHAIR;
            case "hud/crosshair_attack_indicator_full" -> UiArt.CROSSHAIR_ATTACK_READY;
            case "hud/crosshair_attack_indicator_background" -> UiArt.CROSSHAIR_ATTACK_TRACK;
            default -> null;
        };
        if (art == null || !art.matchesSize(width, height)) return true;
        if (art == UiArt.CROSSHAIR_ATTACK_TRACK) {
            attackTrack.set(true);
        } else {
            art.drawInverted(graphics, x, y, 0, width);
        }
        return false;
    }

    @WrapWithCondition(method = "extractCrosshair", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"))
    private boolean cozyui$attackProgress(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                          int spriteWidth, int spriteHeight, int u, int v, int x, int y, int width, int height,
                                          @Share("attackTrack") LocalBooleanRef attackTrack) {
        if (!attackTrack.get()) return true;
        if (pipeline != RenderPipelines.CROSSHAIR || !sprite.getNamespace().equals("minecraft")
                || !sprite.getPath().equals("hud/crosshair_attack_indicator_progress")
                || !UiArt.CROSSHAIR_ATTACK_FILL.matchesSize(spriteWidth, spriteHeight) || u != 0 || v != 0 || height != spriteHeight) {
            UiArt.CROSSHAIR_ATTACK_TRACK.drawInverted(graphics, x, y, 0, 16);
            return true;
        }
        // Inversion passes must not overlap. Use complementary intervals at the native progress boundary.
        int fill = Math.clamp(width, 0, spriteWidth);
        if (fill < spriteWidth) UiArt.CROSSHAIR_ATTACK_TRACK.drawInverted(graphics, x, y, fill, spriteWidth);
        if (fill > 0) UiArt.CROSSHAIR_ATTACK_FILL.drawInverted(graphics, x, y, 0, fill);
        return false;
    }
}
