// SPDX-License-Identifier: GPL-3.0-only
'use strict';

// Four units tuck under the frame. The frame provides the visible corner at the dock.
function contour(side, span, outer, cross, end, radius) {
    if (side === 'above') {
        const right = span - cross;
        return `M ${cross} 32 V ${outer + radius} Q ${cross} ${outer} ${cross + radius} ${outer}` +
            ` H ${right - radius} Q ${right} ${outer} ${right} ${outer + radius} V 32 Z`;
    }
    if (side === 'below') {
        const right = span - cross;
        return `M ${cross} 0 H ${right} V ${end - radius} Q ${right} ${end} ${right - radius} ${end}` +
            ` H ${cross + radius} Q ${cross} ${end} ${cross} ${end - radius} Z`;
    }
    const x = px => side === 'right' ? 32 - px : px;
    return `M ${x(32)} ${cross} H ${x(outer + radius)} Q ${x(outer)} ${cross} ${x(outer)} ${cross + radius}` +
        ` V ${end - radius} Q ${x(outer)} ${end} ${x(outer + radius)} ${end} H ${x(32)} Z`;
}

function drawTab(side, span, margin, selected, {outline, rim, face, ledge}) {
    const reach = selected ? 2 : 4;
    const end = side === 'below' ? 32 - reach : 25;
    const stepped = side === 'above' ? 0 : 2;
    return [
        [outline, 0, 0, 5],
        ...(stepped ? [[ledge, 1, 1, 4]] : []),
        [rim, 1, 1 + stepped, 4],
        [face, 2, 2 + stepped, 3],
    ].map(([color, inset, lift, radius]) =>
        `  <path fill="${color}" d="${contour(side, span, reach + inset, margin + inset, end - lift, radius)}"/>`);
}

module.exports = {drawTab};
