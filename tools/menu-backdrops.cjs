// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const {svg, svgWriter} = require('./svg-output.cjs');
const writeSvg = svgWriter('gui/screen', 'Generated with tools/menu-backdrops.cjs.');
const write = (name, width, height, art) => writeSvg(name, svg(width, height, art));
for (const [name, color, opacity] of [
    ['menu/background', '#3c445a', .25], ['menu/list_background', '#2c3242', .5],
    ['menu/tab_header', '#3c445a', .18], ['inworld/menu_background', '#393a3c', .25],
    ['inworld/list_background', '#1b1c23', .5],
]) write(name, 32, 32, `  <rect x="0" y="0" width="32" height="32" fill="${color}" fill-opacity="${opacity}"/>`);
