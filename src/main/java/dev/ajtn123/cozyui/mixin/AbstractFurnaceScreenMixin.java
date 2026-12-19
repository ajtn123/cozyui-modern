// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.FurnaceArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractFurnaceScreen.class)
abstract class AbstractFurnaceScreenMixin {
    @Shadow @Final private Identifier texture;

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$furnacePanel(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                       int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        var art = FurnaceArt.forTexture(texture);
        if (art == null || width != 176 || height != 166) return true;
        var menu = ((AbstractFurnaceScreen<?>) (Object) this).getMenu();
        art.drawBackground(graphics, x, y, menu.getSlot(3));
        return false;
    }

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"))
    private boolean cozyui$furnaceProgress(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                          int spriteWidth, int spriteHeight, int u, int v, int x, int y, int width, int height) {
        var art = FurnaceArt.forTexture(texture);
        var screen = (AbstractFurnaceScreen<?>) (Object) this;
        if (art == null || screen.getImageWidth() != 176 || screen.getImageHeight() != 166 || !sprite.getNamespace().equals("minecraft")) return true;
        boolean flame = spriteWidth == 14 && spriteHeight == 14 && sprite.getPath().endsWith("/lit_progress");
        boolean arrow = spriteWidth == 24 && spriteHeight == 16 && sprite.getPath().endsWith("/burn_progress");
        if (!flame && !arrow) return true;
        art.drawProgress(graphics, flame, u, v, x, y, width, height);
        return false;
    }
}
