#!/usr/bin/env node
// Generates the card item model and the placeholder card frame textures for Card Albums.
// No dependencies. Usage: node tools/generate_cards.js <path to the vanilla assets folder>
// The vanilla assets folder is the "assets" folder inside the Minecraft client jar (unzipped), for example /tmp/mcj/assets.
//
// The card item model chooses the picture from the card component: a mob card shows the mob's spawn egg (in screens the
// mod draws the 3D mob instead), a food card the food. Each picture is drawn over a card frame (red edge for the Bestiary, green for the Pantry). The list of mobs is every
// "<mob>_spawn_egg" item of the game; the foods are the 40 of "A Balanced Diet", in the same order as CardLists.java.
const fs = require('fs');
const path = require('path');
const zlib = require('zlib');

const SIZE = 16;
const VANILLA = process.argv[2];
if (!VANILLA || !fs.existsSync(path.join(VANILLA, 'minecraft', 'items'))) {
	console.error('Usage: node tools/generate_cards.js <vanilla assets folder>');
	process.exit(1);
}
const OUT = path.join(__dirname, '..', 'cardalbums', 'src', 'main', 'resources', 'assets', 'cardalbums');

const FOODS = [
	'apple', 'mushroom_stew', 'bread', 'porkchop', 'cooked_porkchop', 'golden_apple', 'enchanted_golden_apple', 'cod',
	'salmon', 'tropical_fish', 'pufferfish', 'cooked_cod', 'cooked_salmon', 'cookie', 'melon_slice', 'beef', 'cooked_beef',
	'chicken', 'cooked_chicken', 'rotten_flesh', 'spider_eye', 'carrot', 'potato', 'baked_potato', 'poisonous_potato',
	'golden_carrot', 'pumpkin_pie', 'rabbit', 'cooked_rabbit', 'rabbit_stew', 'mutton', 'cooked_mutton', 'chorus_fruit',
	'beetroot', 'beetroot_soup', 'dried_kelp', 'suspicious_stew', 'sweet_berries', 'honey_bottle', 'glow_berries',
];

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
function encodePng(pixels) {
	const raw = Buffer.alloc((SIZE * 4 + 1) * SIZE);
	for (let y = 0; y < SIZE; y++) {
		raw[y * (SIZE * 4 + 1)] = 0;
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
	ihdr[8] = 8;
	ihdr[9] = 6;
	return Buffer.concat([
		Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]),
		chunk('IHDR', ihdr),
		chunk('IDAT', zlib.deflateSync(raw)),
		chunk('IEND', Buffer.alloc(0)),
	]);
}

// ---- The card frame -------------------------------------------------------
// A card filling the square: a coloured edge, a darker outline, and a parchment face. The picture covers the middle.
function frame(edge, dark) {
	const paper = [236, 224, 196];
	const paperShade = [214, 198, 166];
	const img = new Array(SIZE * SIZE).fill(null);
	for (let y = 0; y < SIZE; y++) {
		for (let x = 0; x < SIZE; x++) {
			const border = x === 0 || y === 0 || x === SIZE - 1 || y === SIZE - 1;
			const inner = x === 1 || y === 1 || x === SIZE - 2 || y === SIZE - 2;
			const corner = (x === 0 || x === SIZE - 1) && (y === 0 || y === SIZE - 1);
			if (corner) continue;
			if (border) img[y * SIZE + x] = dark;
			else if (inner) img[y * SIZE + x] = edge;
			else img[y * SIZE + x] = (x + y) % 5 === 0 ? paperShade : paper;
		}
	}
	return img;
}

function writeFile(rel, content) {
	const file = path.join(OUT, rel);
	fs.mkdirSync(path.dirname(file), { recursive: true });
	fs.writeFileSync(file, content);
}

writeFile('textures/item/card_bestiary.png', encodePng(frame([178, 40, 40], [96, 20, 20])));
writeFile('textures/item/card_pantry.png', encodePng(frame([60, 140, 52], [28, 76, 26])));
for (const album of ['bestiary', 'pantry']) {
	writeFile(`models/item/card_${album}.json`, JSON.stringify({
		parent: 'minecraft:item/generated',
		textures: { layer0: `cardalbums:item/card_${album}` },
	}, null, 2) + '\n');
}

// ---- The albums -------------------------------------------------------------
// The vanilla book texture, recoloured: the leather cover becomes red (Bestiary) or green (Pantry), keeping its shading,
// and the pages stay as they are. So the albums have exactly the shape and look of a book.

/** Reads a 16x16 PNG (palette or RGBA, not interlaced) into SIZE*SIZE entries of [r, g, b, a] or null. */
function decodePng(file) {
	const buf = fs.readFileSync(file);
	let pos = 8, width = 0, height = 0, type = 0, depth = 0, palette = null, alpha = null;
	const idat = [];
	while (pos < buf.length) {
		const len = buf.readUInt32BE(pos);
		const name = buf.toString('ascii', pos + 4, pos + 8);
		const data = buf.subarray(pos + 8, pos + 8 + len);
		if (name === 'IHDR') {
			width = data.readUInt32BE(0); height = data.readUInt32BE(4); depth = data[8]; type = data[9];
		} else if (name === 'PLTE') palette = data;
		else if (name === 'tRNS') alpha = data;
		else if (name === 'IDAT') idat.push(data);
		pos += 12 + len;
	}
	if (width !== SIZE || height !== SIZE || depth !== 8 || (type !== 3 && type !== 6)) {
		throw new Error(`Unsupported PNG ${file}: ${width}x${height} depth ${depth} type ${type}`);
	}
	const bpp = type === 6 ? 4 : 1;
	const raw = zlib.inflateSync(Buffer.concat(idat));
	const stride = width * bpp;
	const out = Buffer.alloc(stride * height);
	for (let y = 0; y < height; y++) {
		const filter = raw[y * (stride + 1)];
		for (let i = 0; i < stride; i++) {
			const v = raw[y * (stride + 1) + 1 + i];
			const a = i >= bpp ? out[y * stride + i - bpp] : 0;
			const b = y > 0 ? out[(y - 1) * stride + i] : 0;
			const c = i >= bpp && y > 0 ? out[(y - 1) * stride + i - bpp] : 0;
			let r = v;
			if (filter === 1) r = v + a;
			else if (filter === 2) r = v + b;
			else if (filter === 3) r = v + ((a + b) >> 1);
			else if (filter === 4) {
				const p = a + b - c, pa = Math.abs(p - a), pb = Math.abs(p - b), pc = Math.abs(p - c);
				r = v + (pa <= pb && pa <= pc ? a : pb <= pc ? b : c);
			}
			out[y * stride + i] = r & 0xff;
		}
	}
	const pixels = [];
	for (let i = 0; i < width * height; i++) {
		let rgba;
		if (type === 6) rgba = [out[i * 4], out[i * 4 + 1], out[i * 4 + 2], out[i * 4 + 3]];
		else {
			const k = out[i];
			rgba = [palette[k * 3], palette[k * 3 + 1], palette[k * 3 + 2], alpha && k < alpha.length ? alpha[k] : 255];
		}
		pixels.push(rgba[3] === 0 ? null : rgba);
	}
	return pixels;
}

/** The pixels of the cover: coloured (the pages are light and nearly grey). */
function isCover([r, g, b]) {
	const max = Math.max(r, g, b), min = Math.min(r, g, b);
	return max - min > 24 && max < 235;
}

function recolourBook(book, target) {
	const covers = book.filter(p => p && isCover(p));
	const lum = ([r, g, b]) => 0.299 * r + 0.587 * g + 0.114 * b;
	const average = covers.reduce((sum, p) => sum + lum(p), 0) / covers.length;
	return book.map(p => {
		if (!p || !isCover(p)) return p;
		const k = lum(p) / average;
		return target.map(v => Math.max(0, Math.min(255, Math.round(v * k))));
	});
}

const book = decodePng(path.join(VANILLA, 'minecraft', 'textures', 'item', 'book.png'));
writeFile('textures/item/bestiary.png', encodePng(recolourBook(book, [176, 40, 38])));
writeFile('textures/item/pantry.png', encodePng(recolourBook(book, [58, 138, 50])));
for (const name of ['bestiary', 'pantry']) {
	writeFile(`models/item/${name}.json`, JSON.stringify({
		parent: 'minecraft:item/generated',
		textures: { layer0: `cardalbums:item/${name}` },
	}, null, 2) + '\n');
	writeFile(`items/${name}.json`, JSON.stringify({
		model: { type: 'minecraft:model', model: `cardalbums:item/${name}` },
	}, null, 2) + '\n');
}

// ---- The item model --------------------------------------------------------
function vanillaModel(item) {
	const file = path.join(VANILLA, 'minecraft', 'items', item + '.json');
	return JSON.parse(fs.readFileSync(file, 'utf8')).model;
}
function card(album, id, picture) {
	return {
		when: `${album}/minecraft:${id}`,
		model: {
			type: 'minecraft:composite',
			models: [{ type: 'minecraft:model', model: `cardalbums:item/card_${album}` }, picture],
		},
	};
}

const cases = [];
const eggs = fs.readdirSync(path.join(VANILLA, 'minecraft', 'items'))
	.filter(f => f.endsWith('_spawn_egg.json'))
	.map(f => f.slice(0, -'_spawn_egg.json'.length))
	.sort();
// A mob card in a screen (inventory, hotbar, chest) is only the frame: the mod draws the 3D mob over it. Everywhere
// else (in the hand, on the ground, in an item frame) it shows the spawn egg on the frame.
for (const mob of eggs) {
	const withEgg = card('bestiary', mob, vanillaModel(mob + '_spawn_egg'));
	cases.push({
		when: withEgg.when,
		model: {
			type: 'minecraft:select',
			property: 'minecraft:display_context',
			cases: [{ when: 'gui', model: { type: 'minecraft:model', model: 'cardalbums:item/card_bestiary' } }],
			fallback: withEgg.model,
		},
	});
}
for (const food of FOODS) {
	cases.push(card('pantry', food, vanillaModel(food)));
}
writeFile('items/card.json', JSON.stringify({
	model: {
		type: 'minecraft:select',
		property: 'minecraft:component',
		component: 'cardalbums:card',
		cases,
		fallback: { type: 'minecraft:model', model: 'cardalbums:item/card_bestiary' },
	},
}, null, 2) + '\n');
fs.writeFileSync(path.join(__dirname, '_cards_done.txt'), `${eggs.length} mobs, ${FOODS.length} foods\n`);
