// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = "net.minecraft.client.gui.screens.inventory.MerchantScreen$TradeOfferButton")
abstract class MerchantOfferButtonMixin extends Button.Plain {
    protected MerchantOfferButtonMixin(Button.Builder builder) {
        super(builder);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        UiArt art = isHoveredOrFocused() ? UiArt.MERCHANT_OFFER_HIGHLIGHTED : UiArt.MERCHANT_OFFER;
        if (Minecraft.getInstance().screen instanceof MerchantScreen screen
                && UiArt.MERCHANT_WORKSTATION.matchesSize(screen.getImageWidth(), screen.getImageHeight())
                && art.matchesSize(getWidth(), getHeight())) {
            // The native button's label is empty; Minecraft draws its items and tooltip separately.
            art.draw(graphics, getX(), getY());
        } else {
            super.extractContents(graphics, mouseX, mouseY, delta);
        }
    }
}
