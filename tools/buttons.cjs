// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const panel = require('./panel.js');
const out = path.resolve(__dirname, '../src/svg/assets/assets/cozyui_modern/svg/gui/widget/button');
fs.mkdirSync(out, {recursive: true});
const header = '<!-- SPDX-License-Identifier: GPL-3.0-only -->\n<!-- Generated with tools/buttons.cjs. -->\n';
const write = (name, svg) => fs.writeFileSync(path.join(out, `${name}.svg`), header + svg + '\n');
const plate = (name, colors, geometry) => write(name, panel.generate({width: 200, height: 20, margin: 0,
    radius: 4.5, border: 1, ledge: 1.65, ...colors, ...geometry}).svg);

plate('normal', {outline: '#19181c', rimColor: '#aaa6ac', ledgeColor: '#545157', color: '#77747a'});
plate('disabled', {outline: '#19181c', rimColor: '#5e5a60', ledgeColor: '#28262a', color: '#353237'}, {ledge: 1.25});
// The animated outline draws first. An inset plate covers its interior with a stationary bevel and face.
plate('highlighted', {outline: '#aea9eb', rimColor: '#bbb8ff', ledgeColor: '#4f4587', color: '#7773c8'},
    {margin: 1, bottomMargin: 1, radius: 3.5, border: .65, ledge: 1.4});
const duration = '1.65s';
const travel = [17, 12, 8, 5, 3, 1.5, .5, 0, 0, 0, 0, 0, 0, 0, 0, 0, .5, 1.5, 3, 5, 8, 12, 17];
const rimColors = travel.map((_, i) => {
    const edge = Math.min(i, travel.length - 1 - i);
    return ['#faf8ff', '#736a9e', '#322b49'][edge] || '#1b172b';
});
write('focus_rim', `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 200 20">
  <rect x="0" y="0" width="200" height="20" rx="4.5" fill="${rimColors[0]}">
    <animate attributeName="fill" values="${rimColors.join(';')}" dur="${duration}" calcMode="linear" repeatCount="indefinite"/>
  </rect>
</svg>`);
write('silhouette', `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 200 20">
  <rect x="0" y="0" width="200" height="20" rx="4.5" fill="#ffffff"/>
</svg>`);

// One right-facing shape is mirrored in the GUI pose for the other end.
write('focus_pointer', `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 26 9">
  <g>
    <animateTransform attributeName="transform" type="translate" values="${travel.map(x => `${x} 0`).join(';')}" dur="${duration}" calcMode="linear" repeatCount="indefinite"/>
    <path d="M 1 2 Q 1 .6 2.25 .95 L 7.3 3.45 Q 8.65 4.5 7.3 5.55 L 2.25 8.05 Q 1 8.4 1 7 Z" fill="#211d38"/>
    <path d="M 1.8 2.55 Q 1.8 1.65 2.65 2 L 6.65 4.02 Q 7.25 4.5 6.65 4.98 L 2.65 7 Q 1.8 7.35 1.8 6.45 Z" fill="#c5c1ff"/>
    <path d="M 2.55 3.14 Q 2.55 2.8 2.95 2.99 L 5.65 4.36 Q 5.83 4.5 5.65 4.64 L 2.95 6.01 Q 2.55 6.2 2.55 5.86 Z" fill="#7773c8"/>
  </g>
</svg>`);
