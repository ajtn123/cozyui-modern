// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.ajtn123.cozyui.svg.ShulkerBoxArt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
abstract class ShulkerUseMixin {
    @Inject(method = "useItemOn", at = @At("HEAD"))
    private void cozyui$newBlockUse(LocalPlayer player, InteractionHand hand, BlockHitResult hit,
                                    CallbackInfoReturnable<InteractionResult> cir) {
        ShulkerBoxArt.clearPending();
    }

    @WrapOperation(method = "performUseItemOn", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/level/block/state/BlockState;useWithoutItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;"))
    private InteractionResult cozyui$rememberShulker(BlockState state, Level level, Player player, BlockHitResult hit,
                                                     Operation<InteractionResult> original) {
        var result = original.call(state, level, player, hit);
        if (result.consumesAction() && level instanceof ClientLevel clientLevel && state.getBlock() instanceof ShulkerBoxBlock box) {
            int sequence = ((ShulkerPredictionAccessor) clientLevel).cozyui$blockPredictions().currentSequence();
            ShulkerBoxArt.rememberUse(clientLevel, sequence, box.getColor());
        }
        return result;
    }
}
