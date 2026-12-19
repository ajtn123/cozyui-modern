// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const out = path.resolve(__dirname, '../src/svg/assets/assets/cozyui_modern/svg');
function write(name, w, h, ...elements) {
    const file = path.join(out, name + '.svg');
    fs.mkdirSync(path.dirname(file), {recursive: true});
    fs.writeFileSync(file, [
        '<!-- SPDX-License-Identifier: GPL-3.0-only -->', '<!-- Generated with tools/hud-meters.cjs. -->',
        `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${w} ${h}">`,
        ...elements.map(el => `  ${el}`), '</svg>', '',
    ].join('\n'));
}


// Meter pips: the white art takes a state tint; darker details retain their contrast.
function pip(name, d, ...details) {
    write(`hud/vitals/${name}`, 9, 9,
        `<path d="${d}" transform="translate(0 0.65)" fill="#090b0e"/>`,
        `<path d="${d}" fill="#ffffff"/>`, ...details);
}
const heart = 'M 4.5 7.55 Q 0.8 5.25 0.8 2.9 Q 0.8 0.85 2.75 0.85 Q 3.75 0.85 4.5 1.85 Q 5.25 0.85 6.25 0.85 Q 8.2 0.85 8.2 2.9 Q 8.2 5.25 4.5 7.55 Z';
pip('heart', heart);
pip('heart_hardcore', heart, '<circle cx="4.5" cy="4.05" r="0.8" fill="#69636b"/>');
pip('armor', 'M 2 1.15 H 7 Q 7.95 1.15 7.95 2.1 V 4.4 Q 7.85 6.3 5 7.55 Q 4.5 7.8 4 7.55 Q 1.15 6.3 1.05 4.4 V 2.1 Q 1.05 1.15 2 1.15 Z',
    '<rect x="2.15" y="2.15" width="4.7" height="0.8" rx="0.4" fill="#c8cbd3"/>');
pip('food', 'M 1.2 3.8 L 4.2 1.2 Q 4.55 0.9 5 1.08 L 7.63 2.15 Q 8.15 2.36 8.15 2.92 V 6.1 Q 8.15 6.7 7.55 6.79 L 1.55 7.65 Q 0.85 7.75 0.85 7.05 V 4.55 Q 0.85 4.1 1.2 3.8 Z',
    '<path d="M 1.75 5.07 L 7.2 4.27 Q 7.65 4.2 7.65 4.65 Q 7.65 5.1 7.2 5.17 L 1.8 5.98 Q 1.35 6.05 1.35 5.6 Q 1.35 5.15 1.75 5.07 Z" fill="#a28b7a"/>');
write('hud/vitals/air', 9, 9,
    '<circle cx="4.5" cy="4.8" r="3.8" fill="#163445"/>',
    '<circle cx="4.5" cy="4.3" r="3.65" fill="#a6e6fd"/>',
    '<circle cx="4.5" cy="4.3" r="2.55" fill="#4798c2"/>',
    '<circle cx="3.45" cy="3.1" r="0.85" fill="#f0faff"/>');
write('hud/vitals/air_empty', 9, 9,
    '<circle cx="4.5" cy="4.8" r="3.8" fill="#192530"/>',
    '<circle cx="4.5" cy="4.3" r="3.65" fill="#70828d"/>',
    '<circle cx="4.5" cy="4.3" r="2.6" fill="#303a44"/>');
write('hud/vitals/air_burst', 9, 9, ...[[2, 2], [6.8, 2.45], [2.6, 6.3], [6.2, 6.8]]
    .map(([x, y]) => `<circle cx="${x}" cy="${y}" r="0.95" fill="#b5edff"/>`));

const pingColors = ['#ee785a', '#eca060', '#ecc768', '#90d577', '#6fe0c5'];
for (let level = 1; level <= 5; level++) {
    for (const pending of [false, true]) {
        const bars = Array.from({length: 5}, (_, i) => {
            const visible = pending ? i === level - 1 : i < level;
            return `<rect x="${i * 2}" y="${6 - i * 1.25}" width="1.5" height="${2 + i * 1.25}" rx="0.6" fill="${visible ? (pending ? '#d7d9de' : pingColors[level - 1]) : '#464a51'}"/>`;
        });
        write(`gui/widget/connection/${pending ? 'pending' : 'level'}_${level}`, 10, 8, ...bars);
    }
}

// Crosshair silhouettes are white inversion masks. One continuous path avoids inverting its center twice.
write('hud/crosshair/reticle', 15, 15,
    '<path d="M 6.8 6.8 V 2.7 Q 6.8 2 7.5 2 Q 8.2 2 8.2 2.7 V 6.8 H 12.3 Q 13 6.8 13 7.5 Q 13 8.2 12.3 8.2 H 8.2 V 12.3 Q 8.2 13 7.5 13 Q 6.8 13 6.8 12.3 V 8.2 H 2.7 Q 2 8.2 2 7.5 Q 2 6.8 2.7 6.8 Z" fill="#ffffff"/>');
for (const [name, opacity] of [['track', '0.32'], ['fill', '1']]) {
    write(`hud/crosshair/attack_${name}`, 16, 4,
        `<rect x="0" y="1" width="16" height="2" rx="1" fill="#ffffff" fill-opacity="${opacity}"/>`);
}
write('hud/crosshair/attack_ready', 16, 16,
    '<rect x="0" y="1" width="4.95" height="2" rx="1" fill="#ffffff"/>',
    '<rect x="11.05" y="1" width="4.95" height="2" rx="1" fill="#ffffff"/>',
    '<path d="M 7.35 0.9 Q 8 0 8.65 0.9 L 11 5.6 Q 11.4 6.4 10.5 6.4 H 5.5 Q 4.6 6.4 5 5.6 Z" fill="#ffffff"/>');

// The hotbar version is a normal translucent vertical meter, not an inversion mask.
write('hud/attack_indicator/hotbar_track', 18, 18,
    '<rect x="5" y="0" width="8" height="18" rx="3" fill="#16181d"/>',
    '<rect x="6" y="1" width="6" height="16" rx="2" fill="#7c7d87"/>',
    '<rect x="7" y="2" width="4" height="14" rx="1.5" fill="#404149"/>');
write('hud/attack_indicator/hotbar_fill', 18, 18,
    '<rect x="6" y="1" width="6" height="16" rx="2" fill="#c7caff"/>',
    '<rect x="7" y="2" width="4" height="14" rx="1.5" fill="#8b8cdf"/>');
