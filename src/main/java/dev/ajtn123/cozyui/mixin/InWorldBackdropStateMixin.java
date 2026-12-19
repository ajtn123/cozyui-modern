// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import dev.ajtn123.cozyui.InWorldBackdropState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(GuiGraphicsExtractor.class)
abstract class InWorldBackdropStateMixin implements InWorldBackdropState {
    @Unique private ScreenRectangle cozyui$sharedBackdrop;

    @Override
    public void cozyui$markSharedBackdrop(int x, int y, int width, int height) {
        cozyui$sharedBackdrop = new ScreenRectangle(x, y, width, height);
    }

    @Override
    public boolean cozyui$containsSharedBackdrop(int x, int y, int width, int height) {
        var backdrop = cozyui$sharedBackdrop;
        return backdrop != null && x >= backdrop.left() && y >= backdrop.top()
                && x + width <= backdrop.right() && y + height <= backdrop.bottom();
    }
}
