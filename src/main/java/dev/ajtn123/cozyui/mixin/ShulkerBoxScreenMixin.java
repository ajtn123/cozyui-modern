// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.ShulkerBoxArt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShulkerBoxScreen.class)
abstract class ShulkerBoxScreenMixin {
    @Unique private static final Identifier cozyui$texture = Identifier.withDefaultNamespace("textures/gui/container/shulker_box.png");
    @Unique private int cozyui$tint;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void cozyui$boxTint(ShulkerBoxMenu menu, Inventory inventory, Component title, CallbackInfo ci) {
        this.cozyui$tint = ShulkerBoxArt.consumeTint(Minecraft.getInstance().level);
    }

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$panel(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                 int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        if (!cozyui$texture.equals(texture) || u != 0 || v != 0 || width != 176 || height != 167) return true;
        var screen = (ShulkerBoxScreen) (Object) this;
        ShulkerBoxArt.draw(graphics, x, y, screen.getMenu(), this.cozyui$tint);
        return false;
    }
}
