// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import static dev.ajtn123.cozyui.svg.Svg.*;

import com.mojang.blaze3d.platform.NativeImage;
import icyllis.modernui.graphics.BlendMode;
import icyllis.modernui.graphics.Canvas;
import icyllis.modernui.graphics.Paint;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import net.minecraft.util.ARGB;

/** A reload-scoped picture. Prepare at layout/scale changes, draw the prepared picture repeatedly. */
public final class SvgPicture {
    private final Svg svg;
    private final boolean fixedInsets;
    private final long animationStart;
    private final LinkedHashMap<Size, Prepared> sizes = new LinkedHashMap<>(8, .75f, true);
    private Size lastSize;
    private Prepared last;

    SvgPicture(Svg svg, long animationStart) { this(svg, false, animationStart); }

    private SvgPicture(Svg svg, boolean fixedInsets, long animationStart) {
        this.svg = svg;
        this.fixedInsets = fixedInsets;
        this.animationStart = animationStart;
    }

    /** A resizable card template keeps each rounded rectangle's insets and radius, not its width and height. */
    SvgPicture asInsetPanel() {
        if (svg.translation() != null || svg.shapes().isEmpty() || svg.shapes().size() > 16) {
            throw SvgParser.invalid("A card needs 1–16 rectangles without translation animation");
        }
        for (Shape shape : svg.shapes()) {
            if (!(shape instanceof Rect r) || r.x() < svg.x() || r.y() < svg.y()
                    || r.x() + r.width() > svg.x() + svg.width() || r.y() + r.height() > svg.y() + svg.height()) {
                throw SvgParser.invalid("A card needs rectangles entirely inside its viewBox");
            }
        }
        return new SvgPicture(svg, true, animationStart);
    }

    /** Write a static, pixel-aligned atlas for a renderer that owns its mesh and expects fixed UVs. */
    void writeRectAtlas(NativeImage image) {
        int width = image.getWidth(), height = image.getHeight();
        if (svg.x() != 0 || svg.y() != 0 || svg.width() != width || svg.height() != height
                || svg.animation() != null || svg.translation() != null || svg.shapes().isEmpty()) {
            throw SvgParser.invalid("An atlas needs its exact viewBox and static rectangles");
        }
        for (Shape shape : svg.shapes()) {
            if (!(shape instanceof Rect r) || r.radius() != 0 || r.x() < 0 || r.y() < 0
                    || r.x() + r.width() > width || r.y() + r.height() > height
                    || (int) r.x() != r.x() || (int) r.y() != r.y()
                    || (int) r.width() != r.width() || (int) r.height() != r.height()) {
                throw SvgParser.invalid("An atlas needs pixel-aligned rectangles inside its viewBox");
            }
            image.fillRect((int) r.x(), (int) r.y(), (int) r.width(), (int) r.height(), r.color());
        }
    }

    public synchronized Prepared prepare(int width, int height, int guiScale) {
        return prepare(new Size(width, height, guiScale, false));
    }

    synchronized Prepared prepareBossTrack(int guiScale) {
        return prepare(new Size(182, 5, guiScale, true));
    }

    private Prepared prepare(Size size) {
        if (size.width <= 0 || size.height <= 0 || size.guiScale <= 0) throw new IllegalArgumentException("nonpositive SVG draw size/scale");
        if (size.equals(lastSize)) return last;
        Prepared prepared = sizes.computeIfAbsent(size, this::compile);
        // Several inset panels with distinct text widths can be visible in the same frame.
        if (sizes.size() > (fixedInsets ? 32 : 8)) sizes.pollFirstEntry();
        lastSize = size;
        return last = prepared;
    }

    private record Size(int width, int height, int guiScale, boolean bossTrack) {}

    private Prepared compileBossTrack(Size size) {
        if (svg.width() != size.width || svg.height() != size.height || svg.animation() != null || svg.translation() != null || svg.shapes().size() != 2
                || !(svg.shapes().get(0) instanceof Rect rim) || !(svg.shapes().get(1) instanceof Rect center)
                || rim.x() != svg.x() || rim.y() != svg.y() || rim.width() != size.width || rim.height() != size.height
                || center.x() != svg.x() + 1 || center.y() != svg.y() + 1
                || center.width() != size.width - 2 || center.height() != size.height - 2) {
            throw SvgParser.invalid("The boss track needs a full-size rectangle and a one-unit inset rectangle");
        }
        var gui = new ArrayList<Vertex>(4);
        float hw = size.width / 2f, hh = size.height / 2f;
        quad(gui, hw, hh, hw, hh, 0, 0, 1, 0, size.guiScale, rim.color());
        var inset = new InsetTrack(center.color(), (int) Math.round(rim.radius() * 1024), (int) Math.round(center.radius() * 1024));
        return new Prepared(new CanvasOp[0], gui.toArray(Vertex[]::new), size.width, size.height, null, null, 0, Span.EMPTY, Span.EMPTY, inset);
    }

    private Prepared compile(Size size) {
        if (size.bossTrack) return compileBossTrack(size);
        // The viewBox origin maps to the slot origin at 1 SVG unit per GUI unit.
        // The destination size determines clipping, not the scale of the artwork.
        double dx = -svg.x(), dy = -svg.y();
        var canvas = new ArrayList<CanvasOp>();
        var gui = new ArrayList<Vertex>();
        var animation = svg.animation();
        var motion = svg.translation();
        int from = animation != null ? animation.from() : motion != null ? motion.from() : -1;
        int to = animation != null ? animation.to() : motion != null ? motion.to() : -1;
        int canvasFrom = 0, canvasTo = 0, guiFrom = 0, guiTo = 0;
        for (int i = 0; i < svg.shapes().size(); i++) {
            Shape shape = svg.shapes().get(i);
            if (i == from) {
                canvasFrom = canvas.size();
                guiFrom = gui.size();
            }
            // Animated fills keep authored coverage/alpha. Their RGB comes from the shared clock at draw time.
            int color = animation != null && animation.contains(i) ? shape.color() | 0xffffff : shape.color();
            switch (shape) {
                case Rect r -> {
                    float x = (float) (r.x() + dx), y = (float) (r.y() + dy);
                    double dw = r.width(), dh = r.height();
                    if (fixedInsets) {
                        dw += size.width - svg.width();
                        dh += size.height - svg.height();
                        if (dw <= 0 || dh <= 0 || 2 * r.radius() > Math.min(dw, dh)) {
                            throw SvgParser.invalid("Card rectangles do not fit the draw size");
                        }
                    }
                    float w = (float) dw, h = (float) dh, rx = (float) r.radius();
                    canvas.add(new Box(x, y, w, h, rx, rx, false, color));
                    quad(gui, x + w / 2, y + h / 2, w / 2, h / 2, rx, rx, 1, 0, size.guiScale, color);
                }
                case Ellipse e -> {
                    float x = (float) (e.x() + dx), y = (float) (e.y() + dy);
                    float rx = (float) e.rx(), ry = (float) e.ry();
                    canvas.add(new Box(x - rx, y - ry, rx * 2, ry * 2, rx, ry, true, color));
                    quad(gui, x, y, rx, ry, rx, ry, 1, 0, size.guiScale, color);
                }
                case Line l -> {
                    float x = (float) (l.from().x() + dx), y = (float) (l.from().y() + dy);
                    float ex = (float) (l.to().x() + dx), ey = (float) (l.to().y() + dy);
                    float length = (float) Math.hypot(ex - x, ey - y), width = (float) l.width();
                    if (length == 0 || width == 0) continue;
                    canvas.add(new Stroke(x, y, ex, ey, width, l.color()));
                    quad(gui, (x + ex) / 2, (y + ey) / 2, length / 2, width / 2, 0, 0,
                            (ex - x) / length, (ey - y) / length, size.guiScale, l.color());
                }
                case Path p -> {
                    var mesh = SvgMesh.build(p, dx, dy, size.guiScale);
                    float[] xy = mesh.xy();
                    int[] coverage = new int[xy.length / 2];
                    Arrays.fill(coverage, 0, mesh.opaqueVertices(), 0xffffffff);
                    canvas.add(new Triangles(FloatBuffer.wrap(xy).asReadOnlyBuffer(), IntBuffer.wrap(coverage).asReadOnlyBuffer(),
                            ShortBuffer.wrap(mesh.indices()).asReadOnlyBuffer(), color));
                    Vertex[] points = new Vertex[coverage.length];
                    for (int j = 0; j < points.length; j++) {
                        int vertexColor = j < mesh.opaqueVertices() ? color : color & 0xffffff;
                        points[j] = new Vertex(xy[2 * j], xy[2 * j + 1], 0, 0, -1, -1, vertexColor);
                    }
                    short[] indices = mesh.indices();
                    int fringeStart = (mesh.opaqueVertices() - 2) * 3;
                    for (int j = 0; j < fringeStart; j += 3) {
                        gui.add(points[indices[j]]);
                        gui.add(points[indices[j + 1]]);
                        gui.add(points[indices[j + 2]]);
                        gui.add(points[indices[j + 2]]); // Minecraft GUI batches quads; second triangle is degenerate.
                    }
                    for (int j = fringeStart; j < indices.length; j += 6) {
                        gui.add(points[indices[j]]);
                        gui.add(points[indices[j + 1]]);
                        gui.add(points[indices[j + 2]]);
                        gui.add(points[indices[j + 5]]);
                    }
                }
            }
            if (i + 1 == to) {
                canvasTo = canvas.size();
                guiTo = gui.size();
            }
            if (gui.size() > 65536) throw SvgParser.invalid("SVG exceeds prepared vertex budget");
        }
        return new Prepared(canvas.toArray(CanvasOp[]::new), gui.toArray(Vertex[]::new), size.width, size.height,
                animation == null ? null : animation.timing(), motion == null ? null : motion.timing(), animationStart,
                new Span(canvasFrom, canvasTo), new Span(guiFrom, guiTo), null);
    }

    private static void quad(ArrayList<Vertex> out, float cx, float cy, float hw, float hh, float rx, float ry,
                             float cos, float sin, int scale, int color) {
        if (!(hw > 0 && hh > 0)) return;
        float x = hw + 1f / scale, y = hh + 1f / scale;
        int u = Math.round(rx / hw * 32767), v = Math.round(ry / hh * 32767);
        corner(out, cx, cy, -x, -y, -x / hw, -y / hh, cos, sin, u, v, color);
        corner(out, cx, cy, -x, y, -x / hw, y / hh, cos, sin, u, v, color);
        corner(out, cx, cy, x, y, x / hw, y / hh, cos, sin, u, v, color);
        corner(out, cx, cy, x, -y, x / hw, -y / hh, cos, sin, u, v, color);
    }

    private static void corner(ArrayList<Vertex> out, float cx, float cy, float x, float y, float u, float v,
                               float cos, float sin, int rx, int ry, int color) {
        out.add(new Vertex(cx + x * cos - y * sin, cy + x * sin + y * cos, u, v, rx, ry, color));
    }

    record Vertex(float x, float y, float u, float v, int rx, int ry, int color) {}
    record InsetTrack(int centerColor, int outerRadius, int innerRadius) {}

    record Span(int from, int to) {
        static final Span EMPTY = new Span(0, 0);
        boolean contains(int i) { return i >= from && i < to; }
    }

    public static final class Prepared {
        private final CanvasOp[] canvas;
        final Vertex[] gui;
        final int width, height;
        final boolean insideViewport;
        private final FillAnimation animation;
        private final TranslationAnimation motion;
        private final long animationStart;
        private final Span canvasAnimated;
        final Span guiAnimated;
        final InsetTrack insetTrack;

        private Prepared(CanvasOp[] canvas, Vertex[] gui, int width, int height, FillAnimation animation,
                         TranslationAnimation motion, long animationStart,
                         Span canvasAnimated, Span guiAnimated, InsetTrack insetTrack) {
            this.canvas = canvas;
            this.gui = gui;
            this.width = width;
            this.height = height;
            this.animation = animation;
            this.motion = motion;
            this.animationStart = animationStart;
            this.canvasAnimated = canvasAnimated;
            this.guiAnimated = guiAnimated;
            this.insetTrack = insetTrack;
            this.insideViewport = Arrays.stream(gui).allMatch(v -> v.x >= 0 && v.y >= 0 && v.x <= width && v.y <= height);
        }

        long animationTime() {
            return animation == null && motion == null ? 0 : System.nanoTime() - animationStart;
        }

        Point animatedOffset(long elapsed) {
            return motion == null ? null : motion.offsetAt(elapsed);
        }

        int animatedTint(int tint, long elapsed) {
            if (animation == null) return tint;
            int color = animation.colorAt(elapsed);
            return tint == -1 ? color : ARGB.multiply(tint, color);
        }

        /** Call in the same Canvas as other views/sprites. Clip and apply offsets on that Canvas. */
        public void draw(Canvas target, float x, float y, int tint) {
            int save = target.save();
            Paint paint = Paint.obtain();
            try {
                target.translate(x, y);
                if (!target.clipRect(0, 0, width, height)) return;
                paint.setAntiAlias(true);
                long elapsed = animationTime();
                int animated = animatedTint(tint, elapsed);
                Point offset = animatedOffset(elapsed);
                int moving = 0;
                for (int i = 0; i < canvas.length; i++) {
                    if (offset != null && i == canvasAnimated.from()) {
                        moving = target.save();
                        target.translate((float)offset.x(), (float)offset.y());
                    }
                    CanvasOp op = canvas[i];
                    int modulation = canvasAnimated.contains(i) ? animated : tint;
                    paint.setColor(modulation == -1 ? op.color() : ARGB.multiply(modulation, op.color()));
                    op.draw(target, paint);
                    if (offset != null && i + 1 == canvasAnimated.to()) target.restoreToCount(moving);
                }
            } finally {
                paint.recycle();
                target.restoreToCount(save);
            }
        }
    }

    private interface CanvasOp {
        int color();
        void draw(Canvas canvas, Paint paint);
    }

    private record Box(float x, float y, float w, float h, float rx, float ry, boolean ellipse, int color) implements CanvasOp {
        @Override public void draw(Canvas canvas, Paint paint) {
            if (ellipse) {
                if (rx == ry) canvas.drawCircle(x + rx, y + ry, rx, paint);
                else {
                    int save = canvas.save();
                    canvas.scale(1, ry / rx, x + rx, y + ry);
                    canvas.drawCircle(x + rx, y + ry, rx, paint);
                    canvas.restoreToCount(save);
                }
            } else if (rx == 0) canvas.drawRect(x, y, x + w, y + h, paint);
            else canvas.drawRoundRect(x, y, x + w, y + h, rx, paint);
        }
    }

    private record Stroke(float x, float y, float endX, float endY, float width, int color) implements CanvasOp {
        @Override public void draw(Canvas canvas, Paint paint) { canvas.drawLine(x, y, endX, endY, Paint.Cap.BUTT, width, paint); }
    }

    private record Triangles(FloatBuffer xy, IntBuffer colors, ShortBuffer indices, int color) implements CanvasOp {
        @Override public void draw(Canvas canvas, Paint paint) {
            canvas.drawMesh(Canvas.VertexMode.TRIANGLES, xy, null, colors, indices, BlendMode.MODULATE, paint);
        }
    }
}
