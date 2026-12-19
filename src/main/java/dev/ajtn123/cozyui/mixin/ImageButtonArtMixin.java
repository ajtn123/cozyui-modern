// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.ButtonArt;
import dev.ajtn123.cozyui.svg.MenuControlArt;
import dev.ajtn123.cozyui.svg.RecipeBookArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ImageButton.class)
abstract class ImageButtonArtMixin {
    @WrapWithCondition(method = "extractContents", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$button(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                            int x, int y, int width, int height) {
        var button = (ImageButton) (Object) this;
        int tint = ARGB.white(button.getAlpha());
        if (MenuControlArt.drawSocialButton(graphics, sprite, x, y, width, height, tint)
                || MenuControlArt.drawDialogWarning(graphics, sprite, x, y, width, height, tint)) return false;
        if (!button.isActive()) return true;
        return !ButtonArt.drawRecipeBookToggle(graphics, sprite, x, y, width, height, tint)
                && !RecipeBookArt.drawPage(graphics, sprite, x, y, width, height, tint);
    }
}
