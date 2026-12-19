// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.InsetPanelArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EffectsInInventory.class)
abstract class InventoryEffectsMixin {
    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$effectCard(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                      int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft") || width < 32 || height != 32) return true;
        InsetPanelArt art = switch (sprite.getPath()) {
            case "container/inventory/effect_background" -> InsetPanelArt.INVENTORY_EFFECT;
            case "container/inventory/effect_background_ambient" -> InsetPanelArt.INVENTORY_EFFECT_AMBIENT;
            default -> null;
        };
        if (art == null) return true;
        art.draw(graphics, x, y, width, height);
        return false;
    }
}
