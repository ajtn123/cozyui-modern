// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.BlastFurnaceScreen;
import net.minecraft.client.gui.screens.inventory.BrewingStandScreen;
import net.minecraft.client.gui.screens.inventory.CartographyTableScreen;
import net.minecraft.client.gui.screens.inventory.CrafterScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.DispenserScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.client.gui.screens.inventory.FurnaceScreen;
import net.minecraft.client.gui.screens.inventory.SmokerScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractContainerScreen.class)
abstract class ContainerLabelsMixin {
    @WrapWithCondition(method = "extractLabels", at = @At(value = "INVOKE", ordinal = 1, target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V"))
    private boolean cozyui$inventoryLabel(GuiGraphicsExtractor graphics, Font font, Component text,
                                          int x, int y, int color, boolean shadow) {
        // Beacon already omits this label in vanilla. Other containers keep theirs for now.
        Object screen = this;
        return !(screen instanceof AnvilScreen || screen instanceof FurnaceScreen
                || screen instanceof BlastFurnaceScreen || screen instanceof SmokerScreen || screen instanceof BrewingStandScreen
                || screen instanceof CraftingScreen || screen instanceof CrafterScreen || screen instanceof CartographyTableScreen
                || screen instanceof DispenserScreen || screen instanceof EnchantmentScreen);
    }
}
