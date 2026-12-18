// SPDX-License-Identifier: GPL-3.0-only
#version 330

in vec4 vertexColor;
in vec2 point;
flat in ivec2 radii;
out vec4 fragColor;

void main() {
    float coverage = 1.0;
    if (radii.x >= 0) {
        // UV0 is centered at zero, with the shape's bounding box at +/-1.
        // One implicit rounded box also covers ordinary boxes and (with both radii 1) ellipses.
        vec2 p = abs(point);
        vec2 r = vec2(radii) / 32767.0;
        vec2 q = p - (1.0 - r);
        vec2 edge = max(fwidth(point), vec2(0.000001));
        float distancePx = max((p.x - 1.0) / edge.x, (p.y - 1.0) / edge.y);
        if (r.x > 0.0 && r.y > 0.0) {
            vec2 arc = max(q, 0.0) / r;
            // Derivative of length(arc) in pixel units; no derivative in divergent corner branches.
            float slope = length(arc * edge / r);
            if (slope > 0.000001) distancePx = (dot(arc, arc) - 1.0) / (2.0 * slope);
        }
        coverage = clamp(0.5 - distancePx, 0.0, 1.0);
    }
    fragColor = vec4(vertexColor.rgb, vertexColor.a * coverage);
}
