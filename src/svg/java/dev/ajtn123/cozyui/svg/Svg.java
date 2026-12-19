// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import java.util.List;

/** Flat painter-ordered commands in viewBox coordinates, shared by the tool and client. */
record Svg(double x, double y, double width, double height, List<Shape> shapes, List<String> comments,
           AnimatedFill animation, AnimatedTranslation translation) {
    /** The contiguous painter-ordered span of shapes that share an animated fill. */
    record AnimatedFill(int from, int to, FillAnimation timing) {
        boolean contains(int index) { return index >= from && index < to; }
    }

    /** Equally spaced sRGB keyframes in a repeating, linear color cycle. */
    record FillAnimation(long durationNanos, List<Integer> colors) {
        int colorAt(long elapsedNanos) {
            int segments = colors.size() - 1;
            double position = Math.floorMod(elapsedNanos, durationNanos) * (double) segments / durationNanos;
            int index = Math.min((int) position, segments - 1);
            int from = colors.get(index), to = colors.get(index + 1);
            double fraction = position - index;
            return 0xff000000 | channel(from, to, 16, fraction) << 16
                    | channel(from, to, 8, fraction) << 8 | channel(from, to, 0, fraction);
        }

        private static int channel(int from, int to, int shift, double fraction) {
            int start = (from >>> shift) & 255, end = (to >>> shift) & 255;
            return (int) Math.round(start + (end - start) * fraction);
        }
    }

    /** A painter-ordered group that moves without changing its paint or geometry. */
    record AnimatedTranslation(int from, int to, TranslationAnimation timing) {}

    record TranslationAnimation(long durationNanos, List<Point> offsets) {
        Point offsetAt(long elapsedNanos) {
            int segments = offsets.size() - 1;
            double position = Math.floorMod(elapsedNanos, durationNanos) * (double) segments / durationNanos;
            int index = Math.min((int) position, segments - 1);
            Point from = offsets.get(index), to = offsets.get(index + 1);
            double fraction = position - index;
            return new Point(from.x() + (to.x() - from.x()) * fraction, from.y() + (to.y() - from.y()) * fraction);
        }
    }

    sealed interface Shape permits Rect, Ellipse, Line, Path {
        int color();
    }

    record Rect(double x, double y, double width, double height, double radius, int color) implements Shape {}
    record Ellipse(double x, double y, double rx, double ry, int color) implements Shape {}
    record Line(Point from, Point to, double width, int color) implements Shape {}
    record Path(Point start, List<Segment> segments, int color) implements Shape {}
    record Point(double x, double y) {
        Point add(double dx, double dy) { return new Point(x + dx, y + dy); }
    }

    // A null control denotes a straight edge.
    record Segment(Point control, Point end) {}
}
