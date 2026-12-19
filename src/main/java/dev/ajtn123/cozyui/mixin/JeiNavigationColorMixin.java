// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "mezz.jei.common.gui.JeiGuiColors", remap = false)
abstract class JeiNavigationColorMixin {
    @Inject(method = "getColor(Lmezz/jei/common/gui/JeiGuiColors$GuiColor;)I", at = @At("HEAD"), cancellable = true, require = 0)
    private static void cozyui$clearNavigationBackground(@Coerce Enum<?> color, CallbackInfoReturnable<Integer> cir) {
        // Only the category title and pagination bars use this color in the pinned JEI build.
        if (color.name().equals("PAGE_NAVIGATION_BACKGROUND")) cir.setReturnValue(0);
    }
}
