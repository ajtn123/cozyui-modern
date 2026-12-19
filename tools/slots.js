// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const SlotArt = (() => {
    const ITEM_SIZE = 16;
    const CELL_SIZE = 18;
    const MAX_SLOTS = 256;
    const isInt = (value, min, max) => Number.isInteger(value) && value >= min && value <= max;
    const isColor = color => /^#[\da-f]{6}$/i.test(color);

    // x/y are vanilla item origins, not the cell or well's outer corner.
    function well(x, y, columns, rows, pitch = CELL_SIZE, columnGaps) {
        if (!isInt(x, 0, 16384) || !isInt(y, 0, 16384) || !isInt(columns, 1, MAX_SLOTS) ||
                !isInt(rows, 1, MAX_SLOTS) || columns * rows > MAX_SLOTS || !isInt(pitch, CELL_SIZE, 16384)) {
            throw new Error('Use integer coordinates, a pitch of at least 18, and at most 256 slots.');
        }
        if (columnGaps !== undefined && (!Array.isArray(columnGaps) || columnGaps.length !== columns - 1 ||
                !columnGaps.every(gap => isInt(gap, 0, 16384)))) {
            throw new Error('Provide one nonnegative integer extra gap per column boundary.');
        }
        const offsets = [0];
        for (let col = 1; col < columns; col++) offsets.push(offsets[col - 1] + pitch + (columnGaps?.[col - 1] ?? 0));
        return {x, y, columns, rows, pitch, offsets};
    }

    function playerStorage(y) {
        return [well(8, y, 9, 3), well(8, y + 58, 9, 1)];
    }

    function layout(preset, custom) {
        let width = 176, height, wells;
        if (preset === 'playerStorage') {
            height = 91;
            wells = playerStorage(8);
        } else if (preset === 'inventory') {
            height = 166;
            wells = [...playerStorage(84), well(8, 8, 1, 4), well(77, 62, 1, 1),
                well(98, 18, 2, 2), well(154, 28, 1, 1)];
        } else if (preset === 'chest3' || preset === 'chest6') {
            const rows = preset === 'chest3' ? 3 : 6;
            height = 114 + rows * CELL_SIZE;
            wells = [well(8, 18, 9, rows), ...playerStorage(31 + rows * CELL_SIZE)];
        } else if (preset === 'custom') {
            const {x, y, columns, rows, pitch, columnGaps} = custom;
            ({width, height} = custom);
            wells = [well(x, y, columns, rows, pitch, columnGaps)];
        } else {
            throw new Error('Unknown slot layout.');
        }
        const slots = wells.flatMap(({x, y, columns, rows, pitch, offsets}) => Array.from({length: columns * rows},
            (_, i) => ({x: x + offsets[i % columns], y: y + Math.floor(i / columns) * pitch})));
        return {width, height, wells, slots};
    }

    function rect(x, y, w, h, fill, radius = 0) {
        return `<rect x="${x}" y="${y}" width="${w}" height="${h}"${radius ? ` rx="${radius}"` : ''} fill="${fill}"/>`;
    }

    function cell(x, y, w, h, corners, fill) {
        // Only round the corners on the outside of a well. Internal edges stay flush.
        const [tl, tr, br, bl] = corners;
        if (!corners.some(Boolean)) return rect(x, y, w, h, fill);
        if (corners.every(Boolean)) return rect(x, y, w, h, fill, tl);
        const r = x + w, b = y + h;
        const data = [`M ${x + tl} ${y}`, `H ${r - tr}`, tr && `Q ${r} ${y} ${r} ${y + tr}`,
            `V ${b - br}`, br && `Q ${r} ${b} ${r - br} ${b}`, `H ${x + bl}`,
            bl && `Q ${x} ${b} ${x} ${b - bl}`, `V ${y + tl}`, tl && `Q ${x} ${y} ${x + tl} ${y}`, 'Z'];
        return `<path d="${data.filter(Boolean).join(' ')}" fill="${fill}"/>`;
    }

    function generate({width, height, wells, slots},
                      {rim, fill, alternate, divider, checkerboard, rimWidth = 1, joinSpacedSlots = false, cellFill}) {
        if (!isInt(width, 1, 16384) || !isInt(height, 1, 16384)) {
            throw new Error('Use an artboard width and height between 1 and 16384 GUI units.');
        }
        if (![rim, fill, alternate, divider].every(isColor)) throw new Error('Use #RRGGBB colors.');
        if (!Number.isFinite(rimWidth) || rimWidth < 0 || rimWidth > 1) throw new Error('Use a rim width from 0 to 1 GUI unit.');
        const inset = (CELL_SIZE - ITEM_SIZE) / 2;
        for (const {x, y} of slots) {
            if (x < inset || y < inset || x + ITEM_SIZE + inset > width || y + ITEM_SIZE + inset > height) {
                throw new Error('The slot grid extends outside the artboard. Move it or increase the artboard size.');
            }
        }

        const layers = [];
        for (const {x, y, columns, rows, pitch, offsets} of wells) {
            const rowHalfGap = (pitch - CELL_SIZE) / 2;
            const columnHalfGaps = offsets.slice(1).map((offset, i) => (offset - offsets[i] - CELL_SIZE) / 2);
            if (!joinSpacedSlots && (pitch > CELL_SIZE || columnHalfGaps.some(Boolean))) {
                // Fit individual rims in the available gap; only joined wells bridge the spacing.
                for (let row = 0; row < rows; row++) for (let col = 0; col < columns; col++) {
                    const gap = Math.min(1, columns === 1 ? rowHalfGap : columnHalfGaps[col - 1] ?? 1,
                        columns === 1 ? rowHalfGap : columnHalfGaps[col] ?? 1, rows > 1 ? rowHalfGap : 1);
                    const left = x - inset + offsets[col], top = y - inset + row * pitch;
                    drawRim(left, top, CELL_SIZE, CELL_SIZE, gap);
                    layers.push(rect(left, top, CELL_SIZE, CELL_SIZE, color(row, col), 3));
                }
                continue;
            }
            const left = x - inset, top = y - inset;
            const w = offsets[columns - 1] + CELL_SIZE, h = (rows - 1) * pitch + CELL_SIZE;
            drawRim(left, top, w, h, 1);
            for (let row = 0; row < rows; row++) {
                const above = row > 0 ? rowHalfGap : 0, below = row < rows - 1 ? rowHalfGap : 0;
                const cellY = top + row * pitch - above;
                for (let col = 0; col < columns; col++) {
                    const before = columnHalfGaps[col - 1] ?? 0, after = columnHalfGaps[col] ?? 0;
                    const corners = [row === 0 && col === 0, row === 0 && col === columns - 1,
                        row === rows - 1 && col === columns - 1, row === rows - 1 && col === 0].map(rounded => rounded ? 3 : 0);
                    layers.push(cell(left + offsets[col] - before, cellY, CELL_SIZE + before + after,
                        CELL_SIZE + above + below, corners, color(row, col)));
                }
                if (row > 0) layers.push(rect(left, cellY - (rowHalfGap ? 0.5 : 0), w, rowHalfGap ? 1 : 0.75, divider));
            }
            // Split each bridged gap at its midpoint while keeping one continuous outer rim.
            columnHalfGaps.forEach((gap, i) => {
                if (gap > 0) layers.push(rect(left + offsets[i + 1] - gap - 0.5, top, 1, h, divider));
            });
        }

        function color(row, col) {
            const tint = cellFill?.(row, col) ?? (checkerboard && (row + col) % 2 ? alternate : fill);
            if (!isColor(tint)) throw new Error('Use #RRGGBB colors.');
            return tint;
        }
        function drawRim(left, top, w, h, requested) {
            const edge = Math.min(rimWidth, requested, left, top, width - left - w, height - top - h);
            if (edge > 0) layers.push(rect(left - edge, top - edge, w + 2 * edge, h + 2 * edge, rim, 3 + edge));
        }
        const body = layers.map(layer => layer.split('\n').map(line => `  ${line}`).join('\n')).join('\n');
        return {
            group: `<g>\n${body}\n</g>`,
            svg: `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${width} ${height}">\n${body}\n</svg>`,
        };
    }

    return {layout, generate, ITEM_SIZE};
})();

if (typeof module !== 'undefined') module.exports = SlotArt;
