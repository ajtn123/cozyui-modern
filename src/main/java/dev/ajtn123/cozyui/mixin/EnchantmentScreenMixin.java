// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.ContainerArt;
import dev.ajtn123.cozyui.svg.ContainerSpriteArt;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(EnchantmentScreen.class)
abstract class EnchantmentScreenMixin {
    @Unique private static final Identifier cozyui$texture = Identifier.withDefaultNamespace("textures/gui/container/enchanting_table.png");

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$enchantingPanel(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                           int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        if (width != 176 || height != 166 || !cozyui$texture.equals(texture)) return true;
        var screen = (EnchantmentScreen) (Object) this;
        ContainerArt.drawPlayerInventory(graphics, x, y, screen.getMenu().getSlot(2));
        UiArt.ENCHANTING_WORKSTATION.draw(graphics, x, y);
        return false;
    }

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$enchantingChoice(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                            int x, int y, int width, int height) {
        if (!cozyui$standardSize() || !sprite.getNamespace().equals("minecraft")) return true;
        if (width == 16 && height == 16) return !ContainerSpriteArt.drawEnchantingTier(graphics, sprite, x, y, width, height);
        if (width != 108 || height != 19) return true;
        UiArt art = switch (sprite.getPath()) {
            case "container/enchanting_table/enchantment_slot" -> UiArt.ENCHANTING_CHOICE;
            case "container/enchanting_table/enchantment_slot_disabled" -> UiArt.ENCHANTING_CHOICE_DISABLED;
            case "container/enchanting_table/enchantment_slot_highlighted" -> UiArt.ENCHANTING_CHOICE_HIGHLIGHTED;
            default -> null;
        };
        if (art == null) return true;
        art.draw(graphics, x, y);
        return false;
    }

    // Retain vanilla wording and state, but keep the runes and costs readable on the darker faces.
    @ModifyArg(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;textWithWordWrap(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/FormattedText;IIIIZ)V"), index = 5)
    private int cozyui$runeTint(int color) {
        if (!cozyui$standardSize()) return color;
        return switch (color) {
            case 0xff685e4a -> 0xffe3ede8;
            case 0xff342f25 -> 0xffb4a8b3;
            case 0xffffff80 -> 0xfff6ffda;
            default -> color;
        };
    }

    @ModifyArg(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)V"), index = 4)
    private int cozyui$costTint(int color) {
        if (!cozyui$standardSize()) return color;
        return switch (color) {
            case 0xff80ff20 -> 0xffc5f29b;
            case 0xff407f10 -> 0xffa2ae91;
            default -> color;
        };
    }

    @Unique
    private boolean cozyui$standardSize() {
        var screen = (EnchantmentScreen) (Object) this;
        return screen.getImageWidth() == 176 && screen.getImageHeight() == 166;
    }
}
