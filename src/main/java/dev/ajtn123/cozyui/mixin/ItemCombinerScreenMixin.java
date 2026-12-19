// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.ContainerArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.client.gui.screens.inventory.SmithingScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemCombinerScreen.class)
abstract class ItemCombinerScreenMixin {
    @Unique private static final Identifier cozyui$anvil = Identifier.withDefaultNamespace("textures/gui/container/anvil.png");
    @Unique private static final Identifier cozyui$smithing = Identifier.withDefaultNamespace("textures/gui/container/smithing.png");

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$panel(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                 int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight,
                                 @Share("smithingArt") LocalBooleanRef smithingArt) {
        if (width != 176 || height != 166 || u != 0 || v != 0) return true;
        Object screen = this;
        if (cozyui$anvil.equals(texture) && screen instanceof AnvilScreen anvil) {
            ContainerArt.drawAnvil(graphics, x, y, anvil.getMenu());
        } else if (cozyui$smithing.equals(texture) && screen instanceof SmithingScreen smithing) {
            smithingArt.set(true);
            ContainerArt.drawSmithing(graphics, x, y, smithing.getMenu());
        } else {
            return true;
        }
        return false;
    }

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/screens/inventory/ItemCombinerScreen;extractErrorIcon(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V"))
    private boolean cozyui$errorIcon(ItemCombinerScreen<?> screen, GuiGraphicsExtractor graphics, int x, int y,
                                     @Share("smithingArt") LocalBooleanRef smithingArt) {
        return !smithingArt.get();
    }
}
