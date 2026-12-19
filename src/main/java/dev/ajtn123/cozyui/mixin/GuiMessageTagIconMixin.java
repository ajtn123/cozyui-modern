// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import dev.ajtn123.cozyui.svg.TablerGlyph;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiMessageTag.Icon.class)
abstract class GuiMessageTagIconMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void cozyui$drawModifiedTag(GuiGraphicsExtractor graphics, int x, int y, CallbackInfo ci) {
        if ((Object) this != GuiMessageTag.Icon.CHAT_MODIFIED) return;
        if (UiArt.CHAT_MODIFIED.draw(graphics, x, y)) {
            TablerGlyph.QUESTION_MARK.drawCentered(graphics, x + 4.5f, y + 4.5f, TablerGlyph.Size.BADGE, 0xffe1e1e6, false);
        }
        ci.cancel();
    }
}
