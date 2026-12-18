// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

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
        } else {
            graphics.blitSprite(pipeline, sprite, x, y, width, height);
        }
    }
}
