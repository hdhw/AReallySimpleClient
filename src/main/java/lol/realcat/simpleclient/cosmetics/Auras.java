package lol.realcat.simpleclient.cosmetics;

import static lol.realcat.simpleclient.cosmetics.Paint.*;

import net.minecraft.client.render.platform.GlStateManager;

/** Things that float around you. Feet are at y 0 and the top of the head is at about y 53. */
final class Auras {
	private static final double U = 0.6, TALL = 54;

	private Auras() {}

	private static Voxels voxels() {
		return new Voxels(U);
	}

	private static Voxels art(int main, int light, int dark, String... rows) {
		Voxels v = voxels();
		int h = rows.length, w = rows[0].length();
		for (int r = 0; r < h; r++) for (int i = 0; i < w; i++) {
			char c = rows[r].charAt(i);
			if (c != '.') v.box(i - w / 2, h / 2 - r - 1, -1, 1, 1, 2, c == 'o' ? light : c == 'x' ? dark : main);
		}
		return v;
	}

	/** Moves to a spot on a circle around you and faces outwards. */
	private static void around(double degrees, double radius, double y) {
		Shape.turn(U, 0, 0, 0, 0, degrees, 0);
		Shape.move(U, 0, y, -radius);
	}

	private static void size(double s) {
		GlStateManager.scaled(s, s, s);
	}

	/** Pieces that spiral upwards, growing in at your feet and shrinking away over your head. */
	private static Shape rising(int n, double speed, Voxels... kinds) {
		Shape s = new Shape();
		for (int i = 0; i < n; i++) {
			double offset = i / (double) n;
			int k = i;
			s.glow(kinds[i % kinds.length], m -> {
				double t = (m.time() * speed + offset) % 1;
				around(offset * 360 * 5 + m.time() * 1.1, 14 + m.wave(50, offset) * 2.5, 3 + t * TALL);
				Shape.turn(U, 0, 0, 0, 0, 0, m.wave(36, k * 0.37) * 14);
				size(Math.min(1, Math.sin(t * Math.PI) * 1.9));
			});
		}
		return s;
	}

	/** Pieces that drift down and turn as they fall. */
	private static Shape falling(int n, double speed, double spin, boolean glows, Voxels... kinds) {
		Shape s = new Shape();
		for (int i = 0; i < n; i++) {
			double lane = hash(i, 21), start = hash(i, 22), wide = 7 + hash(i, 23) * 11;
			int k = i;
			Shape.Pose pose = m -> {
				double t = (m.time() * speed * (0.7 + lane * 0.6) + start) % 1;
				around(lane * 720 + m.time() * 0.35, wide + m.wave(60, start) * 2, (1 - t) * (TALL + 4));
				Shape.turn(U, 0, 0, 0, m.time() * spin * (0.6 + start), k * 40, m.wave(40, lane) * 35);
				size(Math.min(1, Math.sin(t * Math.PI) * 3));
			};
			if (glows) s.glow(kinds[i % kinds.length], pose);
			else s.add(kinds[i % kinds.length], pose);
		}
		return s;
	}

	private static Shape stars;

	/** What you see after hitting a wall: little stars going around your head. The head's top is at y 0. */
	static Shape dizzy() {
		if (stars != null) return stars;
		stars = new Shape();
		Voxels star = art(0xFFD24D, 0xFFF3B0, 0xE8A020, "..X..", "XXoXX", ".XXX.", ".X.X.");
		for (int i = 0; i < 4; i++) {
			int k = i;
			stars.glow(star, m -> {
				around(m.time() * 11 + k * 90, 11, 5 + m.wave(14, k * 0.25) * 1.5);
				Shape.turn(U, 0, 0, 0, 0, m.time() * 16, 0);
			});
		}
		return stars;
	}

	static Shape hearts(int main) {
		return rising(9, 0.0065, art(main, shade(main, 1.6), shade(main, 0.7), ".XX.XX.", "XooXXXX", "XoXXXXx", ".XXXXx.", "..XXx..", "...x..."), art(shade(main, 1.35), 0xFFFFFF, main, "X.X", "XXX", ".X."));
	}

	static Shape notes(int main) {
		int light = shade(main, 1.5), dark = shade(main, 0.75);
		return rising(8, 0.006, art(main, light, dark, "...XX.", "...XXX", "...X.X", "...X..", ".XXX..", "XoXX..", ".XX..."), art(light, 0xFFFFFF, main, "..XXXXX", "..XXXXX", "..X...X", "..X...X", "XXX.XXX", "XoX.XoX"));
	}

	static Shape snow(int main) {
		int ice = shade(main, 1.5);
		return falling(26, 0.008, 2, true, voxels().set(0, 0, 0, 0xFFFFFF).set(1, 0, 0, ice).set(-1, 0, 0, ice).set(0, 1, 0, ice).set(0, -1, 0, ice), voxels().set(0, 0, 0, 0xFFFFFF),
				art(0xFFFFFF, ice, ice, "..X..", "X.o.X", ".oXo.", "X.o.X", "..X.."));
	}

	static Shape petals(int main) {
		return falling(24, 0.007, 4, false, voxels().box(-1, 0, 0, 3, 1, 2, main).box(-1, 0, -1, 2, 1, 1, shade(main, 1.35)), voxels().box(0, 0, 0, 2, 1, 3, shade(main, 1.2)).set(0, 0, 2, main),
				voxels().set(0, 0, 0, 0xFFD66B).set(1, 0, 0, main).set(-1, 0, 0, main).set(0, 0, 1, main).set(0, 0, -1, main).set(0, 1, 0, 0xFFF0C0));
	}

	static Shape fireflies(int main) {
		Shape s = new Shape();
		for (int i = 0; i < 18; i++) {
			double a = hash(i, 31), b = hash(i, 32), c = hash(i, 33);
			s.glow(voxels().ball(0, 0, 0, 1.1, 1.1, 1.1, mix(main, 0xFFFFFF, c * 0.6)), m -> {
				around(a * 360 + m.wave(170 + b * 90, a) * 40, 11 + b * 8 + m.wave(90, c) * 3, 6 + c * 46 + m.wave(70 + a * 40, b) * 4);
				size(0.25 + 0.6 * Math.max(0, m.wave(44 + c * 40, a)));
			});
		}
		return s;
	}

	static Shape flames(int main) {
		Shape s = new Shape();
		Voxels tall = flame(main, 11), low = flame(main, 7);
		for (int i = 0; i < 14; i++) {
			int k = i;
			s.glow(i % 2 == 0 ? tall : low, m -> {
				around(k * 360 / 14.0 + m.time() * 0.8, 15, 0);
				GlStateManager.scaled(1, 0.8 + m.wave(9 + k % 4, k * 0.29) * 0.28, 1);
				Shape.turn(U, 0, 0, 0, 0, 0, m.wave(13, k * 0.41) * 8);
			});
		}
		for (int i = 0; i < 10; i++) {
			double at = hash(i, 41);
			s.glow(voxels().set(0, 0, 0, i % 2 == 0 ? 0xFFF0A8 : shade(main, 1.3)), m -> {
				double t = (m.time() * 0.02 + at) % 1;
				around(at * 900 + m.time(), 14 - t * 4, 8 + t * 26);
				size(1 - t);
			});
		}
		return s;
	}

	private static Voxels flame(int main, int h) {
		Voxels v = voxels();
		for (int y = 0; y < h; y++) {
			double t = y / (double) h, wide = 2.7 * Math.sqrt(1 - t) * (0.75 + Math.sin(t * Math.PI) * 0.45);
			v.ball(0, y + 0.5, 0, wide, 0.7, Math.max(0.8, wide * 0.7), ramp(t, 0xFFF3B0, 0xFFC24A, main, shade(main, 0.75)));
		}
		return v;
	}

	static Shape stars(int main) {
		Shape s = new Shape();
		Voxels big = art(main, 0xFFFFFF, shade(main, 0.75), "....X....", "....X....", "...XoX...", "XXXoooXXX", ".xXoooXx.", "..XXoXX..", "..XX.XX..", ".XX...XX."), small = art(shade(main, 1.4), 0xFFFFFF, main, ".X.", "XoX", ".X.");
		for (int ring = 0; ring < 2; ring++) for (int i = 0; i < 6; i++) {
			int way = ring == 0 ? 1 : -1, k = i;
			s.glow(i % 2 == 0 ? big : small, m -> {
				Shape.turn(U, 0, 27, 0, 0, 0, way * 24);
				around(way * (m.time() * 1.6 + k * 60), 19, 27);
				Shape.turn(U, 0, 0, 0, 0, 0, m.time() * 2 * way);
				size(0.75 + m.wave(30, k * 0.21) * 0.15);
			});
		}
		return s;
	}

	static Shape circle(int main) {
		Voxels outer = voxels(), inner = voxels();
		for (int x = -24; x < 24; x++) for (int z = -24; z < 24; z++) {
			double px = x + 0.5, pz = z + 0.5, r = Math.hypot(px, pz), a = Math.atan2(pz, px);
			if (r > 22 && r < 23.4 || r > 17.2 && r < 18.2) outer.set(x, 0, z, shade(main, 1.4));
			// Marks between the two rings, different in each of the twelve parts.
			int part = (int) Math.floor((a + Math.PI) / (Math.PI * 2) * 12);
			double in = ((a + Math.PI) / (Math.PI * 2) * 12 - part) * 7, up = r - 18.5;
			if (r > 18.6 && r < 21.6 && in > 1.5 && in < 5.5 && hash(part * 5 + (int) in, (int) up + 3) > 0.42) outer.set(x, 0, z, main);
			// A six-pointed star made of two triangles.
			for (int k = 0; k < 6; k++) {
				double side = px * Math.cos(k * Math.PI / 3 + 0.5) + pz * Math.sin(k * Math.PI / 3 + 0.5);
				if (Math.abs(side - 8.3) < 0.62 && r < 16.6) inner.set(x, 0, z, shade(main, 1.25));
			}
			if (r > 3.6 && r < 4.7) inner.set(x, 0, z, shade(main, 1.5));
		}
		Shape s = new Shape().glow(outer, m -> Shape.turn(U, 0, 0, 0, 0, m.time() * 0.9, 0)).glow(inner, m -> {
			Shape.move(U, 0, 0.5 + m.wave(60, 0) * 0.4, 0);
			Shape.turn(U, 0, 0, 0, 0, m.time() * -1.4, 0);
		});
		for (int i = 0; i < 12; i++) {
			double at = hash(i, 51);
			s.glow(voxels().box(0, 0, 0, 1, 2, 1, shade(main, 1.5)), m -> {
				double t = (m.time() * 0.014 + at) % 1;
				around(at * 1700, 17 + hash((int) (at * 99), 2) * 5, t * 22);
				size(1 - t);
			});
		}
		return s;
	}

	static Shape coins(int main) {
		Shape s = new Shape();
		String[] paw = {".x.x.", "x.x.x", ".xxx.", ".xxx."};
		Voxels coin = voxels();
		for (int x = -5; x < 5; x++) for (int y = -5; y < 5; y++) {
			double r = Math.hypot(x + 0.5, y + 0.5);
			if (r < 5) coin.box(x, y, -1, 1, 1, 2, r > 3.9 ? shade(main, 1.3) : main);
		}
		for (int row = 0; row < 4; row++) for (int i = 0; i < 5; i++) if (paw[row].charAt(i) == 'x') coin.set(i - 3, 1 - row, -2, shade(main, 0.6)).set(i - 3, 1 - row, 1, shade(main, 0.6));
		for (int i = 0; i < 7; i++) {
			int k = i;
			s.add(coin, m -> {
				around(m.time() * 2.2 + k * 360 / 7.0, 19, 27 + m.wave(60, k * 0.29) * 9);
				Shape.turn(U, 0, 0, 0, 0, m.time() * 7 + k * 50, 0);
			});
		}
		return s;
	}

	static Shape rainCloud(int main) {
		Voxels cloud = voxels(), drop = voxels().box(0, 0, 0, 1, 2, 1, 0x7FC4FF);
		double[][] puffs = {{0, 64, 0, 8, 4.5, 6}, {-7, 63, 1, 5, 3.4, 4.6}, {7, 63, -1, 5.4, 3.6, 4.8}, {-3, 67, -1, 5, 3.6, 4.4}, {4, 67, 1, 4.6, 3.3, 4}};
		for (double[] p : puffs) for (int y = (int) (p[1] - p[4]); y < p[1] + p[4]; y++) for (int x = -14; x < 14; x++) for (int z = -8; z < 8; z++) {
			double a = (x + 0.5 - p[0]) / p[3], b = (y + 0.5 - p[1]) / p[4], c = (z + 0.5 - p[2]) / p[5];
			if (a * a + b * b + c * c < 1 && y > 60) cloud.set(x, y, z, shade(main, 0.72 + (y - 61) * 0.055));
		}
		// It isn't angry. It just likes you. The pose keeps it above tall hats.
		cloud.box(-4, 64, -7, 1, 2, 1, 0x2B2733).box(3, 64, -7, 1, 2, 1, 0x2B2733).box(-1, 63, -7, 2, 1, 1, 0x2B2733).box(-6, 63, -6, 1, 1, 1, 0xFF9DB0).box(5, 63, -6, 1, 1, 1, 0xFF9DB0);
		Shape s = new Shape().add(cloud, m -> Shape.move(U, m.wave(120, 0) * 1.4, 8 + m.wave(74, 0) * 0.9, 0));
		for (int i = 0; i < 16; i++) {
			double x = (hash(i, 61) - 0.5) * 21, z = (hash(i, 62) - 0.5) * 11, at = hash(i, 63);
			s.add(drop, m -> {
				double t = (m.time() * 0.045 + at) % 1;
				Shape.move(U, x, 68 - t * 66, z);
			});
		}
		return s;
	}

	static Shape fish(int main) {
		Shape s = new Shape();
		int n = 5;
		for (int i = 0; i < n; i++) {
			int color = i % 2 == 0 ? main : i == 1 ? 0xFFF1E4 : 0x5CC8E8, k = i;
			Voxels body = voxels(), tail = voxels();
			for (int x = -5; x < 5; x++) for (int y = -3; y < 3; y++) for (int z = -2; z < 2; z++) {
				double a = (x + 0.5) / 4.8, b = (y + 0.5) / 2.7, c = (z + 0.5) / 1.6;
				if (a * a + b * b + c * c < 1) body.set(x, y, z, b < -0.3 ? shade(color, 1.4) : x == 0 || x == 1 ? 0xFFFFFF : color);
			}
			body.set(-4, 0, -2, 0x1C1720).set(-4, 0, 1, 0x1C1720).set(-3, 0, -2, 0x1C1720).set(-3, 0, 1, 0x1C1720).box(0, 3, 0, 3, 1, 1, shade(color, 0.8));
			for (int t = 0; t < 4; t++) tail.box(4 + t, -t / 2 - 1, 0, 1, 2 + t / 2 * 2, 1, shade(color, 0.85));
			Shape.Pose swim = m -> around(-m.time() * 2.1 - k * 360.0 / n, 17 + m.wave(80, k * 0.3) * 2, 12 + k * 8 + m.wave(55, k * 0.23) * 4);
			s.add(body, swim).add(tail, m -> {
				swim.apply(m);
				Shape.turn(U, 4, 0, 0, 0, m.wave(8, k * 0.2) * 28, 0);
			});
		}
		for (int i = 0; i < 9; i++) {
			double at = hash(i, 71);
			s.glow(voxels().ball(0, 0, 0, 1, 1, 1, 0xBFEFFF), m -> {
				double t = (m.time() * 0.011 + at) % 1;
				around(at * 1300, 13 + at * 6, t * TALL);
				size(0.4 + 0.4 * at);
			});
		}
		return s;
	}
}
