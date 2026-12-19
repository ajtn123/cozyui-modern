// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.mojang.logging.LogUtils;
import dev.ajtn123.cozyui.ChestPanel;
import dev.ajtn123.cozyui.svg.ContainerArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ContainerScreen.class)
abstract class ChestScreenMixin extends AbstractContainerScreen<ChestMenu> {
    @Unique private static boolean cozyui$reported;

    protected ChestScreenMixin(ChestMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "extractBackground", at = @At("HEAD"), cancellable = true)
    private void cozyui$panel(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        var art = ChestPanel.art(this);
        if (art == null) return;
        super.extractBackground(graphics, mouseX, mouseY, delta);
        ContainerArt.drawPlayerInventory(graphics, leftPos, topPos, menu.getSlot(menu.getRowCount() * 9));
        if (art.draw(graphics, leftPos, topPos) && !cozyui$reported) {
            cozyui$reported = true;
            LogUtils.getLogger().info("CozyUI Modern drew a {}-row chest", menu.getRowCount());
        }
        ci.cancel();
    }
}
