// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.InventoryArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractMountInventoryScreen;
import net.minecraft.client.gui.screens.inventory.HorseInventoryScreen;
import net.minecraft.client.gui.screens.inventory.NautilusInventoryScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractMountInventoryScreen.class)
abstract class MountInventoryScreenMixin {
    @Unique private static final Identifier cozyui$horseTexture = Identifier.withDefaultNamespace("textures/gui/container/horse.png");
    @Unique private static final Identifier cozyui$nautilusTexture = Identifier.withDefaultNamespace("textures/gui/container/nautilus.png");
    @Unique private static final Identifier cozyui$chestSlots = Identifier.withDefaultNamespace("container/horse/chest_slots");
    @Shadow @Final protected int inventoryColumns;
    @Shadow protected abstract boolean shouldRenderSaddleSlot();
    @Shadow protected abstract boolean shouldRenderArmorSlot();

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$panel(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                 int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight,
                                 @Share("mountArt") LocalBooleanRef mountArt) {
        if (u != 0 || v != 0 || width != 176 || height != 166 || textureWidth != 256 || textureHeight != 256) return true;
        Object screen = this;
        if (cozyui$horseTexture.equals(texture) && screen instanceof HorseInventoryScreen horse
                && InventoryArt.supportsHorse(horse, this.inventoryColumns)) {
            InventoryArt.drawHorse(graphics, x, y, horse.getMenu(), this.inventoryColumns,
                    this.shouldRenderSaddleSlot(), this.shouldRenderArmorSlot());
        } else if (cozyui$nautilusTexture.equals(texture) && screen instanceof NautilusInventoryScreen nautilus
                && this.inventoryColumns == 0 && InventoryArt.supportsNautilus(nautilus)) {
            InventoryArt.drawNautilus(graphics, x, y, nautilus.getMenu(), this.shouldRenderSaddleSlot(), this.shouldRenderArmorSlot());
        } else return true;
        mountArt.set(true);
        return false;
    }

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"))
    private boolean cozyui$chestGrid(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                     int textureWidth, int textureHeight, int u, int v, int x, int y, int width, int height,
                                     @Share("mountArt") LocalBooleanRef mountArt) {
        return !mountArt.get() || !cozyui$chestSlots.equals(sprite) || width != this.inventoryColumns * 18 || height != 54;
    }

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/screens/inventory/AbstractMountInventoryScreen;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V"))
    private boolean cozyui$equipment(AbstractMountInventoryScreen<?> screen, GuiGraphicsExtractor graphics, int x, int y,
                                     @Share("mountArt") LocalBooleanRef mountArt) {
        return !mountArt.get();
    }

    @WrapOperation(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/screens/inventory/InventoryScreen;extractEntityInInventoryFollowsMouse(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIIIIFFFLnet/minecraft/world/entity/LivingEntity;)V"))
    private void cozyui$preview(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1,
                                int size, float offsetY, float mouseX, float mouseY, LivingEntity mount,
                                Operation<Void> original, @Share("mountArt") LocalBooleanRef mountArt) {
        // Match the narrower Nautilus well without moving the center or changing the model scale.
        int inset = mountArt.get() && (Object) this instanceof NautilusInventoryScreen ? 2 : 0;
        original.call(graphics, x0 + inset, y0, x1 - inset, y1, size, offsetY, mouseX, mouseY, mount);
    }
}
