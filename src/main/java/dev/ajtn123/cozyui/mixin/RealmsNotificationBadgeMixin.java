// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.VanillaIconArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "com.mojang.realmsclient.RealmsMainScreen$NotificationButton")
abstract class RealmsNotificationBadgeMixin {
    @WrapWithCondition(method = "extractNotificationCounter", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$drawCounter(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                       int x, int y, int width, int height) {
        return !VanillaIconArt.drawNotification(graphics, sprite, x, y, width, height);
    }
}
