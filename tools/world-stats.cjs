// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const panel = require('./panel.js');
const root = path.resolve(__dirname, '../src/svg/assets/assets/cozyui_modern/svg/gui/screen');
function write(name, svg) {
    const file = path.join(root, `${name}.svg`);
    fs.mkdirSync(path.dirname(file), {recursive: true});
    fs.writeFileSync(file, '<!-- SPDX-License-Identifier: GPL-3.0-only -->\n<!-- Generated with tools/world-stats.cjs. -->\n' + svg + '\n');
}

const world = (name, body) => write(`world_list/${name}`, `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 32 32">
${body}
</svg>`);
// A marked arrow is six units to the right of the ordinary one, leaving room for either status mark.
for (const [name, offset] of [['join', 0], ['marked_join', 6]]) {
    for (const highlighted of [false, true]) {
        const [outline, ledge, rim, face] = highlighted
            ? ['#eeeaff', '#7770be', '#c6bfff', '#9087e3']
            : ['#211b31', '#4d417f', '#a39ae9', '#7770c2'];
        const travel = [0, -.25, -.65, -1.15, -1.5, -1.5, -1.5, -1.15, -.65, -.25, 0];
        const motion = highlighted ? '' : `\n    <animateTransform attributeName="transform" type="translate" values="${travel.map(x => `${x} 0`).join(';')}" dur="1.7s" calcMode="linear" repeatCount="indefinite"/>`;
        world(name + (highlighted ? '_highlighted' : ''), `  <g transform="translate(${offset} 0)">
  <g>${motion}
    <path d="M 10.5 23.5 L 10.5 7.6 Q 10.5 4.5 13 6 L 23.55 13.25 Q 25.8 14.8 24.55 17 L 13 25.75 Q 10.5 27.4 10.5 23.5 Z" fill="${outline}"/>
    <path d="M 11.5 22.8 L 11.5 7.8 Q 11.5 6.1 13 7.1 L 23.05 14.05 Q 24.8 15.3 23.55 16.75 L 13 24.7 Q 11.5 25.7 11.5 22.8 Z" fill="${ledge}"/>
    <path d="M 11.5 21.7 L 11.5 7.8 Q 11.5 6.1 13 7.1 L 23.05 14.05 Q 24.4 15 23.05 15.95 L 13 23.4 Q 11.5 24.45 11.5 21.7 Z" fill="${rim}"/>
    <path d="M 12.4 21.35 L 12.4 8.5 Q 12.4 7.85 13.1 8.3 L 22.15 14.55 Q 22.85 15.05 22.15 15.55 L 13.1 22.15 Q 12.4 22.65 12.4 21.35 Z" fill="${face}"/>
  </g>
  </g>`);
    }
}

for (const [name, fill] of [['notice', '#eae7ef'], ['error_highlighted', '#ff8b7f'], ['warning_highlighted', '#f6d26d']]) {
    world(name, `  <rect x="5.5" y="5" width="6" height="16" rx="3" fill="#231d29"/>
  <circle cx="8.5" cy="24" r="3" fill="#231d29"/>
  <rect x="6.5" y="6" width="4" height="14" rx="2" fill="${fill}"/>
  <circle cx="8.5" cy="24" r="2" fill="${fill}"/>`);
}

write('statistics/header', panel.generate({width: 18, height: 18, margin: 0, radius: 3.5, border: .8, ledge: 0,
    outline: '#242129', rimColor: '#6c6476', color: '#46414d'}).svg);
