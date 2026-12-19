// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

/** Replaces only the default face. The caller still owns the label and all interaction. */
public final class MenuButtonArt {
    private static final int POINTER_INSET = 8;
    private static final float LABEL_GAP = 3f;

    private MenuButtonArt() {}

    public static boolean draw(AbstractButton button, GuiGraphicsExtractor graphics, Identifier sprite,
                               int x, int y, int width, int height, int tint) {
        if (!sprite.getNamespace().equals("minecraft") || width < 10 || height < 10) return false;
        InsetPanelArt face = switch (sprite.getPath()) {
            case "widget/button" -> InsetPanelArt.BUTTON_NORMAL;
            case "widget/button_disabled" -> InsetPanelArt.BUTTON_DISABLED;
            case "widget/button_highlighted" -> InsetPanelArt.BUTTON_HIGHLIGHTED;
            default -> null;
        };
        if (face == null) return false;
        int alpha = tint >>> 24;
        if (alpha == 0) return true;
        if (alpha < 255) {
            // Do not compound the opacity of nested bevel layers during vanilla fades.
            int color = switch (face) {
                case BUTTON_NORMAL -> 0xff77747a;
                case BUTTON_DISABLED -> 0xff353237;
                default -> 0xff7773c8;
            };
            InsetPanelArt.BUTTON_SILHOUETTE.drawTinted(graphics, x, y, width, height, ARGB.multiply(tint, color));
            return true;
        }
        if (face != InsetPanelArt.BUTTON_HIGHLIGHTED) {
            face.drawTinted(graphics, x, y, width, height, tint);
            return true;
        }

        // Both highlight assets are sampled against the same reload clock.
        if (!InsetPanelArt.BUTTON_FOCUS_RIM.drawTinted(graphics, x, y, width, height, tint)) return true;
        if (face.drawTinted(graphics, x, y, width, height, tint)) {
            drawPointers(button, graphics, x, y, width, height, tint);
        }
        return true;
    }

    private static void drawPointers(AbstractButton button, GuiGraphicsExtractor graphics, int x, int y,
                                     int width, int height, int tint) {
        // Only opt in known, centered text-only layouts; icon buttons and custom compositions keep the rim.
        var pointer = UiArt.BUTTON_FOCUS_POINTER;
        if (height < 16 || width < 2 * (POINTER_INSET + pointer.width())
                || !(button instanceof Button.Plain || button.getClass() == CycleButton.class)) return;
        int labelWidth = Minecraft.getInstance().font.width(button.getMessage());
        // Reserve the entire SVG viewport, so an override cannot move into the label's space.
        if ((width - labelWidth) / 2f < POINTER_INSET + pointer.width() + LABEL_GAP) return;
        float top = y + (height - pointer.height()) / 2f - .5f;
        drawPointer(graphics, x + POINTER_INSET, top, false, tint);
        drawPointer(graphics, x + width - POINTER_INSET, top, true, tint);
    }

    private static void drawPointer(GuiGraphicsExtractor graphics, int edge, float top, boolean mirror, int tint) {
        var pose = graphics.pose();
        pose.pushMatrix();
        try {
            pose.translate(edge, top);
            if (mirror) pose.scale(-1, 1);
            UiArt.BUTTON_FOCUS_POINTER.drawTinted(graphics, 0, 0, tint);
        } finally {
            pose.popMatrix();
        }
    }
}
