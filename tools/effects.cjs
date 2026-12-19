// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const panel = require('./panel.js');

const out = path.resolve(__dirname, '../src/svg/assets/assets/cozyui_modern/svg');
const palettes = {
    normal: {color: '#332e2c', outline: '#171413', rimColor: '#625954', ledgeColor: '#231e1c'},
    ambient: {color: '#3c3457', outline: '#1b1629', rimColor: '#9180c8', ledgeColor: '#2a223e'},
};

function write(name, size, options) {
    const file = path.join(out, `${name}.svg`);
    fs.mkdirSync(path.dirname(file), {recursive: true});
    fs.writeFileSync(file, ['<!-- SPDX-License-Identifier: GPL-3.0-only -->',
        '<!-- Generated with tools/effects.cjs using the panel generator. -->',
        panel.generate({width: size, height: size, margin: 0, radius: 5, border: 0.75, ledge: 1.5, ...options}).svg,
        ''].join('\n'));
}

// Inventory cards are templates: the runtime changes each rectangle's width, not its insets or radius.
write('gui/container/inventory/effect_background', 32, palettes.normal);
write('gui/container/inventory/effect_background_ambient', 32, palettes.ambient);
write('hud/effects/normal', 24, palettes.normal);
write('hud/effects/ambient', 24, palettes.ambient);
