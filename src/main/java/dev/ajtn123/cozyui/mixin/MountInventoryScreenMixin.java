// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.InventoryArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractMountInventoryScreen;
import net.minecraft.client.gui.screens.inventory.HorseInventoryScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractMountInventoryScreen.class)
abstract class MountInventoryScreenMixin {
    @Unique private static final Identifier cozyui$texture = Identifier.withDefaultNamespace("textures/gui/container/horse.png");
    @Unique private static final Identifier cozyui$chestSlots = Identifier.withDefaultNamespace("container/horse/chest_slots");
    @Shadow @Final protected int inventoryColumns;
    @Shadow protected abstract boolean shouldRenderSaddleSlot();
    @Shadow protected abstract boolean shouldRenderArmorSlot();

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$panel(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                 int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight,
                                 @Share("horseArt") LocalBooleanRef horseArt) {
        Object screen = this;
        if (!cozyui$texture.equals(texture) || u != 0 || v != 0 || width != 176 || height != 166
                || !(screen instanceof HorseInventoryScreen horse) || !InventoryArt.supportsHorse(horse, this.inventoryColumns)) return true;
        horseArt.set(true);
        InventoryArt.drawHorse(graphics, x, y, horse.getMenu(), this.inventoryColumns,
                this.shouldRenderSaddleSlot(), this.shouldRenderArmorSlot());
        return false;
    }

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"))
    private boolean cozyui$chestGrid(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                     int textureWidth, int textureHeight, int u, int v, int x, int y, int width, int height,
                                     @Share("horseArt") LocalBooleanRef horseArt) {
        return !horseArt.get() || !cozyui$chestSlots.equals(sprite) || width != this.inventoryColumns * 18 || height != 54;
    }

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/screens/inventory/AbstractMountInventoryScreen;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V"))
    private boolean cozyui$equipment(AbstractMountInventoryScreen<?> screen, GuiGraphicsExtractor graphics, int x, int y,
                                     @Share("horseArt") LocalBooleanRef horseArt) {
        return !horseArt.get();
    }
}
