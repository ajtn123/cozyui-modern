// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.InWorldBackdropState;
import dev.ajtn123.cozyui.svg.InsetPanelArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractSelectionList.class)
abstract class ListBackgroundMixin {
    @Unique private static final Identifier cozyui$inWorldList = Identifier.withDefaultNamespace("textures/gui/inworld_menu_list_background.png");

    @WrapWithCondition(method = "extractListBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$skipSecondTint(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                          int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        return !cozyui$inWorldList.equals(texture) || !((InWorldBackdropState) (Object) graphics).cozyui$hasSharedBackdrop();
    }

    @WrapWithCondition(method = "extractListSeparators", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$separator(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                     int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        if (width <= 0 || height != 2 || u != 0 || v != 0 || textureWidth != 32 || textureHeight != 2) return true;
        if (texture.equals(Screen.INWORLD_HEADER_SEPARATOR) || texture.equals(Screen.INWORLD_FOOTER_SEPARATOR)) {
            // The rounded template has six units of margin on each end and a one-unit radius.
            if (width < 14) return true;
            InsetPanelArt.INWORLD_LIST_SEPARATOR.draw(graphics, x, y, width, height);
            return false;
        }
        // Keep only the outer, light row of each title-menu separator, with no horizontal inset.
        if (texture.equals(Screen.HEADER_SEPARATOR)) {
            InsetPanelArt.LIST_SEPARATOR_SOLID.draw(graphics, x, y, width, 1);
        } else if (texture.equals(Screen.FOOTER_SEPARATOR)) {
            InsetPanelArt.LIST_SEPARATOR_SOFT.draw(graphics, x, y + 1, width, 1);
        } else {
            return true;
        }
        return false;
    }
}
