#!/usr/bin/env node
// Generates placeholder GUI textures. No dependencies. Usage: node tools/generate_gui.js
// Replace the generated PNGs with hand-made art at any time; this script is only a convenience.
//
// The Potion Bag screen is 176 x 186 pixels, laid out like a vanilla chest with 4 rows:
//   - a 4 by 4 grid of bag cells, centred, whose first cell is at (53, 18)
//   - the player inventory below it, at (8, 103) and the hotbar at (8, 161)
// These positions must match PotionBagScreen and PotionBagMenu.

const fs = require('fs');
const path = require('path');
const zlib = require('zlib');

const TEXTURE_SIZE = 256;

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

/** pixels: width*height array, each null (transparent) or [r, g, b]. */
function encodePng(width, height, pixels) {
	const stride = width * 4 + 1;
	const raw = Buffer.alloc(stride * height);
	for (let y = 0; y < height; y++) {
		raw[y * stride] = 0;
		for (let x = 0; x < width; x++) {
			const p = pixels[y * width + x];
			const o = y * stride + 1 + x * 4;
			if (p) {
				raw[o] = p[0]; raw[o + 1] = p[1]; raw[o + 2] = p[2]; raw[o + 3] = 255;
			}
		}
	}
	const ihdr = Buffer.alloc(13);
	ihdr.writeUInt32BE(width, 0);
	ihdr.writeUInt32BE(height, 4);
	ihdr[8] = 8;
	ihdr[9] = 6;
	return Buffer.concat([
		Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]),
		chunk('IHDR', ihdr),
		chunk('IDAT', zlib.deflateSync(raw)),
		chunk('IEND', Buffer.alloc(0)),
	]);
}

// ---- Drawing in the vanilla GUI style -------------------------------------

const PANEL = [198, 198, 198];
const WHITE = [255, 255, 255];
const SHADOW = [85, 85, 85];
const BLACK = [0, 0, 0];
const SLOT_FILL = [139, 139, 139];
const SLOT_DARK = [55, 55, 55];

const img = new Array(TEXTURE_SIZE * TEXTURE_SIZE).fill(null);

function set(x, y, c) {
	if (x >= 0 && x < TEXTURE_SIZE && y >= 0 && y < TEXTURE_SIZE) img[y * TEXTURE_SIZE + x] = c;
}

function rect(x0, y0, w, h, c) {
	for (let y = y0; y < y0 + h; y++) for (let x = x0; x < x0 + w; x++) set(x, y, c);
}

/** A raised panel with a black outline, white highlight (top left) and grey shadow (bottom right). */
function panel(x0, y0, w, h) {
	rect(x0, y0, w, h, PANEL);
	rect(x0 + 1, y0 + 1, w - 2, 1, WHITE);            // top highlight
	rect(x0 + 1, y0 + 1, 1, h - 2, WHITE);            // left highlight
	rect(x0 + 2, y0 + h - 2, w - 3, 1, SHADOW);       // bottom shadow
	rect(x0 + w - 2, y0 + 2, 1, h - 3, SHADOW);       // right shadow
	rect(x0 + 1, y0, w - 2, 1, BLACK);                // outline
	rect(x0 + 1, y0 + h - 1, w - 2, 1, BLACK);
	rect(x0, y0 + 1, 1, h - 2, BLACK);
	rect(x0 + w - 1, y0 + 1, 1, h - 2, BLACK);
	// Cut corners
	set(x0, y0, null); set(x0 + w - 1, y0, null); set(x0, y0 + h - 1, null); set(x0 + w - 1, y0 + h - 1, null);
}

/** An inset 18 x 18 slot whose 16 x 16 item area starts at (x, y). */
function slot(x, y) {
	rect(x - 1, y - 1, 18, 18, SLOT_FILL);
	rect(x - 1, y - 1, 17, 1, SLOT_DARK);     // top
	rect(x - 1, y - 1, 1, 17, SLOT_DARK);     // left
	rect(x, y + 16, 17, 1, WHITE);            // bottom
	rect(x + 16, y, 1, 17, WHITE);            // right
}

const WIDTH = 176;
const HEIGHT = 186;

panel(0, 0, WIDTH, HEIGHT);

// Bag grid, 4 by 4.
for (let row = 0; row < 4; row++) {
	for (let column = 0; column < 4; column++) {
		slot(53 + column * 18, 18 + row * 18);
	}
}
// Inventory 3 by 9 and hotbar 1 by 9.
for (let row = 0; row < 3; row++) {
	for (let column = 0; column < 9; column++) {
		slot(8 + column * 18, 103 + row * 18);
	}
}
for (let column = 0; column < 9; column++) {
	slot(8 + column * 18, 161);
}

const file = path.join(__dirname, '..', 'potionbag', 'src', 'main', 'resources', 'assets', 'potionbag', 'textures', 'gui', 'potion_bag.png');
fs.mkdirSync(path.dirname(file), { recursive: true });
fs.writeFileSync(file, encodePng(TEXTURE_SIZE, TEXTURE_SIZE, img));
console.log('wrote', path.relative(process.cwd(), file));
