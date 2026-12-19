// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.InWorldBackdropState;
import dev.ajtn123.cozyui.svg.InsetPanelArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Screen.class)
abstract class InWorldMenuBackgroundMixin {
    @Unique private static final Identifier cozyui$inWorld = Identifier.withDefaultNamespace("textures/gui/inworld_menu_background.png");

    @WrapWithCondition(method = "extractMenuBackgroundTexture", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private static boolean cozyui$sharedBackdrop(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                                  int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        if (!cozyui$inWorld.equals(texture) || x != 0 || y != 0 || width != graphics.guiWidth() || height != graphics.guiHeight()
                || u != 0 || v != 0 || textureWidth != 32 || textureHeight != 32) return true;
        InsetPanelArt.INWORLD_MENU_BACKGROUND.draw(graphics, x, y, width, height);
        ((InWorldBackdropState) (Object) graphics).cozyui$markSharedBackdrop();
        return false;
    }
}
