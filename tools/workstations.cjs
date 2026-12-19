// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const panel = require('./panel.js');
const slots = require('./slots.js');

const out = path.resolve(__dirname, '../src/svg/assets/assets/cozyui_modern/svg/gui/container');
const rect = (x, y, width, height, rx, fill) => `  <rect x="${x}" y="${y}" width="${width}" height="${height}" rx="${rx}" fill="${fill}"/>`;
function face(x, y, options) {
    const {group} = panel.generate({margin: 0, bottomMargin: 0, ...options});
    return group.replace('<g>', `  <g transform="translate(${x} ${y})">`).replace('\n</g>', '\n  </g>');
}
function write(name, width, height, ...layers) {
    const file = path.join(out, name + '.svg');
    fs.mkdirSync(path.dirname(file), {recursive: true});
    fs.writeFileSync(file, [
        '<!-- SPDX-License-Identifier: GPL-3.0-only -->',
        '<!-- Generated with tools/workstations.cjs using the panel and slot-grid generators. -->',
        `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${width} ${height}">`,
        ...layers, '</svg>', '',
    ].join('\n'));
}

const STANDARD_GRID_MARGIN = 3;
function standardGridFace(layout, {header = 0, ...colors}) {
    const border = 1, ledge = 2;
    // A standard 18-unit cell wraps a 16-unit item. Its rim is one more unit outside.
    const itemToFrame = (18 - slots.ITEM_SIZE) / 2 + 1 + STANDARD_GRID_MARGIN + 2 * border;
    const xs = layout.slots.map(slot => slot.x), ys = layout.slots.map(slot => slot.y);
    const x = Math.min(...xs) - itemToFrame;
    const y = Math.min(...ys) - itemToFrame - header;
    const right = Math.max(...xs) + slots.ITEM_SIZE + itemToFrame;
    const bottom = Math.max(...ys) + slots.ITEM_SIZE + itemToFrame + ledge;
    return {bottom, group: face(x, y, {...colors, width: right - x, height: bottom - y, radius: 7, border, ledge})};
}

const storageStyle = {rim: '#d7d9db', fill: '#939699', alternate: '#838689', divider: '#a7aaad', checkerboard: true};
// Workstations position this panel from the first main-inventory item slot at (8, 8).
const inventoryLayout = slots.layout('playerStorage');
const inventoryFace = standardGridFace(inventoryLayout, {color: '#b2b4b7', outline: '#151517', rimColor: '#d5d6d8'});
write('shared/player_inventory', inventoryLayout.width, inventoryFace.bottom,
    inventoryFace.group, slots.generate(inventoryLayout, storageStyle).group);

const anvilWellSize = 22;
const anvilWellLedge = 1.5;
const anvilWell = (x, result = false) => face(x, 44, {
    // Extend below the square face so the ledge does not consume any of the well.
    width: anvilWellSize, height: anvilWellSize + anvilWellLedge, radius: 5, border: 0.85, ledge: anvilWellLedge,
    color: result ? '#404956' : '#444c57', outline: '#171b23', rimColor: '#a5adb8', ledgeColor: '#343d4c',
});
write('anvil/workstation', 176, 76,
    face(1, 0, {width: 174, height: 76, margin: 0, radius: 7, ledge: 1.5,
        color: '#a6b0bd', outline: '#171b23', rimColor: '#c0c7d0', ledgeColor: '#616c7b'}),
    rect(35, 48, 107, 14, 2, '#616c7b'), anvilWell(24), anvilWell(73), anvilWell(131, true));
for (const [state, color, rimColor] of [['name', '#21262e', '#a9b3c1'], ['name_disabled', '#383f49', '#8994a2']]) {
    write(`anvil/${state}`, 110, 16, face(0, 0, {width: 110, height: 16, radius: 4,
        border: 0.75, ledge: 0, color, rimColor, outline: '#242932'}));
}

const beaconHeight = 134;
write('beacon/workstation', 230, beaconHeight,
    face(7, 98, {width: 216, height: beaconHeight - 98, radius: 7, color: '#bbb396', outline: '#222019', rimColor: '#ddd4b7'}),
    face(3, 0, {width: 224, height: 106, radius: 8, color: '#8abbb6', outline: '#172524', rimColor: '#c4e4e1'}),
    // An even margin gives two equal integer-width wells and the same gap between them.
    rect(9, 6, 103, 94, 4, '#d2e9e6'), rect(118, 6, 103, 94, 4, '#d2e9e6'),
    rect(10, 7, 101, 92, 3, '#263232'), rect(119, 7, 101, 92, 3, '#263232'),
    rect(134, 108, 20, 20, 4, '#e3dcc5'), rect(135, 109, 18, 18, 3, '#817b62'));

for (const [state, color, outline, rimColor, ledgeColor] of [
    ['normal', '#847b5d', '#181711', '#bcb392', '#554e39'],
    ['selected', '#c6a12a', '#fff7d5', '#ffe569', '#896a1b'],
    ['disabled', '#2f2a20', '#15130f', '#4d4634', '#242017'],
    ['highlighted', '#38ad90', '#132d27', '#99f6dc', '#1f775f'],
]) {
    write(`beacon/button_${state}`, 22, 22, face(0, 0, {width: 22, height: 22, radius: 5.5,
        border: 0.9, ledge: 1.75, color, outline, rimColor, ledgeColor}));
}

// Generate an independent 1×1 grid at each of the vanilla item origins.
const furnaceWells = [[56, 17], [56, 53], [116, 35]].map(([x, y]) =>
    slots.layout('custom', {width: 176, height: 76, x, y, columns: 1, rows: 1, pitch: 18}));
for (const [kind, color, rim, well, wellRim] of [
    ['furnace', '#b2b4b7', '#d6d7d9', '#656970', '#d7d9db'],
    ['blast_furnace', '#a8b3be', '#c9d4dc', '#424e5b', '#c7d0d9'],
    ['smoker', '#b9ac93', '#d9cdb4', '#584b3d', '#d7c8a9'],
]) {
    const wells = furnaceWells.map(layout => slots.generate(layout, {
        rim: wellRim, fill: well, alternate: well, divider: well, checkerboard: false, rimWidth: 1,
    }).group);
    write(`${kind}/workstation`, 176, 76,
        face(1, 0, {width: 174, height: 76, radius: 7, color, rimColor: rim, outline: '#191a1c'}), ...wells);
}

const brewingHeight = 81;
const brewingStyle = {rim: '#e8d9bf', fill: '#89715f', alternate: '#89715f', divider: '#89715f', checkerboard: false};
const brewingWells = [[17, 17], [79, 17], [56, 51], [79, 58], [102, 51]].map(([x, y]) =>
    slots.generate(slots.layout('custom', {width: 176, height: brewingHeight, x, y, columns: 1, rows: 1, pitch: 18}), brewingStyle).group);
const leftBottleCenter = 56 + 8; // Vanilla item X plus half the 16-unit item width.
const fuelY = 43; // Keep one clear row between the shadow and the bottle well.
const bubbles = [[5.5, 3, 1], [8, 8, 1.1], [3, 12, 1.35], [8.75, 16, 1.45], [4, 20, 1.65], [8, 25, 2.05]];
const brewingShadow = '#60473b';
const bubbleShapes = (color, offset = 0) => bubbles.map(([cx, cy, r]) =>
    `  <circle cx="${cx + offset}" cy="${cy + offset}" r="${r}" fill="${color}"/>`);
write('brewing_stand/workstation', 176, brewingHeight,
    face(1, 0, {width: 174, height: brewingHeight, radius: 7, color: '#c8af98', rimColor: '#e6d1bc',
        outline: '#251c18', ledgeColor: '#937664'}),
    // Cast the meter shadows once, behind both the idle shapes and the clipped active fills.
    rect(leftBottleCenter - 8, fuelY + 1, 18, 4, 2, brewingShadow),
    rect(leftBottleCenter - 9, fuelY, 18, 4, 2, '#89715f'),
    `  <g transform="translate(${leftBottleCenter - 6} 14)">`,
    ...bubbleShapes(brewingShadow, 1), ...bubbleShapes('#9b7c68'), '  </g>', ...brewingWells);
write('brewing_stand/fuel', 18, 4, rect(0, 0, 18, 4, 2, '#f4bc68'));
write('brewing_stand/bubbles', 12, 29, ...bubbleShapes('#fff2db'));

for (const [kind, inputX, resultX, faceColor, faceRim, gridRim, well, alternate, divider] of [
    ['crafting_table', 30, 124, '#b4b5b7', '#dadbdd', '#e0e0e2', '#888b8e', '#989b9e', '#aaadaf'],
    ['crafter', 26, 134, '#b99d99', '#dfc7c2', '#dbc2bc', '#887770', '#978480', '#ae9791'],
]) {
    const grid = slots.generate(slots.layout('custom', {width: 176, height: 76, x: inputX, y: 17, columns: 3, rows: 3, pitch: 18}),
        {rim: gridRim, fill: well, alternate, divider, checkerboard: true});
    const resultCenter = resultX + 8;
    write(`${kind}/workstation`, 176, 76,
        face(1, 0, {width: 174, height: 76, radius: 7, color: faceColor, rimColor: faceRim, outline: '#211c1c'}),
        grid.group, rect(resultCenter - 13, 30, 26, 26, 5, gridRim), rect(resultCenter - 12, 31, 24, 24, 4, well));
}
write('crafter/disabled_slot', 18, 18,
    rect(0, 0, 18, 18, 3, '#5d4847'), rect(1, 1, 16, 16, 2, '#3b2c2c'));

const dispenserLayout = slots.layout('custom', {width: 176, height: 166, x: 62, y: 17, columns: 3, rows: 3, pitch: 18});
const dispenserFace = standardGridFace(dispenserLayout, {header: 10, color: '#aaa38a', rimColor: '#d3cbb0',
    outline: '#25221b', ledgeColor: '#716b59'});
const dispenserGrid = slots.generate(dispenserLayout,
    {rim: '#d6cfb5', fill: '#686352', alternate: '#79745f', divider: '#8e886f', checkerboard: true});
write('dispenser/workstation', dispenserLayout.width, dispenserFace.bottom, dispenserFace.group, dispenserGrid.group);

const enchantChoice = {y: 14, width: 108, height: 19, rows: 3, topInset: 1}; // Vanilla choice stack with an art-only top inset.
const enchantBorder = 1, enchantLedge = 2;
const enchantingHeight = enchantChoice.y + enchantChoice.rows * enchantChoice.height + STANDARD_GRID_MARGIN
    + 2 * enchantBorder + enchantLedge;
const enchantSlots = slots.layout('custom', {width: 176, height: enchantingHeight, x: 15, y: 47, columns: 2, rows: 1, pitch: 20});
const enchantWell = slots.generate(enchantSlots, {rim: '#bdaeb8', fill: '#665963', alternate: '#665963',
    divider: '#bdaeb8', checkerboard: false, joinSpacedSlots: true});
write('enchanting_table/workstation', 176, enchantingHeight,
    face(1, 0, {width: 174, height: enchantingHeight, radius: 7, border: enchantBorder, ledge: enchantLedge,
        color: '#b7a0ab', outline: '#221a21', rimColor: '#d8c3cd', ledgeColor: '#7c6772'}), enchantWell.group);

for (const [state, color, rimColor, ledgeColor] of [
    ['normal', '#465d5d', '#819e9b', '#354747'],
    ['disabled', '#3c373f', '#55505a', '#302c35'],
    ['highlighted', '#3a716b', '#84c7be', '#2c544f'],
]) {
    // Inset the top by one unit without moving the bottom or changing the click target.
    write(`enchanting_table/choice_${state}`, enchantChoice.width, enchantChoice.height,
        face(0, enchantChoice.topInset, {width: enchantChoice.width, height: enchantChoice.height - enchantChoice.topInset,
            radius: 4, border: 0.75, ledge: 0.5,
            color, rimColor, ledgeColor, outline: '#201b24'}));
}

const cartographyStyle = {color: '#a4a9be', rimColor: '#cdd1df', outline: '#202331', ledgeColor: '#6c7287'};
const cartographyWell = (cx, cy, size, fill) => [
    rect(cx - size / 2, cy - size / 2, size, size, 4, '#ced2e1'),
    rect(cx - size / 2 + 1, cy - size / 2 + 1, size - 2, size - 2, 3, fill),
];
// Use the standard upper panel size. Its lower outline meets, but does not share, the inventory frame.
write('cartography_table/workstation', 176, 76,
    face(1, 0, {width: 174, height: 76, radius: 7, ...cartographyStyle}),
    ...cartographyWell(23, 23, 20, '#656c83'), ...cartographyWell(23, 60, 20, '#656c83'),
    ...cartographyWell(153, 47, 24, '#535b73'));

const creativeGrid = (x, y, columns, rows, style) => slots.generate(
    slots.layout('custom', {width: 195, height: 136, x, y, columns, rows, pitch: 18}), style).group;
const creativeFace = face(1, 0, {width: 193, height: 136, radius: 7, color: '#b2b4b7', outline: '#151517', rimColor: '#d5d6d8'});
const creativeHotbarStyle = {...storageStyle, fill: storageStyle.alternate, alternate: storageStyle.fill};
const creativeHotbar = creativeGrid(9, 112, 9, 1, creativeHotbarStyle);
// The trash is two units farther from slot nine than the other native slot intervals.
const creativeHotbarWithTrash = slots.generate(slots.layout('custom', {
    width: 195, height: 136, x: 9, y: 112, columns: 10, rows: 1, pitch: 18,
    columnGaps: [...Array(8).fill(0), 2],
}), {...creativeHotbarStyle, joinSpacedSlots: true, divider: storageStyle.rim,
    cellFill: (_row, col) => col === 9 ? '#805f61' : undefined});
const equipmentStyle = {...storageStyle, fill: '#85898e', checkerboard: false, rimWidth: 0.5};
const armorTop = 6, armorBottom = 33;
const {rimWidth: equipmentRim} = equipmentStyle;
const portraitY = armorTop - 1 - equipmentRim;
const portraitHeight = armorBottom - armorTop + 18 + 2 * equipmentRim;
write('creative_inventory/tab_inventory', 195, 136,
    creativeFace,
    // Match the armor wells' top, bottom, and half-unit rim without moving the vanilla preview.
    rect(72, portraitY, 34, portraitHeight, 3 + equipmentRim, equipmentStyle.rim),
    rect(72 + equipmentRim, portraitY + equipmentRim, 34 - 2 * equipmentRim, portraitHeight - 2 * equipmentRim, 3, '#303338'),
    ...[[35, 20], [54, armorTop], [54, armorBottom], [108, armorTop], [108, armorBottom]].map(([x, y]) =>
        creativeGrid(x, y, 1, 1, equipmentStyle)),
    creativeGrid(9, 54, 9, 3, storageStyle), creativeHotbarWithTrash.group);

for (const search of [false, true]) {
    write(`creative_inventory/tab_${search ? 'item_search' : 'items'}`, 195, 136, creativeFace,
        // Extend the search recess behind the grid far enough to meet its rounded upper-right corner.
        ...(search ? [rect(79, 3, 92, 19, 4, storageStyle.rim), rect(80, 4, 90, 17, 3, '#575b61')] : []),
        creativeGrid(9, 18, 9, 5, storageStyle), creativeHotbar,
        rect(174, 16, 14, 114, 3, storageStyle.rim), rect(175, 17, 12, 112, 2, '#393a40'));
}
for (const [name, color, rimColor] of [
    ['scroller', '#858589', '#c9c8cc'], ['scroller_disabled', '#46454a', '#67666b'],
]) {
    write(`creative_inventory/${name}`, 12, 15,
        face(0, 0, {width: 12, height: 15, radius: 3, border: 0.75, ledge: 1.5,
            color, rimColor, outline: '#151517'}));
}
