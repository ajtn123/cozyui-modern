// SPDX-License-Identifier: GPL-3.0-only
#version 330
#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;

out vec2 point;
flat out vec4 rimColor;
flat out vec4 centerColor;
flat out vec2 radii;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    point = UV0;
    rimColor = Color;
    centerColor = vec4(UV1.y & 255, (UV1.x >> 8) & 255, UV1.x & 255, (UV1.y >> 8) & 255) / 255.0;
    radii = vec2(UV2) / 1024.0;
}
