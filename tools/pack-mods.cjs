// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const {svg, svgWriter} = require('./svg-output.cjs');
const panel = require('./panel.js');
const write = svgWriter('compat', 'Generated with tools/pack-mods.cjs.');

// A hollow satin rim, split into two hole-free contours. AppleSkin overlays this on live food icons.
function foodRing(name, fill) {
    write(`appleskin/${name}`, svg(9, 9,
        `  <path fill="${fill}" d="M 1 4.5 V 3 Q 1 1 3 1 H 6 Q 8 1 8 3 V 4.5 H 7 V 3 Q 7 2 6 2 H 3 Q 2 2 2 3 V 4.5 Z"/>`,
        `  <path fill="${fill}" d="M 8 4.5 V 6 Q 8 8 6 8 H 3 Q 1 8 1 6 V 4.5 H 2 V 6 Q 2 7 3 7 H 6 Q 7 7 7 6 V 4.5 Z"/>`));
}
foodRing('saturation', '#f8cb70');
foodRing('tooltip_hunger', '#eee7f0');
write('appleskin/exhaustion', svg(81, 9,
    '  <rect x="0" y="0" width="81" height="9" rx="2" fill="#25212a" fill-opacity="0.65"/>'));

// Jade controls opacity and draws the frame separately; overlapping shapes would compound its alpha.
for (const [theme, face] of [['dark', '#2c2737'], ['waila', '#373840'], ['create', '#483929']]) {
    write(`jade/${theme}`, svg(100, 100, `  <rect width="100" height="100" rx="4" fill="${face}"/>`));
}

// JEI keeps its native dark recipe titles; use a light face for recipe panels.
write('jei/recipe_panel', panel.generate({width: 64, height: 64, margin: 0, radius: 5, border: .85, ledge: 1.5,
    outline: '#3b3643', rimColor: '#f3edf6', ledgeColor: '#938b9e', color: '#d5cedb'}).svg);
write('jei/list_panel', panel.generate({width: 64, height: 64, margin: 0, radius: 4, border: .75, ledge: 0,
    outline: '#292633', rimColor: '#777183', color: '#514b5b'}).svg);
write('jei/slot', panel.generate({width: 18, height: 18, margin: 0, radius: 3.5, border: .75, ledge: 0,
    outline: '#504859', rimColor: '#aaa1b3', color: '#837b8e'}).svg);
for (const [name, rimColor, color] of [
    ['pressed', '#aca2eb', '#5b527b'], ['pressed_highlighted', '#dbd3ff', '#7469a5'],
]) {
    write(`jei/${name}`, panel.generate({width: 20, height: 20, margin: 0, radius: 4, border: .8, ledge: 0,
        outline: '#272333', rimColor, color}).svg);
}

// JEI places the tabs 21 units above the recipe panel. Leave the last three units transparent
// so the panel rim stays in front of the tabs without moving the icons or hitboxes.
function topTab(rim, face) {
    return svg(24, 24,
        '  <path fill="#3b3643" d="M 0 21 V 5 Q 0 0 5 0 H 19 Q 24 0 24 5 V 21 Z"/>',
        `  <path fill="${rim}" d="M .85 21 V 5 Q .85 .85 5 .85 H 19 Q 23.15 .85 23.15 5 V 21 Z"/>`,
        `  <path fill="${face}" d="M 2 21 V 5 Q 2 2 5 2 H 19 Q 22 2 22 5 V 21 Z"/>`);
}
write('jei/tab_selected', topTab('#f3edf6', '#d5cedb'));
write('jei/tab_unselected', topTab('#c6bbd0', '#aaa0b4'));

// Xaero's dedicated frame atlas: four-texel rails and matching corners for the square map,
// plus radial profiles for the round map. Xaero still builds/samples the actual frame mesh.
const frame = [];
const framePaint = ([color, opacity]) => `fill="${color}"${opacity < 1 ? ` fill-opacity="${opacity}"` : ''}`;
const frameRect = (x, y, w, h, paint) => {
    if (paint) frame.push(`  <rect x="${x}" y="${y}" width="${w}" height="${h}" ${framePaint(paint)}/>`);
};
const rim = [['#26222d'], ['#bfb2d2'], ['#685a7c'], ['#342b41']];
const lowerRim = [rim[0], ['#80728f'], ['#554966'], rim[3]];
const styles = [rim, Array(4).fill(['#d5c8ee', .302]), [null, null, null, ['#d5c8ee', .502]]];

// Each corner band meets the two straight rails along the edge of a 16-unit tile.
// Split the quarter circle in half so the horizontal and vertical bevel colors meet at 45°.
function cornerBand(x, y, flipX, flipY, radius, depth, horizontal, paint) {
    if (!paint) return;
    const p = (u, v) => {
        if (horizontal) [u, v] = [v, u];
        return `${+(x + (flipX ? 16 - u : u)).toFixed(4)} ${+(y + (flipY ? 16 - v : v)).toFixed(4)}`;
    };
    const arc = inset => {
        const r = radius - inset;
        const diagonal = radius - r * Math.SQRT1_2;
        return { tangent: p(inset, radius), control: p(inset, radius - r * Math.tan(Math.PI / 8)), end: p(diagonal, diagonal) };
    };
    const outer = arc(depth), inner = arc(depth + 1);
    frame.push(`  <path ${framePaint(paint)} d="M ${p(depth, 16)} L ${outer.tangent} Q ${outer.control} ${outer.end} L ${inner.end} Q ${inner.control} ${inner.tangent} L ${p(depth + 1, 16)} Z"/>`);
}

for (const [style, profile] of styles.entries()) {
    const bottom = style === 0 ? lowerRim : profile;
    for (let d = 0; d < 4; d++) {
        frameRect(0, style * 32 + d, 226, 1, profile[d]);
        frameRect(0, style * 32 + 31 - d, 226, 1, bottom[d]);
        for (const offset of [0, 32]) {
            frameRect(style * 64 + offset + d, 97, 1, 113, profile[d]);
            frameRect(style * 64 + offset + 31 - d, 97, 1, 113, bottom[d]);
        }
        frameRect(0, 210 + 4 * style + d, 256, 1, profile[d]);
    }
    for (let corner = 0; corner < 4; corner++) {
        const x = 192 + style * 16, y = 97 + corner * 16;
        const flipX = corner % 2 === 1, flipY = corner >= 2;
        const radius = style === 2 ? 6 : 8;
        for (let d = 0; d < 4; d++) {
            cornerBand(x, y, flipX, flipY, radius, d, true, (flipY ? bottom : profile)[d]);
            cornerBand(x, y, flipX, flipY, radius, d, false, (flipX ? bottom : profile)[d]);
        }
    }
}
write('xaero/minimap_frame', svg(256, 256, ...frame));
