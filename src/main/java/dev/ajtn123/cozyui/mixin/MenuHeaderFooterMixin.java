// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.realmsclient.gui.screens.configuration.RealmsConfigureWorldScreen;
import dev.ajtn123.cozyui.svg.InsetPanelArt;
import dev.ajtn123.cozyui.svg.MenuChromeArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({CreateWorldScreen.class, StatsScreen.class, RealmsConfigureWorldScreen.class})
abstract class MenuHeaderFooterMixin {
    @WrapWithCondition(method = "extractMenuBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$headerTint(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                      int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        if (pipeline != RenderPipelines.GUI_TEXTURED || !CreateWorldScreen.TAB_HEADER_BACKGROUND.equals(texture)
                || u != 0 || v != 0 || textureWidth != 16 || textureHeight != 16) return true;
        InsetPanelArt.MENU_TAB_HEADER.draw(graphics, x, y, width, height);
        return false;
    }

    @WrapWithCondition(method = "extractRenderState", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$footer(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                   int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        return pipeline != RenderPipelines.GUI_TEXTURED
                || !MenuChromeArt.drawSeparator(graphics, texture, x, y, u, v, width, height, textureWidth, textureHeight);
    }
}
