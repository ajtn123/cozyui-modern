// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.logging.LogUtils;
import icyllis.modernui.mc.GradientRectangleRenderState;
import icyllis.modernui.mc.MuiModApi;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

/** One texture-free Modern UI submission for the panel, another for the hovered slot. */
public record ChestPanel(Matrix3x2fc pose, int rows, ScreenRectangle scissorArea,
                         ScreenRectangle bounds) implements GuiElementRenderState {
    private static boolean reported;

    public static boolean supports(Object screen) {
        // Modded subclasses may have their own slot geometry.
        return screen.getClass() == ContainerScreen.class && ((ContainerScreen) screen).getMenu().getRowCount() % 3 == 0;
    }

    public static void draw(GuiGraphicsExtractor graphics, int x, int y, int rows) {
        submit(graphics, x, y, rows, 176, 114 + 18 * rows);
        if (!reported) {
            reported = true;
            LogUtils.getLogger().info("CozyUI Modern drew a {}-row chest", rows);
        }
    }

    public static void highlight(GuiGraphicsExtractor graphics, int x, int y) {
        submit(graphics, x - 2, y - 2, 0, 20, 20);
    }

    private static void submit(GuiGraphicsExtractor g, int x, int y, int rows, int width, int height) {
        var api = MuiModApi.get();
        var clip = api.peekScissorStack(g);
        var pose = new Matrix3x2f(g.pose()).translate(x, y);
        var bounds = GradientRectangleRenderState.getBounds(0, 0, width, height, pose, clip);
        if (bounds != null) api.submitGuiElementRenderState(g, new ChestPanel(pose, rows, clip, bounds));
    }

    @Override public RenderPipeline pipeline() { return RenderPipelines.GUI; }
    @Override public TextureSetup textureSetup() { return TextureSetup.noTexture(); }

    @Override public void buildVertices(VertexConsumer out) {
        if (rows == 0) {
            round(out, 0, 0, 20, 20, 5, 0xff27272d, 0xff17171b);
            round(out, .8f, .8f, 19.2f, 19.2f, 4.2f, 0xffffffff, 0xfff4f4f5);
            round(out, 2, 2, 18, 18, 3.1f, 0xffa8a9ad, 0xffb6b7bb);
            return;
        }
        int height = 114 + rows * 18;
        round(out, 1, 1, 175, height, 8, 0xff17171b, 0xff101014);
        round(out, 2, 2, 174, height - 1, 7, 0xfffafafa, 0xff797a80);
        round(out, 3, 3, 173, height - 3, 6, 0xffc0c1c4, 0xffb7b8bc);
        int inventory = 31 + rows * 18;
        tray(out, 18, rows);
        tray(out, inventory, 3);
        tray(out, inventory + 58, 1);
    }

    private void tray(VertexConsumer out, int top, int count) {
        int y = top - 1;
        round(out, 6, y - 1, 170, y + count * 18 + 1, 4, 0xffd9dade, 0xfff7f7f8);
        for (int row = 0; row < count; row++) {
            int t = y + row * 18;
            for (int col = 0; col < 9; col++) {
                int x = 7 + col * 18;
                boolean dark = ((row + col) & 1) == 0;
                float left = col == 0 ? 3 : 0, right = col == 8 ? 3 : 0;
                panel(out, x, t, x + 18, t + 18, row == 0 ? left : 0, row == 0 ? right : 0,
                        row == count - 1 ? left : 0, row == count - 1 ? right : 0,
                        dark ? 0xff75767b : 0xff86878c, dark ? 0xff85868a : 0xff96979b);
            }
            if (row != 0) quad(out, 7, 169, 7, 169, t, t + .75f, 0xffa1a2a6, 0xffa1a2a6);
        }
    }

    private void round(VertexConsumer out, float l, float t, float r, float b, float radius, int a, int z) {
        panel(out, l, t, r, b, radius, radius, radius, radius, a, z);
    }

    // A central quad and two quarter-circle strips. Straight-sided slots need only one quad.
    private void panel(VertexConsumer out, float l, float t, float r, float b,
                       float tl, float tr, float bl, float br, int a, int z) {
        float top = Math.max(tl, tr), bottom = Math.max(bl, br);
        int u = net.minecraft.util.ARGB.srgbLerp(top / (b - t), a, z);
        int v = net.minecraft.util.ARGB.srgbLerp(bottom / (b - t), z, a);
        quad(out, l, r, l, r, t + top, b - bottom, u, v);
        if (top > 0) arc(out, l, r, t, top, tl, tr, a, u);
        if (bottom > 0) arc(out, l, r, b, -bottom, bl, br, z, v);
    }

    private void arc(VertexConsumer out, float l, float r, float start, float dy,
                     float left, float right, int a, int z) {
        float inset = 1, y = start;
        int color = a;
        for (int i = 1; i <= 8; i++) {
            double angle = i * Math.PI / 16;
            float next = 1 - (float) Math.sin(angle);
            float f = 1 - (float) Math.cos(angle);
            float end = start + f * dy;
            int c = net.minecraft.util.ARGB.srgbLerp(f, a, z);
            float x0 = l + left * inset, x1 = r - right * inset;
            float x2 = l + left * next, x3 = r - right * next;
            if (dy > 0) quad(out, x0, x1, x2, x3, y, end, color, c);
            else quad(out, x2, x3, x0, x1, end, y, c, color);
            inset = next;
            y = end;
            color = c;
        }
    }

    private void quad(VertexConsumer out, float l0, float r0, float l1, float r1,
                      float y0, float y1, int a, int b) {
        out.addVertexWith2DPose(pose, l0, y0).setColor(a);
        out.addVertexWith2DPose(pose, l1, y1).setColor(b);
        out.addVertexWith2DPose(pose, r1, y1).setColor(b);
        out.addVertexWith2DPose(pose, r0, y0).setColor(a);
    }
}
