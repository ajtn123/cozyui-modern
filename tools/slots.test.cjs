// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const assert = require('node:assert/strict');
const test = require('node:test');
const {generate, layout} = require('./slots.js');

const style = {rim: '#ffffff', fill: '#222222', alternate: '#333333', divider: '#444444'};
const custom = options => layout('custom', {width: 64, height: 64, x: 8, y: 8, columns: 1, rows: 1, ...options});
const rims = ({svg}) => svg.split('\n').filter(line => line.includes(`fill="${style.rim}"`));

test('an isolated slot keeps the same rim at any pitch', () => {
    const baseline = generate(custom({pitch: 18}), style);
    assert.match(rims(baseline)[0], /width="20" height="20"/);
    assert.equal(generate(custom({pitch: 19}), style).svg, baseline.svg);
    assert.equal(generate(custom({pitch: 24}), style).svg, baseline.svg);
});

test('separate wells fit a rim into half the gap on either axis', () => {
    for (const grid of [{rows: 2, pitch: 19}, {columns: 2, columnGaps: [1]}]) {
        const edges = rims(generate(custom(grid), style));
        assert.equal(edges.length, 2);
        for (const edge of edges) assert.match(edge, /width="19" height="19"/);
    }
});

test('joined wells span the gap with a single rim', () => {
    const edges = rims(generate(custom({columns: 2, columnGaps: [1]}), {...style, joinSpacedSlots: true}));
    assert.equal(edges.length, 1);
    assert.match(edges[0], /width="39" height="20"/);
});
