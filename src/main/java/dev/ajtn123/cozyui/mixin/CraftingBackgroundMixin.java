// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.CraftingArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.CrafterScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({CraftingScreen.class, CrafterScreen.class})
abstract class CraftingBackgroundMixin {
    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$craftingPanel(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                        int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        if (width != 176 || height != 166 || !texture.getNamespace().equals("minecraft")) return true;
        Object screen = this;
        if (screen instanceof CraftingScreen table && texture.getPath().equals("textures/gui/container/crafting_table.png")) {
            CraftingArt.drawPanel(graphics, x, y, table.getMenu().getSlot(10), false);
        } else if (screen instanceof CrafterScreen crafter && texture.getPath().equals("textures/gui/container/crafter.png")) {
            CraftingArt.drawPanel(graphics, x, y, crafter.getMenu().getSlot(9), true);
        } else {
            return true;
        }
        return false;
    }
}
