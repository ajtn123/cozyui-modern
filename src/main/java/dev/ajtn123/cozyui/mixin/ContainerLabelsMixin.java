// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.ajtn123.cozyui.ChestPanel;
import dev.ajtn123.cozyui.svg.InventoryArt;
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
import net.minecraft.client.gui.screens.inventory.GrindstoneScreen;
import net.minecraft.client.gui.screens.inventory.HopperScreen;
import net.minecraft.client.gui.screens.inventory.HorseInventoryScreen;
import net.minecraft.client.gui.screens.inventory.LoomScreen;
import net.minecraft.client.gui.screens.inventory.NautilusInventoryScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.client.gui.screens.inventory.SmithingScreen;
import net.minecraft.client.gui.screens.inventory.SmokerScreen;
import net.minecraft.client.gui.screens.inventory.StonecutterScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractContainerScreen.class)
abstract class ContainerLabelsMixin {
    @WrapWithCondition(method = "extractLabels", at = @At(value = "INVOKE", ordinal = 0, target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V"))
    private boolean cozyui$title(GuiGraphicsExtractor graphics, Font font, Component text,
                                 int x, int y, int color, boolean shadow) {
        Object screen = this;
        if (screen instanceof HopperScreen hopper && hopper.getImageWidth() == 176 && hopper.getImageHeight() == 133) {
            graphics.text(font, text, 88 - font.width(text) / 2, y, color, shadow);
        } else if (screen instanceof ShulkerBoxScreen shulker && shulker.getImageWidth() == 176 && shulker.getImageHeight() == 167) {
            graphics.text(font, text, x, y, 0xff111014, shadow);
        } else {
            return true;
        }
        return false;
    }

    @WrapWithCondition(method = "extractLabels", at = @At(value = "INVOKE", ordinal = 1, target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V"))
    private boolean cozyui$inventoryLabel(GuiGraphicsExtractor graphics, Font font, Component text,
                                          int x, int y, int color, boolean shadow) {
        var screen = (AbstractContainerScreen<?>) (Object) this;
        if (screen.getImageWidth() != 176) return true;
        // Match the size checks used when we replace the corresponding backgrounds.
        if (screen instanceof HopperScreen) return screen.getImageHeight() != 133;
        if (screen instanceof ShulkerBoxScreen) return screen.getImageHeight() != 167;
        if (ChestPanel.art(screen) != null) return false;
        if (screen.getImageHeight() != 166) return true;
        return !(screen instanceof AnvilScreen || screen instanceof FurnaceScreen
                || screen instanceof BlastFurnaceScreen || screen instanceof SmokerScreen || screen instanceof BrewingStandScreen
                || screen instanceof CraftingScreen || screen instanceof CrafterScreen || screen instanceof CartographyTableScreen
                || screen instanceof DispenserScreen || screen instanceof EnchantmentScreen
                || screen instanceof GrindstoneScreen || screen instanceof LoomScreen
                || screen instanceof SmithingScreen || screen instanceof StonecutterScreen
                || (screen instanceof HorseInventoryScreen horse && InventoryArt.supportsHorse(horse))
                || (screen instanceof NautilusInventoryScreen nautilus && InventoryArt.supportsNautilus(nautilus)));
    }
}
