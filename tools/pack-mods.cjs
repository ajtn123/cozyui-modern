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
