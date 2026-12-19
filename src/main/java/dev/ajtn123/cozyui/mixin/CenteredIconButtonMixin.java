// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import dev.ajtn123.cozyui.svg.ButtonArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpriteIconButton.CenteredIcon.class)
abstract class CenteredIconButtonMixin {
    @Unique private static final Identifier cozyui$accessibilityIcon = Identifier.withDefaultNamespace("icon/accessibility");

    @Inject(method = "extractContents", at = @At("HEAD"), cancellable = true)
    private void cozyui$drawAccessibility(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        var button = (SpriteIconButton.CenteredIcon) (Object) this;
        var art = ButtonArt.ACCESSIBILITY;
        if (!button.isActive() || !art.fits(button.getWidth(), button.getHeight())) return;
        boolean highlighted = button.isHoveredOrFocused();
        var sprites = ((SpriteIconButtonAccessor) button).cozyui$getIconSprites();
        if (!cozyui$accessibilityIcon.equals(sprites.get(true, highlighted))) return;
        art.draw(graphics, button.getX(), button.getY(), highlighted, ARGB.white(button.getAlpha()));
        ci.cancel();
    }
}
