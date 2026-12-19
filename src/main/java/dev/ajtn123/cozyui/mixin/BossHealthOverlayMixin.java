// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossHealthOverlay.class)
abstract class BossHealthOverlayMixin {
    @Inject(method = "extractBar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/world/BossEvent;)V",
            at = @At("HEAD"), cancellable = true)
    private void cozyui$drawBossBar(GuiGraphicsExtractor graphics, int x, int y, BossEvent event, CallbackInfo ci) {
        UiArt.BOSS_TRACK.draw(graphics, x, y);
        int width = Mth.lerpDiscrete(event.getProgress(), 0, 182);
        if (width > 0) {
            var fill = switch (event.getColor()) {
                case PINK -> UiArt.BOSS_PINK;
                case BLUE -> UiArt.BOSS_BLUE;
                case RED -> UiArt.BOSS_RED;
                case GREEN -> UiArt.BOSS_GREEN;
                case YELLOW -> UiArt.BOSS_YELLOW;
                case PURPLE -> UiArt.BOSS_PURPLE;
                case WHITE -> UiArt.BOSS_WHITE;
            };
            fill.draw(graphics, x, y, width);
        }
        var notches = switch (event.getOverlay()) {
            case PROGRESS -> null;
            case NOTCHED_6 -> UiArt.BOSS_NOTCHES_6;
            case NOTCHED_10 -> UiArt.BOSS_NOTCHES_10;
            case NOTCHED_12 -> UiArt.BOSS_NOTCHES_12;
            case NOTCHED_20 -> UiArt.BOSS_NOTCHES_20;
        };
        if (notches != null) notches.draw(graphics, x, y);
        ci.cancel();
    }
}
