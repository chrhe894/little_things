#!/usr/bin/env node
// Generates the placeholder mod icons (128x128 PNG), one per mod.
// No dependencies. Usage: node tools/generate_icons.js
// Replace the generated PNGs with hand-made art at any time; this script is only a convenience.
//
// Icons are drawn on a 32x32 grid and scaled up 4x, so they keep a blocky pixel-art look.

const fs = require('fs');
const path = require('path');
const zlib = require('zlib');

const GRID = 32;
const SCALE = 4;
const SIZE = GRID * SCALE;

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

/** img: GRID*GRID array, each null (transparent) or [r, g, b]. Scaled up by SCALE. */
function encodePng(img) {
	const stride = SIZE * 4 + 1;
	const raw = Buffer.alloc(stride * SIZE);
	for (let y = 0; y < SIZE; y++) {
		raw[y * stride] = 0;
		for (let x = 0; x < SIZE; x++) {
			const p = img[Math.floor(y / SCALE) * GRID + Math.floor(x / SCALE)];
			const o = y * stride + 1 + x * 4;
			if (p) {
				raw[o] = p[0]; raw[o + 1] = p[1]; raw[o + 2] = p[2]; raw[o + 3] = 255;
			}
		}
	}
	const ihdr = Buffer.alloc(13);
	ihdr.writeUInt32BE(SIZE, 0);
	ihdr.writeUInt32BE(SIZE, 4);
	ihdr[8] = 8;
	ihdr[9] = 6;
	return Buffer.concat([
		Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]),
		chunk('IHDR', ihdr),
		chunk('IDAT', zlib.deflateSync(raw)),
		chunk('IEND', Buffer.alloc(0)),
	]);
}

// ---- Drawing helpers (grid coordinates, pixel centres at +0.5) -----------

function blank() {
	return new Array(GRID * GRID).fill(null);
}

function set(img, x, y, c) {
	if (x >= 0 && x < GRID && y >= 0 && y < GRID) img[y * GRID + x] = c;
}

function fill(img, test, color) {
	for (let y = 0; y < GRID; y++) {
		for (let x = 0; x < GRID; x++) {
			const px = x + 0.5, py = y + 0.5;
			const c = typeof color === 'function' ? color(px, py) : color;
			if (test(px, py)) set(img, x, y, c);
		}
	}
}

const circle = (cx, cy, r) => (x, y) => (x - cx) ** 2 + (y - cy) ** 2 <= r * r;
const ellipse = (cx, cy, rx, ry) => (x, y) => ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1;
const rect = (x0, y0, x1, y1) => (x, y) => x >= x0 && x <= x1 && y >= y0 && y <= y1;

function triangle(ax, ay, bx, by, cx, cy) {
	return (x, y) => {
		const d1 = (x - bx) * (ay - by) - (ax - bx) * (y - by);
		const d2 = (x - cx) * (by - cy) - (bx - cx) * (y - cy);
		const d3 = (x - ax) * (cy - ay) - (cx - ax) * (y - ay);
		const neg = d1 < 0 || d2 < 0 || d3 < 0;
		const pos = d1 > 0 || d2 > 0 || d3 > 0;
		return !(neg && pos);
	};
}

/** Distance from point to line segment, for drawing thick lines. */
function line(ax, ay, bx, by, width) {
	return (x, y) => {
		const dx = bx - ax, dy = by - ay;
		const t = Math.max(0, Math.min(1, ((x - ax) * dx + (y - ay) * dy) / (dx * dx + dy * dy)));
		return Math.hypot(x - (ax + t * dx), y - (ay + t * dy)) <= width / 2;
	};
}

/** Rounded square background with a vertical gradient. */
function background(img, top, bottom, radius) {
	const inside = (x, y) => {
		const cx = Math.max(radius, Math.min(GRID - radius, x));
		const cy = Math.max(radius, Math.min(GRID - radius, y));
		return Math.hypot(x - cx, y - cy) <= radius;
	};
	fill(img, inside, (x, y) => {
		const t = y / GRID;
		return top.map((v, i) => Math.round(v + (bottom[i] - v) * t));
	});
}

/** A shaded berry: base colour, dark rim, bright highlight. */
function berry(img, cx, cy, r, base, dark, light) {
	fill(img, circle(cx, cy, r), (x, y) => (Math.hypot(x - cx, y - cy) > r - 1.1 ? dark : base));
	fill(img, circle(cx - r * 0.35, cy - r * 0.4, Math.max(0.9, r * 0.28)), light);
}

function leaf(img, cx, cy, rx, ry, angle, base, dark) {
	const cos = Math.cos(angle), sin = Math.sin(angle);
	const local = (x, y) => [(x - cx) * cos + (y - cy) * sin, -(x - cx) * sin + (y - cy) * cos];
	fill(img, (x, y) => { const [lx, ly] = local(x, y); return (lx / rx) ** 2 + (ly / ry) ** 2 <= 1; },
		(x, y) => { const [lx, ly] = local(x, y); return Math.abs(ly) < 0.5 && lx > -rx * 0.6 ? dark : base; });
}

// ---- Icons -----------------------------------------------------------------

function nordicBerries() {
	const img = blank();
	background(img, [214, 232, 241], [158, 192, 212], 5);

	const GREEN = [58, 124, 60], GREEN_DARK = [36, 88, 44];
	// Sprig with leaves at the top.
	fill(img, line(16, 14, 16, 6, 1.1), [84, 62, 36]);
	leaf(img, 11.5, 8.5, 4.6, 2.2, -0.5, GREEN, GREEN_DARK);
	leaf(img, 20.5, 8, 4.6, 2.2, 0.5, GREEN, GREEN_DARK);
	leaf(img, 16, 5, 3.2, 1.8, Math.PI / 2, GREEN, GREEN_DARK);

	// Blueberries, front left.
	const BLUE = [64, 88, 178], BLUE_D = [34, 46, 112], BLUE_L = [170, 196, 244];
	berry(img, 10.5, 21, 5.2, BLUE, BLUE_D, BLUE_L);
	berry(img, 17.5, 24, 5, BLUE, BLUE_D, BLUE_L);
	berry(img, 14, 15.5, 4.8, BLUE, BLUE_D, BLUE_L);
	// Little crown dot on the blueberries.
	for (const [x, y] of [[10, 21], [17, 24], [13.5, 15.5]]) set(img, Math.floor(x), Math.floor(y), BLUE_D);

	// Lingonberries, right.
	const RED = [196, 34, 52], RED_D = [118, 16, 34], RED_L = [248, 150, 150];
	berry(img, 23.5, 17, 3.9, RED, RED_D, RED_L);
	berry(img, 25, 23.5, 3.9, RED, RED_D, RED_L);
	berry(img, 20.5, 21, 3.6, RED, RED_D, RED_L);
	return img;
}

function quietPets() {
	const img = blank();
	background(img, [58, 92, 104], [30, 52, 62], 5);

	const FUR = [190, 194, 202], FUR_D = [120, 126, 138], PINK = [226, 140, 150], DARK = [34, 38, 48];
	// Ears.
	fill(img, triangle(6.5, 4, 11.5, 11.5, 5.5, 14), FUR);
	fill(img, triangle(25.5, 4, 20.5, 11.5, 26.5, 14), FUR);
	fill(img, triangle(7.5, 7.5, 10.2, 11.2, 7, 12.4), PINK);
	fill(img, triangle(24.5, 7.5, 21.8, 11.2, 25, 12.4), PINK);
	// Head.
	fill(img, ellipse(16, 17, 11, 9.4), (x, y) => (((x - 16) / 11) ** 2 + ((y - 17) / 9.4) ** 2 > 0.8 ? FUR_D : FUR));
	// Sleepy closed eyes (arcs).
	for (const sx of [-1, 1]) {
		fill(img, line(16 + sx * 3.2, 15.4, 16 + sx * 6.6, 15.4, 1.2), DARK);
		fill(img, line(16 + sx * 3.2, 15.4, 16 + sx * 3.8, 16.4, 1.1), DARK);
		fill(img, line(16 + sx * 6.6, 15.4, 16 + sx * 6, 16.4, 1.1), DARK);
	}
	// Nose and mouth.
	fill(img, triangle(14.6, 18.2, 17.4, 18.2, 16, 19.8), PINK);
	fill(img, line(16, 19.8, 16, 21, 0.9), DARK);
	fill(img, line(16, 21, 14.4, 22, 0.9), DARK);
	fill(img, line(16, 21, 17.6, 22, 0.9), DARK);
	// Whiskers.
	for (const sx of [-1, 1]) {
		fill(img, line(16 + sx * 7.4, 18.6, 16 + sx * 11.4, 17.6, 0.7), FUR_D);
		fill(img, line(16 + sx * 7.4, 20.2, 16 + sx * 11.4, 21, 0.7), FUR_D);
	}

	// Muted speaker, bottom right corner.
	const WHITE = [244, 246, 248], RED = [222, 52, 52];
	fill(img, circle(25.2, 25.6, 5.4), [30, 40, 48]);
	fill(img, rect(22.2, 24, 23.6, 27.2), WHITE);
	fill(img, triangle(23.4, 25.6, 26.6, 22.6, 26.6, 28.6), WHITE);
	fill(img, line(22, 22, 29, 29.2, 1.5), RED);
	return img;
}

const roundRect = (x0, y0, x1, y1, r) => (x, y) => {
	const cx = Math.max(x0 + r, Math.min(x1 - r, x));
	const cy = Math.max(y0 + r, Math.min(y1 - r, y));
	return x >= x0 && x <= x1 && y >= y0 && y <= y1 && Math.hypot(x - cx, y - cy) <= r;
};

/** A potion bottle with a cork, centred on x. */
function bottle(img, cx, top, bodyColor, bodyDark, glow) {
	const GLASS = [214, 232, 240], CORK = [150, 104, 60];
	fill(img, rect(cx - 1.2, top + 2.2, cx + 1.2, top + 6), GLASS);
	fill(img, rect(cx - 1.3, top, cx + 1.3, top + 2.2), CORK);
	fill(img, circle(cx, top + 8.6, 3.4), (x, y) => (Math.hypot(x - cx, y - (top + 8.6)) > 2.4 ? bodyDark : bodyColor));
	fill(img, circle(cx - 1.1, top + 7.6, 0.9), glow);
}

function potionBag() {
	const img = blank();
	background(img, [86, 52, 138], [34, 24, 70], 5);

	// Two potion bottles standing in the bag.
	bottle(img, 11, 3, [214, 54, 66], [136, 28, 44], [255, 168, 172]);
	bottle(img, 21, 4, [60, 150, 224], [32, 88, 150], [170, 214, 250]);

	const LEATHER = [132, 84, 46], LEATHER_L = [166, 112, 66], LEATHER_D = [88, 54, 30];
	const GOLD = [240, 192, 60], GOLD_L = [255, 232, 130], GOLD_D = [170, 120, 24], CLASP = [60, 40, 20];

	// Handle: an arch over the top of the bag, in front of the bottles' necks.
	fill(img, (x, y) => y < 14.5 && Math.hypot(x - 16, y - 14.5) <= 5.2 && Math.hypot(x - 16, y - 14.5) >= 3.8, LEATHER_D);

	// Body, lit from the left.
	fill(img, roundRect(4.5, 14, 27.5, 28, 3.5), (x, y) => {
		if (x < 8) return LEATHER_L;
		if (x > 24) return LEATHER_D;
		return LEATHER;
	});
	// Stitching.
	for (let x = 7; x < 26; x += 3) set(img, Math.floor(x), 26, [196, 150, 100]);

	// Gold frame along the top with a clasp.
	fill(img, roundRect(3.5, 12, 28.5, 16.5, 1.5), (x, y) => (y < 13.6 ? GOLD_L : y > 15 ? GOLD_D : GOLD));
	fill(img, rect(14.2, 15.5, 17.8, 20), CLASP);
	fill(img, circle(16, 19.6, 1.3), GOLD);
	return img;
}

function cardAlbums() {
	const img = blank();
	background(img, [62, 104, 70], [24, 46, 30], 5);
	const RED = [176, 40, 40], RED_D = [108, 20, 20], RED_L = [214, 80, 70];
	const PAGES = [240, 232, 212], PAGE_LINE = [198, 188, 166];
	const GOLD = [236, 190, 66], GOLD_D = [168, 120, 30];
	const PAPER = [246, 238, 216], GREEN_EDGE = [60, 140, 52], GREEN_D = [28, 76, 26];
	// The album: a red book with page edges on the right and a golden card on the cover.
	fill(img, rect(5, 6, 19, 27), (x, y) => (x < 8 ? RED_D : y < 7 ? RED_L : RED));
	fill(img, rect(20, 7, 21, 27), (x, y) => (y % 2 === 0 ? PAGE_LINE : PAGES));
	fill(img, rect(10, 11, 16, 20), GOLD);
	fill(img, rect(11, 12, 15, 19), GOLD_D);
	fill(img, rect(11.5, 12.5, 14.5, 18.5), PAPER);
	// A card leaning against the album, with a green edge and a small apple.
	const card = (x, y) => {
		const u = (x - 22) * Math.cos(0.25) + (y - 17) * Math.sin(0.25);
		const v = -(x - 22) * Math.sin(0.25) + (y - 17) * Math.cos(0.25);
		return [u, v];
	};
	fill(img, (x, y) => { const [u, v] = card(x, y); return Math.abs(u) <= 5.5 && Math.abs(v) <= 8; }, GREEN_D);
	fill(img, (x, y) => { const [u, v] = card(x, y); return Math.abs(u) <= 4.6 && Math.abs(v) <= 7.1; }, GREEN_EDGE);
	fill(img, (x, y) => { const [u, v] = card(x, y); return Math.abs(u) <= 3.6 && Math.abs(v) <= 6.1; }, PAPER);
	fill(img, (x, y) => { const [u, v] = card(x, y); return Math.hypot(u, v) <= 2.4; }, [204, 44, 44]);
	fill(img, (x, y) => { const [u, v] = card(x, y); return Math.hypot(u + 0.8, v + 0.9) <= 0.8; }, [250, 150, 140]);
	return img;
}
// ---- Output ----------------------------------------------------------------

const ROOT = path.join(__dirname, '..');
const ICONS = {
	nordicberries: nordicBerries,
	quietpets: quietPets,
	potionbag: potionBag,
	cardalbums: cardAlbums,
};

for (const [mod, draw] of Object.entries(ICONS)) {
	const file = path.join(ROOT, mod, 'src', 'main', 'resources', 'assets', mod, 'icon.png');
	fs.mkdirSync(path.dirname(file), { recursive: true });
	fs.writeFileSync(file, encodePng(draw()));
	console.log('wrote', path.relative(process.cwd(), file));
}
