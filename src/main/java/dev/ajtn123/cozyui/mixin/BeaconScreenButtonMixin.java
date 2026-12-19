// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.client.gui.screens.inventory.BeaconScreen$BeaconScreenButton")
abstract class BeaconScreenButtonMixin {
    @WrapWithCondition(method = "extractContents", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$beaconButton(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                        int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft") || width != 22 || height != 22) return true;
        UiArt art = switch (sprite.getPath()) {
            case "container/beacon/button" -> UiArt.BEACON_BUTTON_NORMAL;
            case "container/beacon/button_selected" -> UiArt.BEACON_BUTTON_SELECTED;
            case "container/beacon/button_disabled" -> UiArt.BEACON_BUTTON_DISABLED;
            case "container/beacon/button_highlighted" -> UiArt.BEACON_BUTTON_HIGHLIGHTED;
            default -> null;
        };
        if (art == null) return true;
        art.draw(graphics, x, y);
        return false;
    }
}
