// SPDX-License-Identifier: GPL-3.0-only
#version 330

in vec2 point;
flat in vec4 rimColor;
flat in vec4 centerColor;
flat in vec2 radii;
out vec4 fragColor;

float roundedCoverage(vec2 p, vec2 halfSize, float radius) {
    vec2 q = abs(p) - halfSize + radius;
    float d = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;
    return clamp(0.5 - d / max(fwidth(d), 0.000001), 0.0, 1.0);
}

void main() {
    // The boss-track slot is 182 x 5; the center is inset by one GUI unit on every side.
    vec2 halfSize = vec2(91.0, 2.5);
    vec2 local = point * halfSize;
    float outer = roundedCoverage(local, halfSize, radii.x);
    float inner = min(outer, roundedCoverage(local, halfSize - 1.0, radii.y));
    // Disjoint area contributions. Only the game backdrop is blended with these pixels,
    // never the rim through the center. Convert to straight alpha for the GUI blend state.
    float rimAlpha = (outer - inner) * rimColor.a;
    float centerAlpha = inner * centerColor.a;
    float alpha = rimAlpha + centerAlpha;
    vec3 rgb = (rimColor.rgb * rimAlpha + centerColor.rgb * centerAlpha) / max(alpha, 0.000001);
    fragColor = vec4(rgb, alpha);
}
