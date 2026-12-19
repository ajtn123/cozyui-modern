// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import java.awt.Color;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;

/** Rasterizes static vector art once for a renderer that requires a texture with fixed atlas UVs. */
final class SvgAtlas {
    private static final int SAMPLES = 2;

    private SvgAtlas() {}

    record Raster(int width, int height, int[] argb) {}

    static Raster rasterize(Svg svg, int viewWidth, int viewHeight, int rasterScale) {
        if (svg.x() != 0 || svg.y() != 0 || svg.width() != viewWidth || svg.height() != viewHeight
                || svg.animation() != null || svg.translation() != null || svg.shapes().isEmpty()) {
            throw SvgParser.invalid("An atlas needs its exact viewBox and static shapes");
        }
        int width = viewWidth * rasterScale, height = viewHeight * rasterScale;
        // Supersample the completed image, so adjacent bevel bands share edges without alpha seams.
        var buffer = new BufferedImage(width * SAMPLES, height * SAMPLES, BufferedImage.TYPE_INT_ARGB);
        var graphics = buffer.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            graphics.scale(rasterScale * SAMPLES, rasterScale * SAMPLES);
            for (var source : svg.shapes()) {
                var shape = geometry(source);
                var bounds = shape.getBounds2D();
                if (bounds.getMinX() < 0 || bounds.getMinY() < 0 || bounds.getMaxX() > svg.width() || bounds.getMaxY() > svg.height()) {
                    throw SvgParser.invalid("Atlas shapes must stay inside their viewBox");
                }
                graphics.setColor(new Color(source.color(), true));
                graphics.fill(shape);
            }
        } finally {
            graphics.dispose();
        }
        int[] pixels = ((DataBufferInt) buffer.getRaster().getDataBuffer()).getData();
        int[] argb = new int[width * height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                argb[y * width + x] = average(pixels, width * SAMPLES, x * SAMPLES, y * SAMPLES);
            }
        }
        return new Raster(width, height, argb);
    }

    private static Shape geometry(Svg.Shape source) {
        if (source instanceof Svg.Rect r && r.radius() == 0) {
            return new Rectangle2D.Double(r.x(), r.y(), r.width(), r.height());
        }
        if (source instanceof Svg.Path path) {
            var outline = new Path2D.Double();
            outline.moveTo(path.start().x(), path.start().y());
            for (var segment : path.segments()) {
                var end = segment.end();
                var control = segment.control();
                if (control == null) outline.lineTo(end.x(), end.y());
                else outline.quadTo(control.x(), control.y(), end.x(), end.y());
            }
            outline.closePath();
            return outline;
        }
        throw SvgParser.invalid("Atlas geometry must use plain rectangles or closed paths");
    }

    private static int average(int[] pixels, int stride, int x, int y) {
        int alpha = 0, red = 0, green = 0, blue = 0;
        for (int j = 0; j < SAMPLES; j++) {
            for (int i = 0; i < SAMPLES; i++) {
                int color = pixels[(y + j) * stride + x + i];
                int a = color >>> 24;
                alpha += a;
                red += (color >>> 16 & 255) * a;
                green += (color >>> 8 & 255) * a;
                blue += (color & 255) * a;
            }
        }
        int count = SAMPLES * SAMPLES;
        if (alpha == 0) return 0;
        return ((alpha + count / 2) / count) << 24 | ((red + alpha / 2) / alpha) << 16
                | ((green + alpha / 2) / alpha) << 8 | (blue + alpha / 2) / alpha;
    }
}
