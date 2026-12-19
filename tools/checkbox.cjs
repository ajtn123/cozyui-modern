// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const {svgWriter} = require('./svg-output.cjs');
const panel = require('./panel.js');

const write = svgWriter('gui/widget/checkbox', 'Generated with tools/checkbox.cjs using the panel generator; no ledge.');
const states = [
    ['normal', '#2d292b', '#817b7e', '#615b5e'],
    ['highlighted', '#7971c0', '#b9bbfb', '#9996e5'],
    ['selected', '#20351e', '#67ce50', '#478e38'],
];
for (const [state, color, outline, rimColor] of states) {
    const {svg} = panel.generate({width: 17, height: 17, color, outline, rimColor,
        margin: 1, bottomMargin: 1, radius: 3.5, border: 0.45, ledge: 0});
    write(state, svg);
}
