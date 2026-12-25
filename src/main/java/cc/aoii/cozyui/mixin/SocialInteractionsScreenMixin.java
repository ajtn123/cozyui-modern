// SPDX-License-Identifier: GPL-3.0-only
package cc.aoii.cozyui.mixin;

import cc.aoii.cozyui.svg.InsetPanelArt;
import cc.aoii.cozyui.svg.MenuControlArt;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.social.SocialInteractionsScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SocialInteractionsScreen.class)
abstract class SocialInteractionsScreenMixin {
    @Unique private static final Identifier cozyui$panel = Identifier.withDefaultNamespace("social_interactions/background");
    @Unique private static final Identifier cozyui$search = Identifier.withDefaultNamespace("icon/search");

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$socialBackground(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                             int x, int y, int width, int height) {
        if (cozyui$panel.equals(sprite) && width == 236 && height >= 68) {
            InsetPanelArt.SOCIAL_PANEL.draw(graphics, x, y, width, height);
            return false;
        }
        if (cozyui$search.equals(sprite) && width == 12 && height == 12) {
            MenuControlArt.drawSocialSearch(graphics, x, y);
            return false;
        }
        return true;
    }
}
