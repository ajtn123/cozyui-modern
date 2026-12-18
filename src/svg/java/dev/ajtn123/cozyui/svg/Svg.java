// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import java.util.List;

/** Flat painter-ordered commands in viewBox coordinates, shared by the tool and client. */
record Svg(double x, double y, double width, double height, List<Shape> shapes, List<String> comments) {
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
