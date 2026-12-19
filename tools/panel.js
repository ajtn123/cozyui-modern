// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const PanelArt = (() => {
    const round = n => Math.round(n * 1000) / 1000;

    function generate({width, height, color, margin = 1, bottomMargin = 0, radius = 8, border = 1, ledge = 2,
        outline, ledgeColor, rimColor}) {
        if (![width, height, margin, bottomMargin, radius, border, ledge].every(n => Number.isFinite(n) && n >= 0 && n <= 16384)) {
            throw new Error('Use numbers between 0 and 16384 GUI units.');
        }
        if (![color, outline ?? color, ledgeColor ?? color, rimColor ?? color].every(value => /^#[\da-f]{6}$/i.test(value))) {
            throw new Error('Use #RRGGBB colors.');
        }
        [width, height, margin, bottomMargin] = [width, height, margin, bottomMargin].map(round);
        const w = round(width - 2 * margin), h = round(height - margin - bottomMargin);
        if (Math.min(w, h) < 1) throw new Error('Leave at least 1 GUI unit inside the margins on each axis.');
        const rgb = color.slice(1).match(/../g).map(c => parseInt(c, 16));
        const shade = mix => '#' + rgb.map(c => Math.round(mix < 0 ? c * (1 + mix) : c + (255 - c) * mix)
            .toString(16).padStart(2, '0')).join('');
        const r = Math.min(radius, w / 2, h / 2);
        const b = Math.min(border, Math.min(w, h) / 8);
        const depth = Math.min(ledge, (h - 4 * b) / 2);

        function rect(left, top, right, bottom, fill) {
            const rw = round(w - left - right), rh = round(h - top - bottom);
            const rr = Math.min(round(Math.max(0, r - Math.min(left, top, right, bottom))),
                Math.floor(Math.min(rw, rh) * 500) / 1000);
            return `  <rect x="${round(margin + left)}" y="${round(margin + top)}" width="${rw}" height="${rh}" rx="${rr}" fill="${fill}"/>`;
        }

        const layers = [];
        if (b > 0) layers.push(rect(0, 0, 0, 0, outline ?? shade(-0.86)));
        // One solid fill shows between the borders at the bottom only. The left,
        // top, and right edges of the ledge and inner border coincide.
        if (depth > 0) layers.push(rect(b, b, b, b, ledgeColor ?? shade(-0.32)));
        if (b > 0) layers.push(rect(b, b, b, b + depth, rimColor ?? shade(0.57)));
        layers.push(rect(2 * b, 2 * b, 2 * b, 2 * b + depth, shade(0)));
        return {
            group: `<g>\n${layers.join('\n')}\n</g>`,
            svg: `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${width} ${height}">\n${layers.join('\n')}\n</svg>`,
        };
    }

    return {generate};
})();

if (typeof module !== 'undefined') module.exports = PanelArt;
