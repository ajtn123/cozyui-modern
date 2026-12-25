// SPDX-License-Identifier: GPL-3.0-only
package cc.aoii.cozyui.mixin;

import cc.aoii.cozyui.svg.MenuChromeArt;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TabNavigationBar.class)
abstract class TabNavigationSeparatorMixin {
    @WrapWithCondition(method = "extractRenderState", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$header(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                   int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        return pipeline != RenderPipelines.GUI_TEXTURED
                || !MenuChromeArt.drawSeparator(graphics, texture, x, y, u, v, width, height, textureWidth, textureHeight);
    }
}
