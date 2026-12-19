// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.ContainerArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemCombinerScreen.class)
abstract class ItemCombinerScreenMixin {
    @Unique private static final Identifier cozyui$anvil = Identifier.withDefaultNamespace("textures/gui/container/anvil.png");

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$anvilPanel(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                      int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        if (!cozyui$anvil.equals(texture) || width != 176 || height != 166 || !((Object) this instanceof AnvilScreen anvil)) return true;
        ContainerArt.drawAnvil(graphics, x, y, anvil.getMenu());
        return false;
    }
}
