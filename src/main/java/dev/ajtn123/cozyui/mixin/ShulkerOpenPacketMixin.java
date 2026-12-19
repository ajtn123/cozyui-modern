// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import dev.ajtn123.cozyui.svg.ShulkerBoxArt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockChangedAckPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
abstract class ShulkerOpenPacketMixin {
    @Shadow private ClientLevel level;

    @Inject(method = "handleBlockChangedAck", at = @At("TAIL"))
    private void cozyui$finishUse(ClientboundBlockChangedAckPacket packet, CallbackInfo ci) {
        // Vanilla sends the opened menu before acknowledging its block interaction.
        ShulkerBoxArt.acknowledge(this.level, packet.sequence());
    }

    @Inject(method = "handleOpenScreen", at = @At("TAIL"))
    private void cozyui$finishOpen(ClientboundOpenScreenPacket packet, CallbackInfo ci) {
        ShulkerBoxArt.clearPending();
    }
}
