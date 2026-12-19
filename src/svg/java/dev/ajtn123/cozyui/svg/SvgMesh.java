// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import static dev.ajtn123.cozyui.svg.Svg.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Adaptive curve flattening and ear clipping for a single, simple filled contour. */
final class SvgMesh {
    private static final int MAX_POINTS = 512;
    private static final double EPS = 1e-9;
    private static final double EPS_SQUARED = EPS * EPS;
    record Mesh(float[] xy, short[] indices, int opaqueVertices) {}

    static void validate(Path path) {
        List<Point> contour = flatten(path, 1, 0, 0, 0.02);
        for (int i = 0; i < contour.size(); i++) {
            Point a = contour.get(i), b = contour.get((i + 1) % contour.size());
            for (int j = i + 2; j < contour.size(); j++) {
                if (i == 0 && j == contour.size() - 1) continue;
                Point c = contour.get(j), d = contour.get((j + 1) % contour.size());
                if (intersects(a, b, c, d)) throw SvgParser.invalid("path contour crosses or touches itself");
            }
        }
        triangulate(contour, new short[(contour.size() - 2) * 3]);
    }

    static Mesh build(Path path, double dx, double dy, double guiScale) {
        // Flatten in device pixels, then return positions in GUI units. This keeps the
        // error and the coverage ramp independent of GUI scale without scaling the artwork.
        List<Point> contour = flatten(path, guiScale, dx * guiScale, dy * guiScale, 0.2);
        int n = contour.size();
        float[] xy = new float[n * 4];
        short[] triangles = new short[(n - 2) * 3 + n * 6];
        triangulate(contour, triangles);
        for (int i = 0, at = (n - 2) * 3; i < n; i++) {
            int next = (i + 1) % n;
            Point prev = contour.get((i + n - 1) % n), p = contour.get(i), q = contour.get(next);
            Point a = outward(prev, p), b = outward(p, q);
            double denom = 1 + a.x() * b.x() + a.y() * b.y();
            double rx = a.x() + b.x(), ry = a.y() + b.y();
            // Intersect the two one-pixel offsets; cap sharp miters to two pixels.
            double factor = 1 / Math.max(denom, Math.hypot(rx, ry) / 2);
            Point outer = Double.isFinite(factor) ? p.add(rx * factor, ry * factor) : p;
            put(xy, i, p, guiScale);
            put(xy, i + n, outer, guiScale);
            triangles[at++] = (short) i;
            triangles[at++] = (short) (i + n);
            triangles[at++] = (short) (next + n);
            triangles[at++] = (short) i;
            triangles[at++] = (short) (next + n);
            triangles[at++] = (short) next;
        }
        return new Mesh(xy, triangles, n);
    }

    private static Point outward(Point a, Point b) {
        double dx = b.x() - a.x(), dy = b.y() - a.y(), len = Math.hypot(dx, dy);
        return new Point(dy / len, -dx / len);
    }

    private static void put(float[] xy, int i, Point p, double scale) {
        xy[2 * i] = (float) (p.x() / scale);
        xy[2 * i + 1] = (float) (p.y() / scale);
    }

    private static List<Point> flatten(Path path, double scale, double dx, double dy, double tolerance) {
        var points = new ArrayList<Point>();
        Point start = map(path.start(), scale, dx, dy), last = start;
        points.add(start);
        for (Segment segment : path.segments()) {
            Point to = map(segment.end(), scale, dx, dy);
            if (segment.control() == null) add(points, to);
            else {
                Point a = map(segment.control(), scale, dx, dy);
                flattenCurve(points, last, a, to, tolerance, 0);
            }
            last = to;
        }
        if (points.getLast().equals(start) && points.size() > 1) points.removeLast();
        // Drop redundant collinear vertices (but do not silently remove a reversing edge).
        boolean changed;
        do {
            changed = false;
            for (int i = 0; points.size() >= 3 && i < points.size(); i++) {
                int n = points.size();
                var a = points.get((i + n - 1) % n); var b = points.get(i); var c = points.get((i + 1) % n);
                if (distanceSquared(b, a, c) < EPS_SQUARED) {
                    points.remove(i);
                    changed = true;
                    break;
                }
            }
        } while (changed);
        double area = 0;
        for (int i = 1; i + 1 < points.size(); i++) area += cross(points.getFirst(), points.get(i), points.get(i + 1));
        if (points.size() < 3 || Math.abs(area) < EPS) throw SvgParser.invalid("degenerate path contour");
        if (area < 0) Collections.reverse(points);
        return points;
    }

    private static Point map(Point p, double scale, double dx, double dy) {
        return new Point(p.x() * scale + dx, p.y() * scale + dy);
    }

    private static void add(ArrayList<Point> points, Point p) {
        if (!points.getLast().equals(p)) {
            if (points.size() >= MAX_POINTS) throw SvgParser.invalid("path exceeds flattened point budget");
            points.add(p);
        }
    }

    private static void flattenCurve(ArrayList<Point> points, Point start, Point control, Point end,
                                     double tolerance, int depth) {
        if (depth == 12 || distanceSquared(control, start, end) <= tolerance * tolerance) {
            add(points, end);
            return;
        }
        Point u = mid(start, control), v = mid(control, end), split = mid(u, v);
        flattenCurve(points, start, u, split, tolerance, depth + 1);
        flattenCurve(points, split, v, end, tolerance, depth + 1);
    }

    private static Point mid(Point a, Point b) { return new Point((a.x() + b.x()) / 2, (a.y() + b.y()) / 2); }
    private static double cross(Point a, Point b, Point c) {
        return (b.x() - a.x()) * (c.y() - a.y()) - (b.y() - a.y()) * (c.x() - a.x());
    }

    private static double distanceSquared(Point p, Point a, Point b) {
        double dx = b.x() - a.x(), dy = b.y() - a.y(), len2 = dx * dx + dy * dy;
        double t = len2 == 0 ? 0 : Math.clamp(((p.x() - a.x()) * dx + (p.y() - a.y()) * dy) / len2, 0, 1);
        double ex = p.x() - (a.x() + t * dx), ey = p.y() - (a.y() + t * dy);
        return ex * ex + ey * ey;
    }

    private static boolean intersects(Point a, Point b, Point c, Point d) {
        return (cross(a, b, c) * cross(a, b, d) < 0 && cross(c, d, a) * cross(c, d, b) < 0)
                || distanceSquared(a, c, d) < EPS_SQUARED || distanceSquared(b, c, d) < EPS_SQUARED
                || distanceSquared(c, a, b) < EPS_SQUARED || distanceSquared(d, a, b) < EPS_SQUARED;
    }

    private static void triangulate(List<Point> p, short[] out) {
        int n = p.size();
        var remaining = new int[n];
        for (int i = 0; i < n; i++) remaining[i] = i;
        int at = 0;
        while (n > 3) {
            boolean found = false;
            for (int i = 0; i < n; i++) {
                int ai = remaining[(i + n - 1) % n], bi = remaining[i], ci = remaining[(i + 1) % n];
                Point a = p.get(ai), b = p.get(bi), c = p.get(ci);
                if (cross(a, b, c) <= EPS) continue;
                boolean blocked = false;
                for (int j = 0; j < n; j++) {
                    int k = remaining[j];
                    if (k == ai || k == bi || k == ci) continue;
                    Point q = p.get(k);
                    if (cross(a, b, q) >= -EPS && cross(b, c, q) >= -EPS && cross(c, a, q) >= -EPS) {
                        blocked = true;
                        break;
                    }
                }
                if (blocked) continue;
                out[at++] = (short) ai;
                out[at++] = (short) bi;
                out[at++] = (short) ci;
                System.arraycopy(remaining, i + 1, remaining, i, --n - i);
                found = true;
                break;
            }
            if (!found) throw SvgParser.invalid("cannot triangulate path contour");
        }
        for (int i = 0; i < 3; i++) out[at++] = (short) remaining[i];
    }

    private SvgMesh() {}
}
