// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.ContainerArt;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AnvilScreen.class)
abstract class AnvilScreenMixin {
    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$nameField(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                      int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft") || width != 110 || height != 16) return true;
        UiArt art = switch (sprite.getPath()) {
            case "container/anvil/text_field" -> UiArt.ANVIL_NAME;
            case "container/anvil/text_field_disabled" -> UiArt.ANVIL_NAME_DISABLED;
            default -> null;
        };
        if (art == null) return true;
        art.draw(graphics, x, y);
        return false;
    }

    @WrapWithCondition(method = "extractErrorIcon", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$errorIcon(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                      int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft") || !sprite.getPath().equals("container/anvil/error")
                || width != 28 || height != 21) return true;
        ContainerArt.drawAnvilStatus(graphics, x + 14, y + 10, true);
        return false;
    }
}
