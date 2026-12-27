#!/usr/bin/env node
// Generates placeholder pixel art for berry bushes and berry items.
// No dependencies. Usage: node tools/generate_textures.js
// Replace the generated PNGs with hand-made art at any time; this script is only a convenience.

const fs = require('fs');
const path = require('path');
const zlib = require('zlib');

const SIZE = 16;

// ---- PNG encoding ---------------------------------------------------------

function crc32(buf) {
	let c, crc = 0xffffffff;
	for (let n = 0; n < buf.length; n++) {
		c = (crc ^ buf[n]) & 0xff;
		for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1;
		crc = (crc >>> 8) ^ c;
	}
	return (crc ^ 0xffffffff) >>> 0;
}

function chunk(type, data) {
	const len = Buffer.alloc(4);
	len.writeUInt32BE(data.length);
	const body = Buffer.concat([Buffer.from(type, 'ascii'), data]);
	const crc = Buffer.alloc(4);
	crc.writeUInt32BE(crc32(body));
	return Buffer.concat([len, body, crc]);
}

/** pixels: array of SIZE*SIZE entries, each null (transparent) or [r, g, b]. */
function encodePng(pixels) {
	const raw = Buffer.alloc((SIZE * 4 + 1) * SIZE);
	for (let y = 0; y < SIZE; y++) {
		raw[y * (SIZE * 4 + 1)] = 0; // filter: none
		for (let x = 0; x < SIZE; x++) {
			const p = pixels[y * SIZE + x];
			const o = y * (SIZE * 4 + 1) + 1 + x * 4;
			if (p) {
				raw[o] = p[0]; raw[o + 1] = p[1]; raw[o + 2] = p[2]; raw[o + 3] = 255;
			}
		}
	}
	const ihdr = Buffer.alloc(13);
	ihdr.writeUInt32BE(SIZE, 0);
	ihdr.writeUInt32BE(SIZE, 4);
	ihdr[8] = 8;  // bit depth
	ihdr[9] = 6;  // RGBA
	return Buffer.concat([
		Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]),
		chunk('IHDR', ihdr),
		chunk('IDAT', zlib.deflateSync(raw)),
		chunk('IEND', Buffer.alloc(0)),
	]);
}

// ---- Drawing helpers ------------------------------------------------------

/** Small deterministic PRNG so output is identical on every run. */
function rng(seed) {
	let s = seed >>> 0;
	return () => {
		s = (s * 1664525 + 1013904223) >>> 0;
		return s / 4294967296;
	};
}

const LEAVES = [[38, 94, 36], [52, 120, 44], [66, 142, 54], [30, 76, 30]];
const STEM = [86, 60, 34];

function blank() {
	return new Array(SIZE * SIZE).fill(null);
}

function set(img, x, y, c) {
	if (x >= 0 && x < SIZE && y >= 0 && y < SIZE) img[y * SIZE + x] = c;
}

/** Bush sprite: leaf blob of the given height, with `berryCount` berries on top. */
function bushImage(seed, height, halfWidth, berryCount, berry) {
	const rand = rng(seed);
	const img = blank();
	const top = SIZE - height;
	const leafCells = [];
	for (let y = top; y < SIZE; y++) {
		// Wider toward the bottom, ragged edges.
		const t = (y - top) / Math.max(1, height - 1);
		const w = Math.max(1, Math.round(halfWidth * (0.45 + 0.55 * Math.sqrt(t))));
		for (let x = 8 - w; x < 8 + w; x++) {
			if (rand() < 0.12 && (x === 8 - w || x === 8 + w - 1)) continue;
			set(img, x, y, LEAVES[Math.floor(rand() * LEAVES.length)]);
			leafCells.push([x, y]);
		}
	}
	// Short stems at the base.
	set(img, 7, SIZE - 1, STEM);
	set(img, 8, SIZE - 1, STEM);
	// Berries replace some leaf pixels.
	for (let i = 0; i < berryCount && leafCells.length > 0; i++) {
		const [x, y] = leafCells.splice(Math.floor(rand() * leafCells.length), 1)[0];
		if (y >= SIZE - 1) continue;
		set(img, x, y, berry.base);
		set(img, x + 1, y, berry.base);
		set(img, x, y + 1, berry.shade);
		set(img, x + 1, y + 1, berry.shade);
		set(img, x, y, berry.light);
	}
	return img;
}

/** Item sprite: a small cluster of berries with highlights and a leaf. */
function berryItemImage(berry) {
	const img = blank();
	const berries = [[5, 9], [10, 9], [7, 5], [8, 11]];
	for (const [cx, cy] of berries) {
		for (let dy = -2; dy <= 2; dy++) {
			for (let dx = -2; dx <= 2; dx++) {
				if (dx * dx + dy * dy > 5) continue;
				set(img, cx + dx, cy + dy, dy >= 1 ? berry.shade : berry.base);
			}
		}
		set(img, cx - 1, cy - 1, berry.light);
	}
	// Leaf on top.
	set(img, 8, 2, LEAVES[2]);
	set(img, 9, 2, LEAVES[2]);
	set(img, 9, 3, LEAVES[1]);
	set(img, 10, 3, LEAVES[1]);
	set(img, 8, 3, STEM);
	return img;
}

/** Bowl of soup seen from slightly above, with a few berries floating on top. */
function soupItemImage(soup, berry) {
	const img = blank();
	const RIM = [150, 104, 60], BOWL = [112, 76, 42], BOWL_DARK = [84, 56, 30];
	const surface = { 5: [5, 10], 6: [4, 11], 7: [4, 11], 8: [5, 10] };
	for (const [y, [x0, x1]] of Object.entries(surface)) {
		for (let x = x0; x <= x1; x++) set(img, x, Number(y), soup);
		set(img, x0 - 1, Number(y), RIM);
		set(img, x1 + 1, Number(y), RIM);
	}
	for (let x = 5; x <= 10; x++) { set(img, x, 4, RIM); set(img, x, 9, RIM); }
	const body = { 10: [3, 12], 11: [4, 11], 12: [5, 10], 13: [6, 9] };
	for (const [y, [x0, x1]] of Object.entries(body)) {
		for (let x = x0; x <= x1; x++) set(img, x, Number(y), x > 8 ? BOWL_DARK : BOWL);
	}
	for (let x = 3; x <= 12; x++) set(img, x, 9, x === 3 || x === 12 ? RIM : BOWL);
	for (const [x, y] of [[6, 6], [9, 6], [7, 7]]) {
		set(img, x, y, berry.base);
		set(img, x, y - 1, berry.light);
	}
	return img;
}

// ---- Output ----------------------------------------------------------------

const BERRIES = {
	blueberry: { base: [58, 80, 168], shade: [34, 48, 112], light: [140, 170, 230] },
	lingonberry: { base: [186, 30, 48], shade: [120, 16, 32], light: [240, 120, 130] },
};

const ASSETS = path.join(__dirname, '..', 'nordicberries', 'src', 'main', 'resources', 'assets', 'nordicberries', 'textures');

function write(rel, img) {
	const file = path.join(ASSETS, rel);
	fs.mkdirSync(path.dirname(file), { recursive: true });
	fs.writeFileSync(file, encodePng(img));
	console.log('wrote', path.relative(process.cwd(), file));
}

for (const [name, berry] of Object.entries(BERRIES)) {
	// stage: [height, halfWidth, berryCount]
	const stages = [[6, 3, 0], [10, 5, 0], [13, 6, 4], [14, 7, 9]];
	stages.forEach(([h, w, n], i) => write(`block/${name}_bush_stage${i}.png`, bushImage(1000 + i, h, w, n, berry)));
	write(`item/${name.replace(/y$/, 'ie')}s.png`, berryItemImage(berry));
}

// Soups: [soup color, berry]. The sweet berry soup uses vanilla-like sweet berry colors.
const SWEET = { base: [196, 56, 56], shade: [140, 36, 36], light: [240, 130, 110] };
const SOUPS = {
	blueberry_soup: [[72, 70, 150], BERRIES.blueberry],
	lingonberry_soup: [[170, 40, 60], BERRIES.lingonberry],
	sweet_berry_soup: [[200, 90, 80], SWEET],
};
for (const [name, [soup, berry]] of Object.entries(SOUPS)) {
	write(`item/${name}.png`, soupItemImage(soup, berry));
}
