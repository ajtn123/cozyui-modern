// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.BrewingArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.BrewingStandScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BrewingStandScreen.class)
abstract class BrewingStandScreenMixin {
    @Unique private static final Identifier cozyui$texture = Identifier.withDefaultNamespace("textures/gui/container/brewing_stand.png");

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$brewingPanel(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                        int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        if (!cozyui$texture.equals(texture) || width != 176 || height != 166) return true;
        var menu = ((BrewingStandScreen) (Object) this).getMenu();
        BrewingArt.drawBackground(graphics, x, y, menu.getSlot(5));
        return false;
    }

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"))
    private boolean cozyui$brewingProgress(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                           int spriteWidth, int spriteHeight, int u, int v, int x, int y, int width, int height) {
        var screen = (BrewingStandScreen) (Object) this;
        return screen.getImageWidth() != 176 || screen.getImageHeight() != 166 || !sprite.getNamespace().equals("minecraft")
                || !BrewingArt.drawProgress(graphics, sprite.getPath(), spriteWidth, spriteHeight, u, v, x, y, width, height);
    }
}
