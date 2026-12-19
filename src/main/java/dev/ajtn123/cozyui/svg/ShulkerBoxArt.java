// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import java.lang.ref.WeakReference;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.DyeColor;
import org.jspecify.annotations.Nullable;

public final class ShulkerBoxArt {
    public static final int NEUTRAL_TINT = 0xffc7c9cc;
    private static final long MAX_PENDING_NANOS = 5_000_000_000L;
    private static @Nullable Pending pending;

    private ShulkerBoxArt() {}

    private record Pending(WeakReference<ClientLevel> level, int sequence, long openedAt, DyeColor color) {}

    public static void clearPending() { pending = null; }

    public static void rememberUse(ClientLevel level, int sequence, @Nullable DyeColor color) {
        pending = color == null ? null : new Pending(new WeakReference<>(level),
                sequence, System.nanoTime(), color);
    }

    public static void acknowledge(ClientLevel level, int sequence) {
        if (pending != null && (pending.level.get() != level || sequence >= pending.sequence)) clearPending();
    }

    /** The vanilla open packet has no box position or dye. Consume the local prediction only once. */
    public static int consumeTint(@Nullable ClientLevel level) {
        var info = pending;
        clearPending();
        if (info == null || level == null || info.level.get() != level || System.nanoTime() - info.openedAt > MAX_PENDING_NANOS) {
            return NEUTRAL_TINT;
        }
        return ARGB.srgbLerp(0.52f, 0xfff3f2f6, ARGB.color(255, info.color.getTextureDiffuseColor()));
    }

    public static void draw(GuiGraphicsExtractor graphics, int x, int y, ShulkerBoxMenu menu, int tint) {
        ContainerArt.drawPlayerInventory(graphics, x, y, menu.getSlot(27));
        UiArt.SHULKER_WORKSTATION.drawTinted(graphics, x, y, tint);
    }
}
