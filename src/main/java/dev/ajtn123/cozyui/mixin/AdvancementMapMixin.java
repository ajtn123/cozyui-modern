// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.advancements.AdvancementTab;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AdvancementTab.class)
abstract class AdvancementMapMixin {
    @Shadow private double scrollX;
    @Shadow private double scrollY;

    @WrapWithCondition(method = "extractContents", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$mapBackground(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                         int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight,
                                         @Share("drawNativeMap") LocalRef<Boolean> drawNative) {
        Boolean nativeMap = drawNative.get();
        if (nativeMap == null) {
            // Submit the whole styled map at the first background blit, within vanilla's pose and scissor.
            nativeMap = !UiArt.drawAdvancementMap(graphics, texture, Mth.floor(this.scrollX), Mth.floor(this.scrollY));
            drawNative.set(nativeMap);
        }
        return nativeMap;
    }
}
