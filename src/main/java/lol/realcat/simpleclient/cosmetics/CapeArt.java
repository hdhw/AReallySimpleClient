package lol.realcat.simpleclient.cosmetics;

import static lol.realcat.simpleclient.cosmetics.Paint.*;

import java.awt.image.BufferedImage;

/** Paints the built-in capes: 40x64 pixels, with 32 frames side by side when they move. */
final class CapeArt {
	static final int W = 40, H = 64, FRAMES = 32;
	private static final double TAU = Math.PI * 2;
	private static final String[] PAW = {
			"...X..X...", "..XX..XX..", "X.XX..XX.X", "XX......XX", "XX.XXXX.XX", "..XXXXXX..", ".XXXXXXXX.", ".XXXXXXXX.", "..XX..XX.."};

	interface Art {
		/** {@code t} runs from 0 to 1 over the loop, so whatever it moves has to end where it began. */
		int at(int x, int y, double t);
	}

	private CapeArt() {}

	static BufferedImage paint(int frames, Art art) {
		BufferedImage image = new BufferedImage(W * frames, H, BufferedImage.TYPE_INT_ARGB);
		for (int f = 0; f < frames; f++) for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) {
			int rgb = art.at(x, y, f / (double) frames);
			// A soft hem makes the cape read as cloth instead of a sticker.
			if (x == 0 || x == W - 1 || y == H - 1) rgb = shade(rgb, 0.72);
			else if (x == 1 || x == W - 2 || y == H - 2) rgb = shade(rgb, 1.08);
			image.setRGB(f * W + x, y, 0xFF000000 | rgb);
		}
		return image;
	}

	/** Adds twinkling stars on top of a sky colour. */
	private static int stars(int sky, int x, int y, double t, double amount, int seed) {
		double h = hash(x + seed * 101, y);
		if (h > 1 - amount) return mix(sky, 0xFFFFFF, 0.55 + 0.45 * Math.sin((t * (1 + (int) (h * 9973) % 3) + h * 71) * TAU));
		// Bigger stars get a small cross.
		for (int[] n : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) if (hash(x + n[0] + seed * 101, y + n[1]) > 1 - amount * 0.18) return mix(sky, 0xDCE6FF, 0.35);
		return sky;
	}

	static Art midnight(int main) {
		return (x, y, t) -> {
			double moon = Math.hypot(x - 27, y - 15), bite = Math.hypot(x - 31, y - 12);
			if (moon < 8.5 && bite > 7) return shade(0xFFF3D6, 1 - Math.max(0, moon - 6) * 0.05);
			int sky = ramp(y / (double) H, shade(main, 0.25), shade(main, 0.6), main);
			sky = mix(sky, 0xFFF3D6, Math.max(0, 0.28 - moon * 0.013));
			double hill = 54 + Math.sin(x / 5.0) * 2.5 + Math.sin(x / 11.0 + 1) * 2;
			return y > hill ? shade(main, y > hill + 4 ? 0.16 : 0.28) : stars(sky, x, y, t, 0.03, 1);
		};
	}

	static Art sunset(int main) {
		return (x, y, t) -> {
			int sky = ramp(y / 40.0, 0x3A2466, shade(main, 0.62), main, 0xFFD08A);
			double sun = Math.hypot(x - 20, y - 34);
			if (y < 40) {
				if (sun < 11) return mix(0xFFF6D0, 0xFFC36B, (y - 23) / 17.0);
				double cloud = noise(x / 7.0 + 9, y / 2.6, 64);
				return cloud > 0.72 ? mix(sky, 0xFFE2C4, 0.45) : mix(sky, 0xFFE9B0, Math.max(0, 0.4 - (sun - 11) * 0.04));
			}
			double depth = (y - 40) / 24.0, ripple = Math.sin((y * 0.9 - t * 4) * TAU / 4 + x * 0.35) + Math.sin(x * 0.7 + t * TAU + y);
			boolean glint = Math.abs(x - 20 + ripple * 1.5) < 9 - depth * 4 && ripple > -0.4;
			return glint ? mix(0xFFE9B0, main, depth) : ramp(depth, shade(main, 0.62), 0x3A2466, 0x20143F);
		};
	}

	/** A cat filling the whole cloth. It blinks, and looks around. */
	static Art catFace(int main) {
		return (x, y, t) -> {
			double dx = x - 19.5, side = Math.abs(dx), ear = 14 - Math.abs(side - 12) * 1.9;
			if (y < 24 && 24 - y > ear + 4) return shade(0xFFC9A3, 0.8 + y * 0.012);
			int fur = shade(main, 1.12 - y * 0.006 + hash(x, y) * 0.06);
			if (y < 22 && 22 - y < ear - 2 && side > 9 && side < 15) return 0xFF9DB0;
			if (y < 31 && y > 18 && (side < 1 || side > 3.4 && side < 5 && y > 21)) fur = shade(main, 0.6);
			double shut = t > 0.44 && t < 0.5 || t > 0.56 && t < 0.62 ? 0.12 : 1, look = Math.sin(t * TAU) * 2.4;
			double eye = Math.hypot((side - 9.5) / 5.4, (y - 36) / (5.6 * shut));
			if (eye < 1) return shut < 1 ? 0x1C1622 : Math.hypot(side - 9.5 - 2 * Math.signum(dx) * look / 2, (y - 36) / 2.4) < 1.8 ? 0x17131C : Math.hypot(dx - Math.signum(dx) * 9.5 + 2.4, y - 33.5) < 1.3 ? 0xFFFFFF : mix(0xD8F26A, 0x6FBF4A, (y - 31) / 10.0);
			if (eye < 1.22) return shade(main, 0.5);
			if (y >= 43 && y < 46 && side < 3.2 - (y - 43)) return 0xFF8FA3;
			double smile = Math.abs(Math.hypot(side - 3.4, y - 47) - 3.4);
			if (y > 46 && smile < 0.75 || side < 0.6 && y >= 46 && y < 48) return shade(main, 0.32);
			if (side > 9 && side < 19 && (y == 45 + (int) (side * 0.1) || y == 49 + (int) (side * 0.22))) return 0xF4EEF6;
			return Math.hypot(dx / 9, (y - 49) / 6.5) < 1 ? shade(main, 1.75) : fur;
		};
	}

	/** A ball of yarn that rolls back and forth and leaves its thread behind. */
	static Art yarn(int main) {
		return (x, y, t) -> {
			double cx = 19.5 + Math.sin(t * TAU) * 8, dx = x - cx, dy = y - 41, r = Math.hypot(dx, dy), turn = Math.sin(t * TAU) * 8 / 10.5;
			if (r < 10.5) {
				double u = dx * Math.cos(turn) + dy * Math.sin(turn), v = dy * Math.cos(turn) - dx * Math.sin(turn);
				double thread = u + v > 3 ? Math.sin((u - v) * 1.7) : u < -2 ? Math.sin((v + u * 0.3) * 1.9) : Math.sin((u * 0.4 + v * 0.8 + 3) * 2);
				return shade(main, (thread > 0 ? 1.12 : 0.82) * (1.18 - Math.hypot(dx + 3, dy + 4) * 0.03));
			}
			if (y > 51) return shade(0x5B4668, y == 52 ? 1.3 : 1 - (y - 52) * 0.02 + ((x + y * 3) % 9 == 0 ? 0.12 : 0));
			double line = 50 - Math.sin(x * 0.55) * 1.2;
			if (x < cx && Math.abs(y - line) < 0.8) return main;
			int cell = Math.floorMod(x + (y / 12 % 2) * 7, 14), row = y % 12;
			return (cell == 3 || cell == 7) && row == 3 || cell > 2 && cell < 8 && row > 3 && row < 7 && !(row == 6 && (cell == 3 || cell == 7)) ? 0x4A3A5C : shade(0x3B2E4C, 1 + y * 0.004);
		};
	}

	static Art paw(int main) {
		return (x, y, t) -> {
			int px = Math.floorDiv(x - 5, 3), py = Math.floorDiv(y - 16, 3);
			boolean ink = px >= 0 && py >= 0 && px < 10 && py < PAW.length && PAW[py].charAt(px) == 'X';
			if (ink) return shade(0x3A2218, 1 + (y - 16) * 0.004);
			if (x < 4 || x >= W - 4 || y >= H - 5) return (x + y) % 6 < 3 ? shade(main, 0.75) : shade(main, 0.85);
			// Little prints walking down the cloth.
			int cell = Math.floorMod(x + (y / 16 % 2) * 10, 20), row = y % 16;
			boolean small = Math.hypot(cell - 9.5, row - 9) < 1.8 || row == 5 && (cell == 8 || cell == 11) || row == 6 && (cell == 6 || cell == 13);
			return small && (y < 14 || y > 46) ? shade(main, 0.86) : shade(main, 1.12 - y * 0.0035);
		};
	}

	static Art calico(int main) {
		return (x, y, t) -> {
			double a = Math.sin(x / 6.0 + Math.sin(y / 9.0) * 2) + Math.cos(y / 7.0 + x / 15.0);
			double fur = (noise(x / 1.2, y / 4.0, 64) - 0.5) * 0.16;
			return shade(a > 0.9 ? main : a < -0.9 ? 0x3A3036 : 0xF6EEE3, 0.98 + fur);
		};
	}

	static Art aurora(int main) {
		return (x, y, t) -> {
			int sky = stars(mix(0x060E22, 0x12304A, y / (double) H), x, y, t, 0.018, 3);
			for (int i = 0; i < 3; i++) {
				double centre = 17 + i * 9 + Math.sin(x / 6.5 + i * 2 + t * TAU) * 5 + Math.sin(x / 3.5 - t * TAU + i) * 1.6, d = y - centre;
				double band = d > 0 ? Math.exp(-d * d / 9) : Math.exp(d / 8.5);
				band *= 0.6 + 0.4 * Math.sin(x * 0.9 + i + t * TAU * 2);
				sky = mix(sky, i == 1 ? main : i == 0 ? 0x9A7BFF : shade(main, 1.3), Math.max(0, band * 0.75));
			}
			int tree = Math.floorMod(x + 3, 9);
			double top = 51 + hash((x + 3) / 9, 5) * 6;
			boolean pine = y > top && Math.abs(tree - 4) < (y - top) % 5 * 0.7 + (y - top) * 0.12;
			return pine || y > 60 ? 0x050B16 : sky;
		};
	}

	static Art galaxy(int main) {
		return (x, y, t) -> {
			double dx = (x - 20) * 1.15, dy = (y - 30) * 0.8, r = Math.hypot(dx, dy), a = Math.atan2(dy, dx);
			double arm = 0.5 + 0.5 * Math.sin(a * 2 + r * 0.42 - t * TAU), cloud = noise(x / 5.0, y / 5.0, 64);
			double glow = Math.exp(-r / 13) * (0.35 + arm * 0.95) + (cloud - 0.5) * 0.18;
			int c = ramp(glow * 1.25, 0x07061A, shade(main, 0.35), main, 0xFF9AD5, 0xFFF3E0);
			return r < 3 ? 0xFFF8EA : stars(c, x, y, t, 0.045, 7);
		};
	}

	static Art lava(int main) {
		return (x, y, t) -> {
			double n = noise(x / 6.0, (y - t * 64) / 8.0, 8) * 0.65 + noise(x / 2.8 + 40, (y - t * 128) / 4.0, 16) * 0.35;
			double crust = Math.abs(n - 0.5) * 2 + (H - y) / 260.0;
			if (crust > 0.34) return shade(0x2B1216, 0.8 + noise(x / 2.0, (y - t * 64) / 2.0, 32) * 0.35);
			return ramp(crust / 0.34, 0xFFF0A8, 0xFFB53A, main, shade(main, 0.45));
		};
	}

	static Art ocean(int main) {
		return (x, y, t) -> {
			int c = ramp(y / 18.0, 0xBFEFFF, 0xEAFBFF);
			double sun = Math.hypot(x - 30, y - 7);
			if (sun < 4.5) c = 0xFFF3B8;
			for (int i = 0; i < 5; i++) {
				double way = i % 2 == 0 ? 1 : -1, crest = 14 + i * 10 + Math.sin(x / 40.0 * TAU * (1 + i % 2) + way * t * TAU + i * 1.7) * 2.6 + Math.sin(x / 40.0 * TAU * 3 - way * t * TAU + i) * 0.9;
				if (y < crest) break;
				c = y < crest + 1.4 ? 0xFFFFFF : y < crest + 3 && hash(x, i) > 0.45 ? mix(main, 0xFFFFFF, 0.55) : shade(main, 1.35 - i * 0.2 - (y - crest) * 0.012);
			}
			return c;
		};
	}

	static Art sakura(int main) {
		return (x, y, t) -> {
			int c = ramp(y / 64.0, 0xFFF1F3, shade(main, 1.4), main);
			// Petals fall one screen per loop, swaying as they go.
			for (int i = 0; i < 22; i++) {
				double fall = (hash(i, 1) + t * (1 + i % 2)) % 1, px = hash(i, 2) * 40 + Math.sin((t + hash(i, 3)) * TAU) * 3, py = fall * 72 - 4;
				double dx = x - px, dy = y - py, spin = (t + hash(i, 4)) * TAU, u = dx * Math.cos(spin) + dy * Math.sin(spin), v = dy * Math.cos(spin) - dx * Math.sin(spin);
				if (u * u / 4.5 + v * v / 1.6 < 1) c = u > 0.8 ? 0xFFFFFF : shade(main, 0.78 + hash(i, 5) * 0.45);
			}
			double branch = 6 + x * 0.22 + Math.sin(x / 5.0) * 1.5;
			if (Math.abs(y - branch) < 1.7 - x * 0.025 || x > 14 && x < 24 && Math.abs(y - branch - (x - 14) * 0.7) < 0.9) c = 0x5A3440;
			for (int i = 0; i < 9; i++) {
				double bx = 3 + i * 4.3, by = 6 + bx * 0.22 + Math.sin(bx / 5) * 1.5 + (hash(i, 8) - 0.5) * 7, d = Math.hypot(x - bx, y - by), a = Math.atan2(y - by, x - bx);
				if (d < 2.5 + Math.sin(a * 5 + i) * 0.8) c = d < 0.9 ? 0xFFD66B : shade(main, d < 1.9 ? 1.4 : 0.9);
			}
			return c;
		};
	}

	static Art synthwave(int main) {
		return (x, y, t) -> {
			if (y < 38) {
				double sun = Math.hypot(x - 20, y - 26);
				if (sun < 12.5 && !(y > 22 && (y - 22) % 4 < 1 + (y - 22) / 8)) return ramp((y - 13) / 25.0, 0xFFE66B, 0xFF9A5C, main);
				int sky = ramp(y / 38.0, 0x120A2E, 0x341259, shade(main, 0.6));
				double peak = 37 - Math.abs(Math.sin(x * 0.23 + 0.6)) * 7 - hash(x / 2, 9) * 2;
				return x < 11 || x > 29 ? (y > peak ? (y < peak + 1.2 ? 0x5CE1E6 : 0x1B0C3A) : stars(sky, x, y, t, 0.03, 4)) : stars(sky, x, y, t, 0.03, 4);
			}
			double depth = 26.0 / (y - 37), next = 26.0 / (y - 36), column = Math.abs((x - 19.5) * depth / 5.5 % 1);
			boolean line = Math.floor(depth * 1.6 + t * 4) != Math.floor(next * 1.6 + t * 4) && depth < 6 || column < 0.05 * depth + 0.04 || column > 1 - 0.05 * depth;
			return y == 38 ? 0xFFD6F4 : line ? mix(main, 0x5CE1E6, (y - 38) / 40.0) : mix(0x2A0F4D, 0x0D0620, (y - 38) / 26.0);
		};
	}

	static Art snowfall(int main) {
		return (x, y, t) -> {
			int c = ramp(y / 60.0, shade(main, 0.3), shade(main, 0.65), shade(main, 1.15));
			for (int layer = 0; layer < 2; layer++) {
				int width = layer == 0 ? 10 : 14, at = x + layer * 5, tree = at / width;
				double top = (layer == 0 ? 33 : 40) + hash(tree, layer) * 8, half = Math.abs(at % width - width / 2 + 0.5), deep = y - top;
				if (deep > 0 && half < (deep % 6) * 0.62 + deep * 0.1) c = deep % 6 < 1.6 ? 0xF4FAFF : layer == 0 ? mix(0x1F4A4A, main, 0.35) : 0x163A3C;
			}
			double drift = 56 + Math.sin(x / 6.0) * 2;
			if (y > drift) c = shade(0xEAF4FF, 1 - (y - drift) * 0.02);
			for (int i = 0; i < 34; i++) {
				double near = hash(i, 11), py = (hash(i, 12) + t * (near > 0.5 ? 2 : 1)) % 1 * 66 - 1, px = hash(i, 13) * 40 + Math.sin((t + hash(i, 14)) * TAU) * 1.6;
				if (Math.hypot(x - px, y - py) < 0.55 + near * 0.75) c = 0xFFFFFF;
			}
			return c;
		};
	}

	static Art moonCat(int main) {
		return (x, y, t) -> {
			double moon = Math.hypot(x - 20, y - 24);
			int c = moon < 15.5 ? shade(0xFFEFC2, 1.05 - moon * 0.012 - (noise(x / 4.0 + 3, y / 4.0, 64) > 0.68 ? 0.1 : 0))
					: stars(mix(ramp(y / 64.0, shade(main, 0.22), shade(main, 0.7)), 0xFFEFC2, Math.max(0, 0.42 - (moon - 15.5) * 0.035)), x, y, t, 0.02, 5);
			double sway = Math.sin(t * TAU) * 2.4;
			boolean body = Math.hypot((x - 20) / 6.4, (y - 41) / 9.5) < 1, head = Math.hypot((x - 20) / 5.6, (y - 28.5) / 4.8) < 1;
			double ear = Math.abs(Math.abs(x - 19.5) - 3.7);
			boolean ears = y > 19 && y < 26 && ear < (y - 19) * 0.45;
			double tx = 26 + Math.sin((y - 34) / 5.0) * 3 + (48 - y) * 0.14 * sway;
			boolean tail = y > 32 && y < 49 && Math.abs(x - tx) < 1.4;
			boolean roof = y > 48 + Math.abs(x - 20) * 0.28;
			if (roof) return ((x + (y / 4 % 2) * 4) % 8 == 0 || y % 4 == 0) ? shade(main, 0.28) : shade(main, 0.42);
			if (!body && !head && !ears && !tail) return c;
			boolean blink = t > 0.44 && t < 0.52;
			double eye = Math.abs(Math.abs(x - 19.5) - 2.5);
			if (eye < 1.1 && (blink ? y == 28 : y > 26 && y < 30)) return !blink && eye < 0.6 && y == 28 ? 0x2A1B10 : 0xFFD44A;
			return y == 31 && Math.abs(x - 19.5) < 1 ? 0xFF9DB0 : 0x17131F;
		};
	}

	static Art koi(int main) {
		return (x, y, t) -> {
			double light = Math.sin(x * 0.5 + Math.sin(y * 0.3 + t * TAU) * 2) + Math.sin(y * 0.42 - x * 0.2 + t * TAU);
			int c = shade(ramp(y / 64.0, 0x3FB8B8, 0x1F7F93, 0x155A75), light > 1.35 ? 1.3 : 1);
			for (int i = 0; i < 2; i++) {
				double a = (t + i * 0.5) * TAU, cx = 20 + Math.cos(a) * 9.5, cy = 31 + Math.sin(a) * 17, hx = -Math.sin(a) * 9.5, hy = Math.cos(a) * 17, len = Math.hypot(hx, hy);
				hx /= len;
				hy /= len;
				double dx = x - cx, dy = y - cy, along = dx * hx + dy * hy, bend = Math.sin(along * 0.3 - t * TAU * 4) * (7 - along) * 0.12, across = dy * hx - dx * hy - bend;
				double shadow = Math.hypot((along + 1) / 8, (across + 2.5) / 3);
				if (shadow < 1) c = shade(c, 0.75);
				double half = along > -7.5 ? 3 * Math.sqrt(Math.max(0, 1 - Math.pow((along - 1) / 8.5, 2))) : (-6.5 - along) * 0.75;
				boolean fin = Math.abs(along - 2.5 + Math.abs(across) * 0.6) < 1.1 && Math.abs(across) < 5.2;
				if (along > -12 && along < 9.5 && Math.abs(across) < half) {
					double patch = noise(along / 3.2 + i * 7 + 20, across / 2.4 + 8, 64);
					c = along > 6 && Math.abs(Math.abs(across) - 1.4) < 0.5 ? 0x1C1720 : along < -7 ? mix(main, 0xFFFFFF, 0.6) : patch > 0.5 ? main : 0xFFF8F0;
				} else if (fin) c = mix(main, 0xFFFFFF, 0.65);
			}
			double pad = Math.hypot(x - 33, y - 9), pad2 = Math.hypot(x - 6, y - 55);
			if (pad < 6 && Math.abs(Math.atan2(y - 9, x - 33) - 2.4) > 0.3) c = shade(0x5DB867, pad > 5 ? 0.8 : 1.05);
			if (pad2 < 5 && Math.abs(Math.atan2(y - 55, x - 6) + 0.7) > 0.35) c = shade(0x4FA65C, pad2 > 4 ? 0.8 : 1);
			return Math.hypot(x - 34, y - 8) < 2.4 ? (Math.hypot(x - 34, y - 8) < 1 ? 0xFFD66B : 0xFFC4DA) : c;
		};
	}

	static Art royal(int main) {
		return (x, y, t) -> {
			int gold = shade(0xE8B647, 0.85 + 0.4 * Math.sin((x + y) * 0.35)), edge = Math.min(Math.min(x, W - 1 - x), Math.min(y + 3, H - 1 - y));
			if (edge == 3 || edge == 5 || edge < 3 && (x + y) % 4 == 0) return gold;
			if (edge < 3) return shade(main, 0.55);
			double mx = Math.abs(x - 19.5), my = y - 29;
			// A crest: crown above a cat's head.
			boolean crown = my > -17 && my < -9 && mx < 8 && (my > -12 || Math.abs(mx - 7) < (my + 17) * 0.4 || mx < (my + 17) * 0.4 || Math.abs(mx - 3.6) < (my + 14) * 0.5);
			boolean cat = Math.hypot(mx / 9, (my - 3) / 7.5) < 1 || my > -9 && my < 1 && Math.abs(mx - 6) < (my + 9) * 0.38;
			boolean face = Math.hypot(mx - 3.6, my - 2) < 1.5 || mx < 1 && Math.abs(my - 5.5) < 0.6 || Math.abs(my - 6 - mx * 0.15) < 0.5 && mx > 5 && mx < 8;
			if (crown || cat && !face) return gold;
			int dx = Math.floorMod(x, 8) - 4, dy = Math.floorMod(y + (Math.floorDiv(x, 8) & 1) * 4, 8) - 4;
			return Math.abs(dx) + Math.abs(dy) < 2 ? shade(main, 1.18) : shade(main, 1.02 - y * 0.005 + (noise(x / 2.0, y / 5.0, 64) - 0.5) * 0.12);
		};
	}

	static Art stainedGlass(int main) {
		int[] panes = {main, 0xFF5A7A, 0xFFC94D, 0x5CC8E6, 0x7ED687, 0x9A7BFF};
		double[][] seeds = new double[26][];
		for (int i = 0; i < seeds.length; i++) seeds[i] = new double[] {(i % 4 + 0.15 + hash(i, 21) * 0.7) * 10, (i / 4 + 0.15 + hash(i, 22) * 0.7) * 10};
		return (x, y, t) -> {
			double best = 1e9, next = 1e9;
			int id = 0;
			for (int i = 0; i < seeds.length; i++) {
				double d = Math.hypot(x - seeds[i][0], y - seeds[i][1]);
				if (d < best) {
					next = best;
					best = d;
					id = i;
				} else if (d < next) next = d;
			}
			if (next - best < 1.1) return 0x221C28;
			// A band of light slides across the panes.
			double beam = Math.max(0, Math.cos(((x + y * 0.6) / 78 - t) * TAU));
			return shade(panes[id * 7 % panes.length], 0.78 + hash(id, 23) * 0.2 + Math.pow(beam, 6) * 0.6);
		};
	}

	static Art rainbow(int main) {
		int[] bands = {0xFF6B6B, 0xFFA64D, 0xFFE066, 0x6BD98A, 0x5CC8FF, 0x8C8CFF, 0xE08CFF};
		return (x, y, t) -> {
			double r = Math.hypot((x - 20) * 1.1, y - 47), wave = Math.sin(r * 0.5 - t * TAU) * 0.5;
			int c = stars(ramp(y / 64.0, shade(main, 0.35), shade(main, 0.75), shade(main, 1.3)), x, y, t, 0.02, 11);
			int band = (int) Math.floor((r - 12 + wave) / 2.6);
			if (y < 48 && band >= 0 && band < 7) return shade(bands[6 - band], ((r - 12 + wave) / 2.6 - band) < 0.25 ? 0.85 : 1.05);
			for (int side = 0; side < 2; side++) for (int i = 0; i < 4; i++) {
				double px = (side == 0 ? 2 : 27) + i * 4, py = 49 + Math.sin(i * 1.7) * 1.8 + Math.sin(t * TAU + side * 2) * 0.8;
				if (Math.hypot(x - px, (y - py) * 1.15) < 4.2) c = shade(0xFFFFFF, 1 - Math.max(0, y - py) * 0.045);
			}
			return c;
		};
	}

	static Art codeRain(int main) {
		return (x, y, t) -> {
			int col = x / 4, inX = x % 4, row = y / 5, inY = y % 5;
			double drop = (hash(col, 91) + t * (1 + col % 2)) % 1 * 22 - 4, behind = drop - row;
			if (behind < 0 || behind > 10 || inX == 3 || inY == 4) return (x + y) % 9 == 0 ? 0x07140E : 0x050B0A;
			boolean lit = hash(col * 40 + inX + (behind < 1 ? (int) (t * 32) * 7 : 0), row * 9 + inY) > 0.45;
			return !lit ? 0x061310 : behind < 1 ? 0xF0FFF4 : mix(main, 0x061310, behind / 10);
		};
	}

	static Art thunder(int main) {
		return (x, y, t) -> {
			double flash = Math.max(Math.exp(-Math.pow((t - 0.3) * 26, 2)), Math.exp(-Math.pow((t - 0.42) * 34, 2)) * 0.7);
			int c = mix(ramp(y / 64.0, shade(main, 0.35), shade(main, 0.6), shade(main, 0.9)), 0xDDE4FF, flash * 0.45);
			double cloud = noise(x / 7.0 + 3, y / 5.0, 64) * 10 + 11;
			if (Math.floorMod((int) (x * 2 + y - t * 64 * 3), 16) == 0 && hash(x, y / 7) > 0.35) c = mix(c, 0xBFD4FF, 0.45);
			double bolt = 21 + Math.sin(Math.floor(y / 6.0) * 2.4) * 5 + (y % 6 - 3) * (Math.floorMod(y / 6, 2) == 0 ? 1.1 : -0.7);
			if (flash > 0.15 && y > 14 && y < 56 && Math.abs(x - bolt) < 1.7 - y * 0.015) return mix(0xFFE27A, 0xFFFFFF, flash);
			if (y < cloud + 4) return mix(shade(main, y < cloud ? 0.5 + noise(x / 4.0, y / 3.0, 64) * 0.35 : 0.4), 0xEFF2FF, flash * 0.6);
			return y > 58 + Math.sin(x / 4.0) * 1.2 ? shade(main, 0.2) : c;
		};
	}

	static Art autumn(int main) {
		int[] leaves = {main, 0xE8502F, 0xFFC04D, 0xB5432A};
		return (x, y, t) -> {
			int c = ramp(y / 64.0, 0xFFE9C4, 0xFFCF94, shade(main, 1.15));
			double trunk = 31 + Math.sin(y / 9.0) * 1.2;
			if (y > 12 && Math.abs(x - trunk) < 2 + Math.max(0, y - 52) * 0.3) c = Math.floorMod(x + y / 3, 3) == 0 ? 0x5A3826 : 0x6E4630;
			for (int i = 0; i < 7; i++) if (Math.hypot(x - 20 - hash(i, 92) * 20, (y - 3 - hash(i, 93) * 15) * 1.15) < 6.5) c = shade(leaves[i % 4], 0.85 + hash(x, y) * 0.3);
			for (int i = 0; i < 14; i++) {
				double fall = (hash(i, 94) + t * (1 + i % 2)) % 1, dx = x - hash(i, 95) * 40 - Math.sin((t * 2 + hash(i, 96)) * TAU) * 3, dy = y - fall * 72 + 4, spin = (t * 2 + hash(i, 97)) * TAU;
				double u = dx * Math.cos(spin) + dy * Math.sin(spin), v = dy * Math.cos(spin) - dx * Math.sin(spin);
				if (Math.abs(u) / 2.6 + Math.abs(v) / 1.7 < 1) c = Math.abs(v) < 0.4 ? shade(leaves[i % 4], 0.7) : leaves[i % 4];
			}
			return y > 57 + Math.sin(x / 3.0) * 1.6 ? shade(leaves[(int) (hash(x / 2, y / 2) * 4)], 0.9) : c;
		};
	}

	private static double heart(double x, double y) {
		double a = Math.abs(x), b = -y + 0.15 - Math.sqrt(a) * 0.55;
		return Math.sqrt(a * a + b * b * 1.35);
	}

	static Art hearts(int main) {
		return (x, y, t) -> {
			double beat = 1 + 0.09 * Math.pow(Math.max(0, Math.sin(t * TAU * 2)), 3), big = heart((x - 19.5) / (14 * beat), (y - 27) / (14.0 * beat));
			if (big < 0.86) return big > 0.76 ? shade(main, 1.5) : shade(main, Math.hypot(x - 13, y - 21) < 3 ? 1.75 : 1.15 - (y - 20) * 0.012);
			int cell = Math.floorDiv(x + (Math.floorDiv(y, 9) & 1) * 5, 10);
			double small = heart((Math.floorMod(x + (Math.floorDiv(y, 9) & 1) * 5, 10) - 4.5) / 3.3, (Math.floorMod(y, 9) - 4) / 3.3);
			int base = shade(main, 0.42 + y * 0.002);
			return small < 0.86 && big > 1.05 ? mix(base, main, 0.28 + 0.2 * Math.sin((t + hash(cell, y / 9)) * TAU)) : base;
		};
	}

	static Art checker(int main) {
		return (x, y, t) -> {
			double sway = Math.sin(y / 10.0 + t * TAU) * 1.6;
			boolean dark = (Math.floorDiv((int) Math.floor(x + sway), 8) + Math.floorDiv(y, 8) & 1) == 0;
			double fold = Math.sin(x / 5.0 + sway) * 0.07;
			return dark ? shade(0x26212E, 1 + fold) : shade(main, 1.05 + fold);
		};
	}

	static Art fireflies(int main) {
		return (x, y, t) -> {
			int c = ramp(y / 64.0, 0x0B1B2B, 0x12342F, 0x0D2A1C);
			for (int layer = 0; layer < 3; layer++) if (hash(x / (2 + layer), layer + 40) * 20 + 30 + layer * 8 < y) c = shade(0x1D4A34, 0.85 - layer * 0.25);
			for (int i = 0; i < 15; i++) {
				double px = hash(i, 101) * 36 + 2 + Math.sin((t + hash(i, 102)) * TAU) * 3, py = 8 + hash(i, 103) * 48 + Math.cos((t * (1 + i % 2) + hash(i, 104)) * TAU) * 3, d = Math.hypot(x - px, y - py);
				double glow = 0.5 + 0.5 * Math.sin((t * 2 + hash(i, 105)) * TAU);
				c = mix(c, d < 1 ? 0xFFFFE8 : main, d < 1 ? glow : Math.max(0, 0.6 - d * 0.13) * glow);
			}
			return c;
		};
	}

	static Art city(int main) {
		return (x, y, t) -> {
			int c = stars(ramp(y / 50.0, 0x0F1030, shade(main, 0.55), main), x, y, t, y < 26 ? 0.03 : 0, 13);
			if (Math.hypot(x - 9, y - 10) < 4.6) c = 0xFFF3D6;
			for (int layer = 0; layer < 2; layer++) {
				int wide = layer == 0 ? 6 : 8, house = (x + layer * 3) / wide, in = (x + layer * 3) % wide, top = (layer == 0 ? 20 : 30) + (int) (hash(house, layer + 110) * 16);
				if (y < top) {
					if (layer == 1 && hash(house, 120) > 0.6 && in == wide / 2 && y > top - 5) c = y == top - 5 && t % 0.5 < 0.25 ? 0xFF5A5F : 0x1A1530;
					continue;
				}
				boolean window = in > 0 && in % 2 == 1 && in < wide - 1 && (y - top) % 4 == 2;
				double lit = hash(house * 31 + in, y + layer * 7);
				c = layer == 0 ? shade(main, 0.32) : 0x17132B;
				if (window && lit > 0.45) c = lit > 0.9 && t > lit - 0.5 && t < lit - 0.2 ? shade(c, 1.2) : lit > 0.75 ? 0xFFB86B : 0xFFE09A;
			}
			return c;
		};
	}

	static Art fishbones(int main) {
		String[] bone = {"X......X.X.X....", "XX...X.X.X.XXX..", ".XXXXXXXXXXXoXX.", "XX...X.X.X.XXX..", "X......X.X.X...."};
		return (x, y, t) -> {
			int line = Math.floorDiv(y - 3, 10), row = Math.floorMod(y - 3, 10), i = Math.floorMod(x + (line & 1) * 10 + (int) Math.floor(t * 20) * ((line & 1) == 0 ? 1 : -1), 20);
			int base = shade(main, 0.95 + Math.sin(x / 6.0) * 0.05 - y * 0.002);
			char c = row < 5 && i < 16 ? bone[row].charAt(i) : '.';
			return c == 'X' ? 0xFFF8EA : c == 'o' ? 0x2A2230 : row == 7 && i % 10 == 4 ? shade(main, 1.35) : base;
		};
	}

	static Art honeycomb(int main) {
		return (x, y, t) -> {
			// The nearest middle of a grid of hexagons.
			double best = 99, second = 99;
			int cell = 0;
			for (int row = (int) (y / 7.0) - 1; row <= y / 7.0 + 1; row++) for (int col = -1; col <= 5; col++) {
				double d = Math.hypot(x - col * 8.1 - (row & 1) * 4.05, y - row * 7);
				if (d < best) {
					second = best;
					best = d;
					cell = row * 31 + col;
				} else second = Math.min(second, d);
			}
			if (second - best < 1.1) return shade(main, 0.62);
			double full = 0.5 + 0.5 * Math.sin((t + hash(cell, 7)) * TAU);
			int honey = mix(shade(main, 0.85), shade(main, 1.25), full);
			return best < 2 && hash(cell, 9) > 0.8 ? 0x3A2A1A : (x + y) % 2 == 0 ? honey : shade(honey, 1.05);
		};
	}

	static Art watermelon(int main) {
		return (x, y, t) -> {
			double rind = 56 - Math.pow((x - 19.5) / 19.5, 2) * 9;
			if (y > rind + 3) return shade(0x2F7A3C, 0.85 + 0.35 * (Math.sin(x * 0.9 + Math.sin(y * 0.6)) > 0.2 ? 1 : 0));
			if (y > rind) return 0xDDF2C0;
			int col = Math.floorDiv(x, 8), row = Math.floorDiv(y, 11), sx = col * 8 + 2 + (int) (hash(col, row + 60) * 4), sy = row * 11 + 3 + (int) (hash(col, row + 80) * 5);
			if (y < rind - 5 && Math.abs(x - sx) + Math.max(0, Math.abs(y - sy) - 1) < 1.5) return x == sx && y == sy - 1 ? 0x6A5A55 : 0x2A1C20;
			return shade(main, 1.12 - y * 0.004 + noise(x / 3.0, y / 3.0, 64) * 0.12 - (rind - y < 4 ? 0.05 : 0));
		};
	}

	static Art circuit(int main) {
		return (x, y, t) -> {
			int gx = x % 8, gy = y % 8, cell = x / 8 + y / 8 * 5;
			boolean across = hash(cell, 131) > 0.45, down = hash(cell, 132) > 0.35;
			boolean wire = across && gy == 4 || down && gx == 4;
			double pad = Math.max(Math.abs(gx - 4), Math.abs(gy - 4));
			int board = shade(main, 0.2 + 0.03 * hash(x, y));
			if (hash(cell, 133) > 0.82 && pad <= 3) return pad == 3 ? shade(main, 0.55) : gx == 3 && gy == 3 ? mix(main, 0xFFFFFF, t * 2 % 1 < 0.5 ? 0.8 : 0.1) : 0x15121C;
			if (pad <= 1 && across && down) return mix(main, 0xFFFFFF, 0.35);
			if (!wire) return board;
			// A pulse that runs along the wires.
			double at = ((across && gy == 4 ? x + y / 8 * 13 : y + x / 8 * 17) / 64.0 - t * 2 + 8) % 1;
			return mix(shade(main, 0.6), 0xF4FFFF, Math.pow(Math.max(0, 1 - at * 5), 2));
		};
	}

	static Art plaid(int main) {
		return (x, y, t) -> {
			int a = Math.floorMod(x, 20), b = Math.floorMod(y, 20), c = main;
			if (a < 8) c = shade(c, 0.62);
			if (b < 8) c = shade(c, 0.62);
			if (a == 14 || b == 14) c = mix(c, 0xFFE9B0, 0.7);
			if (a == 3 || b == 3) c = mix(c, 0x141018, 0.45);
			return shade(c, (x + y) % 3 == 0 ? 1.12 : 1);
		};
	}

	static Art bamboo(int main) {
		return (x, y, t) -> {
			int c = ramp(y / 64.0, 0xF3F8DC, 0xCDE8B0, 0x9CCB8C);
			for (int layer = 0; layer < 2; layer++) for (int i = 0; i < 3; i++) {
				double middle = 5 + i * 14 + layer * 7 + Math.sin(t * TAU + i + layer * 2) * (64 - y) * 0.022, d = Math.abs(x - middle), half = layer == 0 ? 1.3 : 2.3;
				int joint = Math.floorMod(y + i * 7 + layer * 4, 16), stem = layer == 0 ? mix(main, 0xCDE8B0, 0.55) : main;
				if (d < half) c = joint == 0 ? shade(stem, 0.6) : shade(stem, 1.2 - (x - middle + half) / half * 0.22);
				double leaf = x - middle - half, drop = joint - 2 - leaf * 0.45;
				if (joint < 9 && leaf > 0 && leaf < 7 && Math.abs(drop) < 1.5 - Math.abs(leaf - 3) * 0.3) c = shade(stem, 0.82);
			}
			return c;
		};
	}

	static Art candy(int main) {
		return (x, y, t) -> {
			double band = Math.floorMod((int) Math.floor(x + y + t * 24), 24);
			int c = band < 9 ? main : band < 12 ? 0xFFF6F2 : band < 14 ? shade(main, 1.15) : 0xFFF6F2;
			return shade(c, 1.04 - 0.1 * Math.abs(x - 14) / 26.0 + (Math.abs(x - 11) < 1.2 ? 0.08 : 0));
		};
	}

	static Art rain(int main) {
		return (x, y, t) -> {
			// Lights of a street, out of focus behind a wet window.
			int c = ramp(y / 64.0, 0x141B33, shade(main, 0.5), 0x1A1830);
			for (int i = 0; i < 9; i++) {
				double d = Math.hypot(x - hash(i, 141) * 40, y - 18 - hash(i, 142) * 40), r = 3 + hash(i, 143) * 4;
				if (d < r) c = mix(c, i % 3 == 0 ? 0xFFB45C : i % 3 == 1 ? main : 0xFF6F91, 0.42 + (d > r - 1 ? 0.18 : 0));
			}
			for (int i = 0; i < 9; i++) {
				double px = 2 + i * 4.4 + hash(i, 144) * 2, at = ((t * (1 + i % 2) + hash(i, 145)) % 1) * 84 - 10, d = Math.hypot((x - px) * 1.1, y - at);
				if (Math.abs(x - px) < 0.8 && y < at && y > at - 18) c = mix(c, 0xDCEBFF, 0.3 * (1 - (at - y) / 18));
				if (d < 1.7) c = mix(c, 0xF2F8FF, 0.75 - d * 0.2);
			}
			return x == 19 || y == 30 ? 0x2B2536 : x == 20 || y == 31 ? 0x453B55 : c;
		};
	}

	static Art disco(int main) {
		return (x, y, t) -> {
			int cx = x / 5, cy = y / 5;
			if (x % 5 == 4 || y % 5 == 4) return 0x15121E;
			double wave = Math.sin((t * 2 + (cx + cy) / 10.0) * TAU), own = Math.sin((t * (1 + (cx * 7 + cy * 3) % 3) + hash(cx, cy + 150)) * TAU);
			int c = java.awt.Color.HSBtoRGB((float) (hash(cx, cy + 160) * 0.3 + t), 0.65f, 1) & 0xFFFFFF;
			return shade(mix(mix(main, c, 0.6), 0xFFFFFF, x % 5 == 1 && y % 5 == 1 ? 0.35 : 0), 0.5 + 0.28 * wave + 0.22 * own);
		};
	}
}
