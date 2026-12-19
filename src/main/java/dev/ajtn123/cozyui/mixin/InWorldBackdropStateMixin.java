// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import dev.ajtn123.cozyui.InWorldBackdropState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(GuiGraphicsExtractor.class)
abstract class InWorldBackdropStateMixin implements InWorldBackdropState {
    @Unique private boolean cozyui$sharedBackdrop;

    @Override
    public void cozyui$markSharedBackdrop() {
        cozyui$sharedBackdrop = true;
    }

    @Override
    public boolean cozyui$hasSharedBackdrop() {
        return cozyui$sharedBackdrop;
    }
}
