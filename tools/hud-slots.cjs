// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const out = path.resolve(__dirname, '../src/svg/assets/assets/cozyui_modern/svg/hud');

function write(name, w, h, ...art) {
    const file = path.join(out, `${name}.svg`);
    fs.mkdirSync(path.dirname(file), {recursive: true});
    fs.writeFileSync(file, `<!-- SPDX-License-Identifier: GPL-3.0-only -->
<!-- Generated with tools/hud-slots.cjs. -->
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${w} ${h}">
${art.join('\n')}
</svg>
`);
}

const n = x => +x.toFixed(3);
const rect = (x, y, w, h, r, color, opacity = 1) => `  <rect x="${n(x)}" y="${n(y)}" width="${n(w)}" height="${n(h)}" rx="${r}" fill="${color}" fill-opacity="${opacity}"/>`;
function rim(x, y, size, radius, thickness, color, opacity = 1) {
    // Two hole-free halves, just like the main hotbar rim. The middle stays transparent.
    const [l, t, r, b, mid] = [x, y, x + size, y + size, y + size / 2].map(n);
    const [ix, it, ir, ib] = [l + thickness, t + thickness, r - thickness, b - thickness].map(n);
    const [lx, rx, ty, by] = [l + radius, r - radius, t + radius, b - radius].map(n);
    return `  <g fill="${color}" fill-opacity="${opacity}">
    <path d="M ${l} ${mid} V ${ty} Q ${l} ${t} ${lx} ${t} H ${rx} Q ${r} ${t} ${r} ${ty} V ${mid} H ${ir} V ${ty} Q ${ir} ${it} ${rx} ${it} H ${lx} Q ${ix} ${it} ${ix} ${ty} V ${mid} Z"/>
    <path d="M ${r} ${mid} V ${by} Q ${r} ${b} ${rx} ${b} H ${lx} Q ${l} ${b} ${l} ${by} V ${mid} H ${ix} V ${by} Q ${ix} ${ib} ${lx} ${ib} H ${rx} Q ${ir} ${ib} ${ir} ${by} V ${mid} Z"/>
  </g>`;
}

const frame = 20;
const frameY = 2;
write('hotbar/selection', 24, 23,
    rim(2, frameY, frame, 4, .7, '#000000', .85),
    rim(2.7, frameY + .7, frame - 1.4, 3.3, 1.15, '#ffffff'));
// The swatch tints the whole white rim uniformly; the black outline stays black.
write('hotbar/selection_color', 1, 1, `  <rect width="1" height="1" fill="#ffc68a">
    <animate attributeName="fill" dur="40s" calcMode="linear" repeatCount="indefinite"
      values="#ffc68a;#f2dc8f;#bbe68f;#8fe3bd;#93d8f8;#a5b6ff;#d4a7f1;#f5a8c5;#ffc68a"/>
  </rect>`);
for (const [side, center] of [['left', 11], ['right', 18]]) {
    // Centers follow vanilla's item anchors, with the same 20-unit outline as selection.
    const x = center - frame / 2;
    write(`hotbar/offhand_${side}`, 29, 24,
        rect(x + 1, frameY + 1, frame - 2, frame - 2, 3, '#272428', .5),
        rim(x, frameY, frame, 4, 1, '#999697', .75));
}

write('locator/track', 182, 5,
    rect(0, 0, 182, 5, 2.5, '#252329'), rect(1, 1, 180, 3, 1.5, '#66616c'));
write('locator/arrow_up', 7, 5,
    '  <path fill="#1c1920" d="M 0.5 3.7 L 2.9 0.7 Q 3.5 0 4.1 0.7 L 6.5 3.7 Q 7.2 4.7 6 4.7 H 1 Q -0.2 4.7 0.5 3.7 Z"/>',
    '  <path fill="#f0edf7" d="M 1.7 3.6 L 3.3 1.7 Q 3.5 1.5 3.7 1.7 L 5.3 3.6 Q 5.5 3.9 5.1 3.9 H 1.9 Q 1.5 3.9 1.7 3.6 Z"/>');
write('locator/arrow_down', 7, 5,
    '  <path fill="#1c1920" d="M 0.5 1.3 L 2.9 4.3 Q 3.5 5 4.1 4.3 L 6.5 1.3 Q 7.2 0.3 6 0.3 H 1 Q -0.2 0.3 0.5 1.3 Z"/>',
    '  <path fill="#f0edf7" d="M 1.7 1.4 L 3.3 3.3 Q 3.5 3.5 3.7 3.3 L 5.3 1.4 Q 5.5 1.1 5.1 1.1 H 1.9 Q 1.5 1.1 1.7 1.4 Z"/>');

for (const [i, [size, radius, stroke]] of [[8, 2.4, 1], [7, 3.5, 1], [5.25, 1.6, .85], [3.5, 1.75, .7]].entries()) {
    const x = (9 - size) / 2;
    write(`locator/dot_${i}`, 9, 9,
        rect(x, x, size, size, radius, '#000000'),
        rect(x + stroke, x + stroke, size - stroke * 2, size - stroke * 2, n(radius - stroke), '#ffffff'));
}
write('locator/bowtie', 9, 9,
    '  <path fill="#000000" d="M 0.5 2.5 Q 0.5 0.8 2.1 1.5 L 4.5 2.6 L 6.9 1.5 Q 8.5 0.8 8.5 2.5 V 6.5 Q 8.5 8.2 6.9 7.5 L 4.5 6.4 L 2.1 7.5 Q 0.5 8.2 0.5 6.5 Z"/>',
    '  <path fill="#ffffff" d="M 1.5 2.7 Q 1.5 2.3 2 2.5 L 4 3.5 V 5.5 L 2 6.5 Q 1.5 6.7 1.5 6.3 Z"/>',
    '  <path fill="#ffffff" d="M 7.5 2.7 Q 7.5 2.3 7 2.5 L 5 3.5 V 5.5 L 7 6.5 Q 7.5 6.7 7.5 6.3 Z"/>');
