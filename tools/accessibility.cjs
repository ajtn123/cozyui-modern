// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const {svgWriter} = require('./svg-output.cjs');
const panel = require('./panel.js');

const write = svgWriter('gui/widget/accessibility', 'Generated with tools/accessibility.cjs using the panel generator.');
for (const [state, color, outline] of [['normal', '#858183'], ['highlighted', '#7971c0', '#f5f3ff']]) {
    const {svg} = panel.generate({width: 20, height: 20, color, outline, margin: 0, bottomMargin: 0, radius: 5});
    write(state, svg);
}
