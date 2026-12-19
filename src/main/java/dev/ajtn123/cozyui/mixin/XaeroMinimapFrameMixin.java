// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import dev.ajtn123.cozyui.svg.MinimapFrameArt;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Pseudo
@Mixin(targets = "xaero.common.minimap.render.MinimapRenderer", remap = false)
abstract class XaeroMinimapFrameMixin {
    @ModifyArg(method = "renderMinimap", at = @At(value = "INVOKE", target =
            "Lxaero/lib/client/graphics/util/TextureUtils;getView(Lnet/minecraft/resources/Identifier;)Lcom/mojang/blaze3d/textures/GpuTextureView;"),
            index = 0, require = 0, allow = 1)
    private Identifier cozyui$frame(Identifier original) {
        return MinimapFrameArt.texture(original);
    }
}
