// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const {svgWriter} = require('./svg-output.cjs');
const panel = require('./panel.js');

const write = svgWriter('', 'Generated with tools/effects.cjs using the panel generator.');
const palettes = {
    normal: {color: '#332e2c', outline: '#171413', rimColor: '#625954', ledgeColor: '#231e1c'},
    ambient: {color: '#3c3457', outline: '#1b1629', rimColor: '#9180c8', ledgeColor: '#2a223e'},
};

function badge(name, size, options) {
    write(name, panel.generate({width: size, height: size, margin: 0, radius: 5, border: 0.75, ledge: 1.5, ...options}).svg);
}

// Inventory cards are templates: the runtime changes each rectangle's width, not its insets or radius.
badge('gui/container/inventory/effect_background', 32, palettes.normal);
badge('gui/container/inventory/effect_background_ambient', 32, palettes.ambient);
badge('hud/effects/normal', 24, palettes.normal);
badge('hud/effects/ambient', 24, palettes.ambient);
