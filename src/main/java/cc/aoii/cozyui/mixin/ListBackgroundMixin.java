// SPDX-License-Identifier: GPL-3.0-only
package cc.aoii.cozyui.mixin;

import cc.aoii.cozyui.InWorldBackdropState;
import cc.aoii.cozyui.svg.InsetPanelArt;
import cc.aoii.cozyui.svg.MenuChromeArt;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractSelectionList.class)
abstract class ListBackgroundMixin {
    @Unique private static final Identifier cozyui$menuList = Identifier.withDefaultNamespace("textures/gui/menu_list_background.png");
    @Unique private static final Identifier cozyui$inWorldList = Identifier.withDefaultNamespace("textures/gui/inworld_menu_list_background.png");

    @WrapWithCondition(method = "extractListBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$listBackdrop(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                          int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        if (pipeline != RenderPipelines.GUI_TEXTURED || width <= 0 || height <= 0 || textureWidth != 32 || textureHeight != 32) return true;
        if (cozyui$inWorldList.equals(texture)) {
            if (!((InWorldBackdropState) (Object) graphics).cozyui$containsSharedBackdrop(x, y, width, height)) {
                InsetPanelArt.INWORLD_LIST_BACKGROUND.draw(graphics, x, y, width, height);
            }
        } else if (cozyui$menuList.equals(texture)) {
            InsetPanelArt.MENU_LIST_BACKGROUND.draw(graphics, x, y, width, height);
        } else return true;
        return false;
    }

    @WrapWithCondition(method = "extractListSeparators", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$separator(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                     int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        return pipeline != RenderPipelines.GUI_TEXTURED
                || !MenuChromeArt.drawSeparator(graphics, texture, x, y, u, v, width, height, textureWidth, textureHeight);
    }
}
