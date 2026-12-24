package lol.realcat.simpleclient.cosmetics;

import static lol.realcat.simpleclient.cosmetics.Paint.*;

/** The hats. Cells are about half a pixel; the head reaches from -7.5 to 7.5 sideways and its top is at y 0. */
final class Hats {
	static final double U = 0.53;

	private Hats() {}

	private static Voxels voxels() {
		return new Voxels(U);
	}

	/** A quick there-and-back from 0 to 1, once every {@code period} ticks. */
	static double pulse(float time, double period, double length) {
		double p = time % period / length;
		return p < 1 ? Math.sin(p * Math.PI) : 0;
	}

	static Shape catEars(int fur) {
		Shape s = new Shape();
		for (int side : new int[] {-1, 1}) {
			Voxels ear = voxels();
			for (int y = -1; y < 8; y++) {
				double half = 3.6 - y * 0.42;
				for (int x = -4; x < 4; x++) {
					if (Math.abs(x + 0.5) > half) continue;
					boolean inner = Math.abs(x + 0.5) < half - 1.1 && y < 6;
					ear.box(x + side * 5, y, 0, 1, 1, 2, shade(fur, 0.8 + y * 0.05));
					if (!inner) ear.set(x + side * 5, y, -1, shade(fur, 0.95 + y * 0.05));
					else ear.set(x + side * 5, y, 0, shade(0xFF9DB0, 0.75 + y * 0.06));
				}
			}
			s.add(ear, m -> Shape.turn(U, side * 5, 0, 1, 0, side * -10, side * (8 + 14 * pulse(m.time() + side * 23, side < 0 ? 90 : 130, 5))));
		}
		return s;
	}

	static Shape topHat(int felt) {
		Voxels v = voxels();
		v.ring(0, 0, 0, 1, 12.5, 0, shade(felt, 0.8)).ring(0, 1, 0, 1, 12.5, 11.4, shade(felt, 1.08));
		for (int y = 1; y < 16; y++) v.ring(0, y, 0, 1, 7.7 + Math.max(0, y - 9) * 0.14, 0, shade(felt, 0.85 + y * 0.013));
		v.ring(0, 15, 0, 1, 8.6, 7.4, shade(felt, 1.12)).ring(0, 1, 0, 3, 8.4, 0, 0xFFB38A).ring(0, 1, 0, 1, 8.4, 0, 0xE0875E);
		// A little paw pin on the band.
		return s(v.box(-1, 1, -9, 2, 2, 1, 0xFFE08A).set(-2, 3, -9, 0xFFE08A).set(0, 4, -9, 0xFFE08A).set(-1, 4, -9, 0xFFE08A).set(1, 3, -9, 0xFFE08A));
	}

	private static Shape s(Voxels v) {
		return new Shape().add(v);
	}

	static Shape crown(int gold) {
		Voxels v = voxels();
		v.ring(0, 0, 0, 4, 9, 7.6, gold).ring(0, 0, 0, 1, 9.5, 7.6, shade(gold, 0.75)).ring(0, 3, 0, 1, 9.5, 7.6, shade(gold, 1.35));
		v.ball(0, 1, 0, 7.6, 4, 7.6, 0x9C2340).clear(-9, -5, -9, 18, 5, 18);
		Voxels gems = voxels();
		for (int i = 0; i < 8; i++) {
			double a = Math.PI * i / 4, x = Math.sin(a) * 8.3, z = -Math.cos(a) * 8.3;
			int top = i % 2 == 0 ? 5 : 3;
			for (int y = 0; y < top; y++) v.ball(x, 4.5 + y, z, 1.9 - y * 0.25, 0.6, 1.9 - y * 0.25, shade(gold, 1 + y * 0.09));
			gems.ball(x, 4.5 + top, z, 1.1, 1.1, 1.1, i % 2 == 0 ? 0xFF4F6D : 0x5CE1E6);
			gems.ball(x * 1.13, 2, z * 1.13, 1.1, 1.1, 1.1, i % 2 == 0 ? 0x5CE1E6 : 0xFF4F6D);
		}
		return s(v).glow(gems, null);
	}

	static Shape witch(int cloth) {
		Voxels v = voxels();
		for (int x = -15; x < 15; x++) for (int z = -15; z < 15; z++) {
			double r = Math.hypot(x + 0.5, z + 0.5);
			if (r < 14) v.set(x, (int) Math.round(Math.sin(Math.atan2(z, x) * 3) * (r / 14) * 1.1), z, shade(cloth, r > 12.8 ? 1.15 : 0.8));
		}
		for (int y = 0; y < 17; y++) v.ring(y * y * 0.006, y, y * y * 0.012, 1, 8.3 * Math.pow(1 - y / 19.0, 0.85), 0, shade(cloth, (y % 5 == 4 ? 0.85 : 1) + y * 0.012));
		v.ring(0, 1, 0, 3, 8.6, 0, 0x7FE06A).ring(0, 1, 0, 1, 8.6, 0, 0x4FA84A);
		Voxels tip = voxels();
		for (int y = 16; y < 23; y++) tip.ring(y * y * 0.006, y, y * y * 0.012 + (y - 16) * 0.5, 1, 1.9 - (y - 16) * 0.18, 0, shade(cloth, 1.1 + (y - 16) * 0.03));
		Voxels buckle = voxels().box(-3, 0, -10, 6, 5, 1, 0xFFD15C).clear(-1, 2, -10, 2, 1, 1);
		return s(v).add(tip, m -> Shape.turn(U, 1.6, 16, 3, m.wave(70, 0) * 7 + m.speed() * 14, 0, m.wave(53, 0.2) * 7)).add(buckle);
	}

	static Shape halo(int light) {
		Voxels v = voxels();
		for (int x = -11; x < 11; x++) for (int z = -11; z < 11; z++) {
			double r = Math.hypot(x + 0.5, z + 0.5);
			if (r < 10 && r > 7.2) v.box(x, 8, z, 1, r > 9.2 || r < 8 ? 1 : 2, 1, shade(light, 1 + 0.35 * Math.sin(Math.atan2(z, x) * 4)));
		}
		Voxels motes = voxels().set(11, 9, 0, light).set(-9, 11, 6, light).set(-5, 6, -10, light).set(4, 12, -9, light);
		return new Shape().glow(v, m -> {
			Shape.move(U, 0, m.wave(60, 0) * 0.7, 0);
			Shape.turn(U, 0, 9, 0, 4, m.time() * 1.5, 0);
		}).glow(motes, m -> {
			Shape.move(U, 0, m.wave(45, 0.3) * 1.2, 0);
			Shape.turn(U, 0, 0, 0, 0, m.time() * -2.2, 0);
		});
	}

	static Shape santa(int cloth) {
		Voxels v = voxels(), tail = voxels(), fluff = voxels();
		for (int y = 1; y < 12; y++) v.ring(y * y * 0.022, y, y * 0.12, 1, 8.8 * Math.pow(1 - y / 17.0, 0.7), 0, shade(cloth, (y % 4 == 3 ? 0.86 : 1) + y * 0.01));
		for (int i = 0; i < 9; i++) tail.ball(3 + i * 0.95, 11.5 - i * i * 0.13, 1.4, 3.4 - i * 0.2, 2.8 - i * 0.16, 3 - i * 0.18, shade(cloth, i % 3 == 2 ? 0.88 : 1.03));
		for (int x = -11; x < 11; x++) for (int z = -11; z < 11; z++) {
			double r = Math.hypot(x + 0.5, z + 0.5);
			for (int y = -1; y < 4; y++) if (r > 7 && r < 9.4 + hash(x * 31 + y, z) * 1.1 - Math.abs(y - 1) * 0.35) fluff.set(x, y, z, shade(0xFFFFFF, 0.9 + hash(x, z * 17 + y) * 0.1));
		}
		fluffBall(tail, 12, 2, 1.4, 3);
		return s(v).add(fluff).add(tail, m -> Shape.turn(U, 3, 12, 1.4, m.wave(37, 0.1) * 5 + m.speed() * 18, 0, m.wave(48, 0) * 5));
	}

	private static void fluffBall(Voxels v, double x, double y, double z, double r) {
		for (int i = (int) (x - r - 1); i <= x + r; i++) for (int j = (int) (y - r - 1); j <= y + r; j++) for (int k = (int) (z - r - 1); k <= z + r; k++) {
			double d = Math.sqrt(Math.pow(i + 0.5 - x, 2) + Math.pow(j + 0.5 - y, 2) + Math.pow(k + 0.5 - z, 2));
			if (d < r - 0.4 + hash(i * 13 + j, k) * 0.7) v.set(i, j, k, shade(0xFFFFFF, 0.9 + hash(i, j * 7 + k) * 0.1));
		}
	}

	static Shape headphones(int main) {
		Voxels v = voxels(), lights = voxels();
		for (int x = -12; x < 12; x++) for (int y = -8; y < 6; y++) {
			double r = Math.hypot((x + 0.5) / 10.6, (y + 7.5) / 11.4);
			if (r < 1.08 && r > 0.92) v.box(x, y, -1, 1, 1, 3, y > 1 ? shade(main, 1) : 0x35303D);
		}
		for (int side : new int[] {-1, 1}) {
			v.ball(side * 9.8, -7.5, 0.5, 2.2, 4.8, 4.8, 0x2C2833).ball(side * 11, -7.5, 0.5, 1.8, 4.2, 4.2, main);
			for (int y = -12; y < -3; y++) for (int z = -5; z < 6; z++) {
				double r = Math.hypot(y + 8, z);
				if (r < 3.4 && r > 2.2) lights.set(side > 0 ? 12 : -13, y, z, 0x9CF6FF);
			}
			// The ears sit on the band and light up inside.
			for (int y = 0; y < 6; y++) for (int x = -3; x < 3; x++) {
				double half = 3.1 - y * 0.5;
				if (Math.abs(x + 0.5) > half) continue;
				int px = x + side * 6, py = y + 3;
				v.box(px, py, 0, 1, 1, 2, shade(main, 1.05));
				if (Math.abs(x + 0.5) > half - 1 || y == 0) v.set(px, py, -1, main);
				else lights.set(px, py, -1, 0x9CF6FF);
			}
		}
		return s(v).glow(lights, null);
	}

	static Shape horns(int main) {
		Voxels v = voxels();
		for (int side : new int[] {-1, 1}) for (int i = 0; i < 40; i++) {
			double t = i / 39.0, a = t * 2.3;
			double x = side * (5.5 + Math.sin(a) * 5.5), y = -1 + (1 - Math.cos(a)) * 7.5, z = -3 + t * t * 5 - Math.sin(a) * 2;
			double r = 2.7 * (1 - t * 0.78);
			v.ball(x, y, z, r, r, r, i % 6 < 2 ? shade(main, 0.62 + t * 0.5) : shade(main, 0.9 + t * 0.75));
		}
		return s(v);
	}

	static Shape flowers(int petal) {
		Voxels v = voxels();
		for (int i = 0; i < 90; i++) {
			double a = i / 90.0 * Math.PI * 2, r = 8.6 + Math.sin(a * 9) * 0.6;
			v.ball(Math.cos(a) * r, 0.6 + Math.sin(a * 7) * 0.7, Math.sin(a) * r, 1.2, 1.1, 1.2, i % 3 == 0 ? 0x4C8F47 : i % 3 == 1 ? 0x6DB45A : 0x3B7440);
		}
		int[] kinds = {petal, 0xFFFFFF, shade(petal, 1.45), 0xFFD66B};
		for (int i = 0; i < 9; i++) {
			double a = i / 9.0 * Math.PI * 2 - Math.PI / 2;
			boolean big = i % 2 == 0;
			double x = Math.cos(a) * 9.4, z = Math.sin(a) * 9.4, r = big ? 1.5 : 1.15;
			for (int p = 0; p < 5; p++) {
				double b = p / 5.0 * Math.PI * 2 + i, along = Math.cos(b) * r * 1.25;
				v.ball(x - Math.sin(a) * along, 1.8 + Math.sin(b) * r * 1.25, z + Math.cos(a) * along, r, r, r, shade(kinds[i % 4], 0.9 + p * 0.04));
			}
			v.ball(x * 1.12, 1.8, z * 1.12, 1, 1, 1, i % 4 == 3 ? 0xB5651D : 0xFFC233);
		}
		return s(v);
	}

	static Shape straw(int ribbon) {
		Voxels v = voxels();
		for (int x = -17; x < 17; x++) for (int z = -17; z < 17; z++) {
			double r = Math.hypot(x + 0.5, z + 0.5);
			int weave = shade(0xE8C878, ((int) r + (int) (Math.atan2(z, x) * r / 2) & 1) == 0 ? 0.88 : 1.1);
			if (r < 16 - hash(x, z) * 0.9) v.set(x, r > 13 ? -1 : 0, z, weave);
			for (int y = 1; y < 8; y++) if (r < 8.7 - Math.max(0, y - 4) * Math.max(0, y - 4) * 0.35) v.set(x, y, z, ((int) (Math.atan2(z, x) * 7) + y & 1) == 0 ? 0xD9B565 : 0xEFD48C);
		}
		v.ring(0, 1, 0, 3, 9.2, 0, ribbon).ring(0, 1, 0, 1, 9.2, 0, shade(ribbon, 0.75));
		Voxels tails = voxels().box(-1, -5, 9, 2, 7, 1, shade(ribbon, 0.95)).box(2, -3, 9, 2, 5, 1, shade(ribbon, 0.85)).box(-2, 1, 9, 6, 3, 2, shade(ribbon, 1.1));
		return s(v).add(tails, m -> Shape.turn(U, 0, 3, 9, -8 - m.speed() * 45 + m.wave(30, 0) * 5, 0, 0));
	}

	static Shape propeller(int main) {
		int[] panels = {main, 0xFFD34D, 0x4DA3FF, 0x5FD068};
		Voxels v = voxels();
		for (int x = -9; x < 9; x++) for (int y = 0; y < 8; y++) for (int z = -9; z < 9; z++) {
			if (Math.hypot(Math.hypot(x + 0.5, z + 0.5) / 9, y / 7.5) > 1) continue;
			int slice = (int) ((Math.atan2(z + 0.5, x + 0.5) + Math.PI) / (Math.PI / 4)) % 8;
			v.set(x, y, z, shade(panels[slice % 4], 0.92 + y * 0.03));
		}
		for (int x = -7; x < 7; x++) for (int z = -15; z < -6; z++) if (Math.hypot((x + 0.5) / 7, (z + 7) / 7.5) < 1) v.set(x, 0, z, shade(main, 1.1));
		v.box(-1, 7, -1, 2, 3, 2, 0xFFD34D);
		Voxels blades = voxels().ball(0, 10.5, 0, 1.6, 1.2, 1.6, 0xF4EFEA);
		for (int side : new int[] {-1, 1}) blades.ball(side * 5, 10.5, 0, 4.4, 0.6, 1.9, side < 0 ? 0xFF5A5F : 0x4DA3FF);
		return s(v).add(blades, m -> Shape.turn(U, 0, 0, 0, 0, m.time() * 24, 0));
	}

	static Shape mushroom(int cap) {
		Voxels v = voxels();
		double[][] spots = {{0, 9.5, 0, 3}, {8, 6, -5, 2.6}, {-7, 7, -6, 2.8}, {-9, 4, 5, 2.5}, {5, 7, 7, 2.6}, {0, 4, -11.5, 2.4}, {11.5, 3, 3, 2.1}, {-1, 4, 11.5, 2.4}, {-12, 2.5, -2, 1.8}};
		for (int x = -14; x < 14; x++) for (int y = -1; y < 11; y++) for (int z = -14; z < 14; z++) {
			double px = x + 0.5, py = y + 0.5, pz = z + 0.5;
			if (Math.pow(Math.hypot(px, pz) / 13, 2) + Math.pow(py / 10, 2) > 1) continue;
			int color = shade(cap, 0.8 + y * 0.035);
			for (double[] s : spots) if (Math.sqrt(Math.pow(px - s[0], 2) + Math.pow(py - s[1], 2) + Math.pow(pz - s[2], 2)) < s[3]) color = 0xFFF4E2;
			if (y < 0) color = ((int) (Math.atan2(pz, px) * 12) & 1) == 0 ? 0xF3DFC0 : 0xD9BE98;
			v.set(x, y, z, color);
		}
		return s(v);
	}

	static Shape sleepyCat(int patch) {
		Voxels body = voxels(), head = voxels(), tail = voxels();
		for (int x = -7; x < 7; x++) for (int y = 0; y < 8; y++) for (int z = -6; z < 9; z++) {
			if (Math.pow((x + 0.5) / 6.2, 2) + Math.pow((y - 1.0) / 6, 2) + Math.pow((z - 1.0) / 7.6, 2) <= 1) body.set(x, y, z, calico(x + 3, z + y, patch));
		}
		head.ball(0, 3.6, -7, 4.6, 3.7, 3.6, 0xFBF3E8);
		for (int x = -5; x < 5; x++) for (int y = 3; y < 8; y++) for (int z = -10; z < -3; z++) {
			if (Math.pow((x + 0.5) / 4.6, 2) + Math.pow((y + 0.5 - 3.6) / 3.7, 2) + Math.pow((z + 0.5 + 7) / 3.6, 2) <= 1 && Math.abs(x + 0.5) > 1) head.set(x, y, z, x < 0 ? patch : 0x3A3238);
		}
		for (int side : new int[] {-1, 1}) {
			int left = side < 0 ? -4 : 2, fur = side < 0 ? patch : 0x3A3238;
			head.box(left, 6, -7, 2, 2, 2, fur).set(side < 0 ? -4 : 3, 8, -7, fur).set(side < 0 ? -4 : 3, 8, -6, fur);
			// Closed, happy eyes.
			head.box(side < 0 ? -3 : 1, 4, -11, 2, 1, 1, 0x2A2026);
		}
		head.box(-1, 3, -11, 2, 1, 1, 0xFF8FA3).box(-1, 2, -11, 2, 1, 1, 0xEBDCCB);
		body.ball(-3, 0.8, -7, 1.6, 1.2, 2, 0xFBF3E8).ball(3, 0.8, -7, 1.6, 1.2, 2, 0xFBF3E8);
		for (int i = 0; i < 12; i++) tail.ball(5 + Math.sin(i * 0.2) * 3, 1.6 - i * 0.55, 6 - i * 0.35, 1.4, 1.4, 1.4, i > 8 ? 0x3A3238 : i > 4 ? patch : 0xFBF3E8);
		return s(head).add(body, m -> {
			double breath = 1 + m.wave(70, 0) * 0.03;
			net.minecraft.client.render.platform.GlStateManager.scaled(1, breath, 1);
		}).add(tail, m -> Shape.turn(U, 5, 1.6, 6, m.wave(60, 0) * 14, 0, m.wave(60, 0.2) * 12));
	}

	static int calico(double x, double y, int patch) {
		double a = Math.sin(x / 2.6 + Math.sin(y / 3.5) * 2) + Math.cos(y / 2.9 + x / 6);
		return a > 0.75 ? patch : a < -1 ? 0x3A3238 : 0xFBF3E8;
	}

	static Shape frog(int skin) {
		Voxels v = voxels(), eyes = voxels();
		for (int x = -10; x < 10; x++) for (int y = -2; y < 6; y++) for (int z = -10; z < 10; z++) {
			double r = Math.hypot(x + 0.5, z + 0.5);
			if (y < 0 ? r < 10 && r > 8.6 : Math.pow(r / 10, 2) + Math.pow(y / 6.0, 2) <= 1) v.set(x, y, z, shade(skin, 0.85 + y * 0.04));
		}
		for (int side : new int[] {-1, 1}) {
			v.ball(side * 5, 5, -5, 3.3, 3.3, 3, shade(skin, 1.05));
			eyes.ball(side * 5, 5.4, -6.4, 2.4, 2.4, 2.4, 0xFFFFFF).ball(side * 5, 5.4, -8.2, 1.2, 1.5, 1, 0x1C1A20).set(side * 5, 6, -10, 0xFFFFFF);
			v.box(side < 0 ? -8 : 6, 1, -9, 2, 1, 2, 0xFF9DB0);
		}
		for (int x = -4; x < 4; x++) v.set(x, Math.abs(x + 0.5) > 3 ? 2 : 1, -10, 0x2F6B2A).set(x, Math.abs(x + 0.5) > 3 ? 2 : 1, -11, 0x2F6B2A);
		return s(v).add(eyes, m -> {
			double open = 1 - pulse(m.time(), 95, 5) * 0.9;
			Shape.move(U, 0, 5.4, 0);
			net.minecraft.client.render.platform.GlStateManager.scaled(1, open, 1);
			Shape.move(U, 0, -5.4, 0);
		});
	}

	/** The top half of a ball, sitting on the head. */
	private static Voxels dome(double r, double h, int rgb) {
		Voxels v = voxels();
		for (int x = -11; x < 11; x++) for (int z = -11; z < 11; z++) for (int y = -1; y < h; y++) {
			double a = Math.hypot(x + 0.5, z + 0.5) / r, b = Math.max(0, y + 0.5) / h;
			if (a * a + b * b < 1) v.set(x, y, z, shade(rgb, 0.88 + b * 0.25));
		}
		return v;
	}

	static Shape viking(int steel) {
		Voxels v = dome(9, 9, steel);
		v.ring(0, -1, 0, 2, 9.7, 8, 0xD9A441).box(-1, 1, -10, 2, 6, 1, 0xD9A441).box(-1, 7, -8, 2, 2, 16, 0xD9A441).box(-1, 1, 9, 2, 6, 1, 0xD9A441).box(-1, -5, -10, 2, 5, 1, 0xC08F35);
		for (int i = 0; i < 8; i++) {
			double a = Math.PI * (i + 0.5) / 4;
			v.ball(Math.sin(a) * 9.6, 0, Math.cos(a) * 9.6, 0.9, 0.9, 0.9, 0xFFE3A0);
		}
		for (int side : new int[] {-1, 1}) for (int i = 0; i < 12; i++) {
			double t = i / 11.0, fat = 2.3 - t * 1.6;
			v.ball(side * (9 + Math.sin(t * 2) * 5.2), 3 + t * t * 10, 0, fat, fat, fat, i < 2 ? 0xD9A441 : mix(0xE9DCC0, 0x8A7454, t * t));
		}
		return s(v);
	}

	static Shape pirate(int cloth) {
		Voxels v = dome(8.6, 7, shade(cloth, 0.85));
		String[] skull = {".XXXXX.", "XXXXXXX", "XooXooX", "XooXooX", "XXXoXXX", ".XXXXX.", ".X.X.X."};
		for (int z : new int[] {-10, 8}) for (int x = -15; x < 15; x++) for (int y = -1; y < 12; y++) {
			double r = Math.hypot((x + 0.5) / 14.5, (y + 1) / 11.5);
			if (r < 1) v.box(x, y, z + (Math.abs(x + 0.5) > 9 ? z < 0 ? 2 : -2 : 0), 1, 1, 2, r > 0.88 ? 0xE8B84A : shade(cloth, 0.9 + y * 0.02));
		}
		for (int side : new int[] {-1, 1}) v.box(side < 0 ? -15 : 12, -1, -8, 3, 2, 16, shade(cloth, 0.8));
		for (int r = 0; r < skull.length; r++) for (int i = 0; i < 7; i++) if (skull[r].charAt(i) == 'X') v.set(i - 3, 8 - r, -11, 0xF6F0E4);
		Voxels feather = voxels();
		for (int i = 0; i < 13; i++) feather.box(9 + i / 3, 5 + i, -3 + i / 2, 1, 1, 1, 0xFFF6E8).box(9 + i / 3, 5 + i, -4 + i / 2 - (i > 2 && i < 11 ? 1 : 0), 1, 1, i > 2 && i < 11 ? 4 : 2, i % 3 == 0 ? 0xE8455A : 0xFF6B7A);
		return s(v).add(feather, m -> Shape.turn(U, 9, 5, -3, m.wave(42, 0) * 5 + m.speed() * 16, 0, m.wave(55, 0) * 4));
	}

	static Shape chef(int cloth) {
		Voxels v = voxels();
		for (int x = -10; x < 10; x++) for (int z = -10; z < 10; z++) {
			double r = Math.hypot(x + 0.5, z + 0.5), a = Math.atan2(z + 0.5, x + 0.5);
			if (r < 8.8) v.box(x, -1, z, 1, 7, 1, shade(cloth, ((int) Math.floor((a + 4) * 7) & 1) == 0 ? 0.9 : 1));
		}
		v.ball(0, 9, 0, 8.6, 5.4, 8.6, cloth);
		for (int i = 0; i < 7; i++) {
			double a = i * Math.PI * 2 / 7;
			v.ball(Math.sin(a) * 7, 9.5 + i % 2, Math.cos(a) * 7, 4.4, 4.6, 4.4, shade(cloth, i % 2 == 0 ? 1.02 : 0.95));
		}
		return s(v);
	}

	static Shape beanie(int wool) {
		Voxels v = voxels(), pom = voxels();
		for (int x = -11; x < 11; x++) for (int z = -11; z < 11; z++) for (int y = -3; y < 10; y++) {
			double r = Math.hypot(x + 0.5, z + 0.5), a = Math.atan2(z + 0.5, x + 0.5);
			boolean band = y < 2, rib = ((int) Math.floor((a + 4) * 8) & 1) == 0;
			if (band ? r < 9.8 && r > 8 : r / 9.2 * (r / 9.2) + y / 10.0 * (y / 10.0) < 1)
				v.set(x, y, z, band ? shade(wool, rib ? 1.2 : 0.95) : y == 4 || y == 5 ? 0xFFF3E4 : shade(wool, rib ? 1 : 0.88));
		}
		fluffBall(pom, 0, 12, 0, 3.4);
		return s(v).add(pom, m -> Shape.turn(U, 0, 9, 0, m.wave(31, 0) * 4 + m.speed() * 12, 0, m.wave(43, 0.2) * 5));
	}

	static Shape party(int paper) {
		Voxels v = voxels(), pom = voxels();
		for (int y = 0; y < 17; y++) for (int x = -8; x < 8; x++) for (int z = -8; z < 8; z++) {
			double r = Math.hypot(x + 0.5, z + 0.5), a = Math.atan2(z + 0.5, x + 0.5) / Math.PI / 2;
			if (r < 7 * (1 - y / 18.0)) v.set(x, y, z, ((int) Math.floor(a * 3 + y / 5.0 + 9) & 1) == 0 ? paper : 0xFFF6E8);
		}
		v.ring(0, 0, 0, 1, 7.8, 6, 0xFFD15C);
		for (int i = 0; i < 26; i++) {
			double a = hash(i, 81) * 7, b = hash(i, 82) * 7;
			pom.box((int) Math.round(Math.sin(a) * 2.6), 17 + (int) (Math.cos(b) * 2.2), (int) Math.round(Math.cos(a) * 2.6), 1, 1, 1, i % 3 == 0 ? 0xFFD15C : i % 3 == 1 ? 0x5CE1E6 : 0xFF6FA8);
		}
		pom.ball(0.5, 17, 0.5, 1.6, 1.6, 1.6, 0xFFF6E8);
		return s(v).add(pom, m -> Shape.turn(U, 0.5, 17, 0.5, 0, m.time() * 3, 0));
	}

	static Shape cowboy(int felt) {
		Voxels v = voxels();
		for (int x = -15; x < 15; x++) for (int z = -14; z < 14; z++) {
			double a = (x + 0.5) / 14.5, b = (z + 0.5) / 13.5, r = Math.hypot(a, b);
			if (r < 1) v.box(x, (int) Math.round(Math.pow(Math.abs(a), 2.4) * 6 - Math.abs(b) * 1.2), z, 1, 1, 1, shade(felt, r > 0.92 ? 0.7 : 0.95));
		}
		for (int y = 0; y < 11; y++) for (int x = -9; x < 9; x++) for (int z = -9; z < 9; z++) {
			double r = Math.hypot((x + 0.5) / (8.2 - y * 0.16), (z + 0.5) / (8.8 - y * 0.12)), dent = 9.5 - Math.max(0, 2.4 - Math.abs(x + 0.5)) * 1.1 - Math.max(0, -z - 3) * 0.35;
			if (r < 1 && y < dent) v.set(x, y, z, y < 3 ? y == 1 ? 0xE8C27A : 0x4A2B1C : shade(felt, 0.9 + y * 0.022));
		}
		v.box(-1, 0, -10, 3, 3, 1, 0xFFD15C).set(0, 1, -10, 0xE8884A);
		return s(v);
	}

	static Shape bunny(int fur) {
		Shape s = new Shape();
		for (int side : new int[] {-1, 1}) {
			Voxels ear = voxels();
			for (int y = -1; y < 19; y++) for (int x = -3; x < 3; x++) {
				double t = (y + 1) / 20.0, half = 1.5 + Math.sin(Math.pow(t, 0.8) * Math.PI) * 1.8;
				if (Math.abs(x + 0.5) > half || y > 17 && Math.abs(x + 0.5) > 1) continue;
				ear.box(x + side * 4, y, 0, 1, 1, 2, shade(fur, 0.86 + t * 0.18));
				if (y > 1 && y < 16 && Math.abs(x + 0.5) < half - 1) ear.set(x + side * 4, y, 0, shade(0xFFA9BC, 0.85 + t * 0.2));
				else ear.set(x + side * 4, y, -1, shade(fur, 1 + t * 0.12));
			}
			s.add(ear, m -> Shape.turn(U, side * 4, 0, 1, 6 + m.wave(58, side * 0.2) * 5 + m.speed() * 26 + 16 * pulse(m.time() + side * 31, side < 0 ? 120 : 170, 8), 0, side * 8));
		}
		return s;
	}

	static Shape unicorn(int mane) {
		Voxels horn = voxels(), hair = voxels();
		for (int y = 0; y < 16; y++) for (int x = -3; x < 3; x++) for (int z = -3; z < 3; z++) {
			double r = Math.hypot(x + 0.5, z + 0.5), a = Math.atan2(z + 0.5, x + 0.5) / Math.PI / 2;
			if (r < 2.9 * (1 - y / 17.0)) horn.set(x, y, z - 6, Math.floorMod((int) Math.floor((a + y / 4.0) * 2), 2) == 0 ? 0xFFF3C4 : 0xFFC95C);
		}
		int[] colors = {mane, shade(mane, 1.35), 0x9FD8FF, 0xC9A9FF};
		for (int i = 0; i < 15; i++) {
			double z = -3 + i * 0.95, y = 2.2 - Math.pow(Math.max(0, i - 6) / 4.0, 2) * 2.3;
			hair.ball((i % 3 - 1) * 0.9, y, z, 2.5, 2.4, 1.9, colors[i % 4]);
		}
		Shape s = new Shape().glow(horn, m -> Shape.turn(U, 0, 0, -6, 14, 0, 0)).add(hair, m -> Shape.turn(U, 0, 1, 2, m.wave(40, 0) * 2 - m.speed() * 6, 0, 0));
		for (int side : new int[] {-1, 1}) {
			Voxels ear = voxels();
			for (int y = -1; y < 6; y++) ear.box((int) (side * 6 - (3 - y * 0.45)), y, 0, Math.max(1, (int) ((3 - y * 0.45) * 2)), 1, 2, 0xFFF9F2);
			ear.box(side * 6 - 1, 0, -1, 2, 3, 1, 0xFFA9BC);
			s.add(ear, m -> Shape.turn(U, side * 6, 0, 0, 0, 0, side * -(10 + 14 * pulse(m.time() + side * 19, 140, 6))));
		}
		return s;
	}

	static Shape duck(int body) {
		Voxels v = voxels();
		v.ball(0, 4, 1, 5.4, 4.2, 6.8, body).ball(0, 6.5, 7, 2, 1.8, 2.2, shade(body, 1.1)).ball(0, 10.5, -3, 4.1, 3.9, 4, shade(body, 1.08));
		v.box(-2, 9, -9, 4, 1, 3, 0xFF8A3A).box(-2, 10, -8, 4, 1, 2, 0xFF9E4F);
		for (int side : new int[] {-1, 1}) v.box(side < 0 ? -3 : 2, 11, -7, 1, 2, 1, 0x1C1720).set(side < 0 ? -3 : 2, 12, -7, 0xFFFFFF).ball(side * 5.2, 4.8, 2, 1.1, 2.2, 3.8, shade(body, 0.86));
		return new Shape().add(v, m -> Shape.turn(U, 0, 0, 0, m.wave(37, 0) * 4 + m.speed() * 6 * m.wave(9, 0), 0, m.wave(29, 0.3) * 5));
	}

	static Shape fishbowl(int fish) {
		Voxels glass = voxels(), water = voxels(), base = voxels(), body = voxels(), tail = voxels();
		for (int x = -10; x < 10; x++) for (int y = 0; y < 18; y++) for (int z = -10; z < 10; z++) {
			double r = Math.sqrt(Math.pow(x + 0.5, 2) + Math.pow(y - 7.5, 2) + Math.pow(z + 0.5, 2));
			if (y < 15 && r < 9.4 && r > 8.4) glass.set(x, y, z, 0xE4F7FF);
			if (y == 14 && r < 10.6 && r > 8.8) base.set(x, y, z, 0xDDF4FF);
			if (r < 8.4 && y < 3) base.set(x, y, z, hash(x * 7 + y, z) > 0.75 ? 0xFF9EC4 : hash(x, z * 3 + y) > 0.5 ? 0xF3DDA8 : 0xE2C481);
			if (r < 8.4 && y == 11) water.set(x, y, z, 0x8AD8FF);
		}
		for (int i = 0; i < 7; i++) base.set(-4 + (int) Math.round(Math.sin(i * 0.9)), 3 + i, 3, 0x4FB866).set(4 + (int) Math.round(Math.cos(i)), 3 + i * 2 / 3, 2, 0x6CCB74);
		body.ball(0, 7.5, -4.5, 2.9, 1.9, 1.3, fish).box(-3, 8, -6, 1, 1, 3, 0x1C1720).box(0, 6, -6, 1, 3, 3, 0xFFFFFF);
		tail.box(2, 7, -5, 2, 1, 1, shade(fish, 0.9)).box(4, 6, -5, 1, 3, 1, shade(fish, 0.8));
		Shape.Pose swim = m -> {
			Shape.turn(U, 0, 0, 0, 0, -m.time() * 2.6, 0);
			Shape.move(U, 0, m.wave(50, 0) * 1.4, 0);
		};
		return new Shape().add(base).add(body, swim).add(tail, m -> {
			swim.apply(m);
			Shape.turn(U, 2, 7, -5, 0, m.wave(8, 0) * 30, 0);
		}).glass(water, 0.5f, false, null).glass(glass, 0.22f, false, null);
	}

	static Shape pumpkin(int skin) {
		Voxels v = voxels(), face = voxels();
		for (int x = -10; x < 10; x++) for (int y = -14; y < 5; y++) for (int z = -10; z < 10; z++) {
			double a = Math.atan2(z + 0.5, x + 0.5), rib = 0.5 + 0.5 * Math.cos(a * 8), r = Math.sqrt(Math.pow(x + 0.5, 2) + Math.pow((y + 5) * 1.03, 2) + Math.pow(z + 0.5, 2)), most = 9.4 + rib * 0.7;
			if (r > most || r < most - 1.6) continue;
			// Open at the bottom, with your head inside.
			if (y < -13) continue;
			v.set(x, y, z, shade(skin, 0.72 + rib * 0.36 + y * 0.008));
		}
		String[] cut = {"..X......X..", ".XXX....XXX.", ".XXX....XXX.", "............", ".....XX.....", "............", "XX.X.XX.X.XX", ".XXXXXXXXXX.", "..XX.XX.XX.."};
		for (int row = 0; row < cut.length; row++) for (int col = 0; col < 12; col++) if (cut[row].charAt(col) == 'X') {
			int x = col - 6, y = -1 - row;
			for (int z = -11; z < -5; z++) v.clear(x, y, z, 1, 1, 1);
			face.set(x, y, -8, row > 6 ? 0xFFD75A : 0xFFE98A);
		}
		v.box(-1, 5, -1, 2, 3, 2, 0x5E8A3A).box(0, 7, -2, 2, 1, 2, 0x4F7A32);
		return new Shape().add(v).glow(face, null);
	}

	static Shape cone(int plastic) {
		Voxels v = voxels();
		v.box(-9, 0, -9, 18, 1, 18, shade(plastic, 0.8));
		for (int y = 1; y < 18; y++) v.ring(0, y, 0, 1, 7.6 - y * 0.37, y > 15 ? 0 : 5.6 - y * 0.37, y > 4 && y < 9 || y > 12 && y < 15 ? 0xF7F3EC : shade(plastic, 0.95 + y * 0.012));
		return s(v);
	}

	static Shape cupcake(int icing) {
		Voxels v = voxels(), cherry = voxels();
		for (int y = 0; y < 6; y++) for (int x = -9; x < 9; x++) for (int z = -9; z < 9; z++) {
			double r = Math.hypot(x + 0.5, z + 0.5), most = 6.8 + y * 0.32;
			if (r < most) v.set(x, y, z, (int) Math.floor((Math.atan2(z + 0.5, x + 0.5) + Math.PI) * 5) % 2 == 0 ? 0xE9B872 : 0xC98F4E);
		}
		// The icing goes round and up.
		for (int i = 0; i < 90; i++) {
			double a = i * 0.24, up = i / 90.0, r = 6.6 * (1 - up);
			v.ball(Math.cos(a) * r, 6.5 + up * 9, Math.sin(a) * r, 2.7 - up, 1.7, 2.7 - up, shade(icing, 0.92 + 0.16 * Math.sin(a) + up * 0.1));
		}
		int[] sugar = {0xFF5F8F, 0x5CC8FF, 0xFFE08A, 0x8AE08A};
		for (int i = 0; i < 16; i++) {
			double a = i * 2.4, r = 8.2 - i * 0.28;
			v.ball(Math.cos(a) * r, 7.5 + i * 0.42, Math.sin(a) * r, 0.7, 0.7, 0.7, sugar[i % 4]);
		}
		cherry.ball(0, 17.5, 0, 2.2, 2.1, 2.2, 0xD8203A).set(-1, 18, -2, 0xFFB0BC).box(0, 19, 0, 1, 3, 1, 0x4F7A32);
		return new Shape().add(v).add(cherry, m -> Shape.turn(U, 0, 16, 0, 0, 0, m.wave(33, 0) * 4));
	}

	static Shape graduate(int cloth) {
		Voxels v = voxels(), tassel = voxels();
		v.ring(0, 0, 0, 4, 8.3, 6.8, shade(cloth, 0.85)).box(-11, 4, -11, 22, 1, 22, cloth).box(-10, 5, -10, 20, 1, 20, shade(cloth, 1.15)).box(-1, 6, -1, 2, 1, 2, 0xFFC94D);
		for (int i = 0; i < 11; i++) v.set(i, 6, 0, 0xFFC94D);
		tassel.box(11, 0, 0, 1, 6, 1, 0xFFC94D).box(10, -4, -1, 3, 4, 3, 0xFFC94D).box(10, -1, -1, 3, 1, 3, 0xD99A2B);
		return new Shape().add(v).add(tassel, m -> Shape.turn(U, 11, 6, 0, m.wave(31, 0) * 8 + m.speed() * 16 * m.wave(8, 0), 0, m.wave(43, 0.2) * 8));
	}

	static Shape antennae(int glow) {
		Voxels band = voxels().ring(0, -4, 0, 1, 8.4, 7.4, 0x3A3448);
		Shape s = new Shape().add(band);
		for (int side : new int[] {-1, 1}) {
			Voxels stalk = voxels(), tip = voxels();
			for (int y = 0; y < 13; y++) stalk.set((int) Math.round(side * (4 + y * y * 0.02)) - (side > 0 ? 0 : 1), y, 0, shade(0x4A4460, 1 + y * 0.03));
			tip.ball(side * 7.4, 14.5, 0.5, 2.3, 2.3, 2.3, glow);
			Shape.Pose sway = m -> Shape.turn(U, side * 4, 0, 0, m.wave(26, side * 0.2) * 7 + m.speed() * 10, 0, side * m.wave(35, 0) * 8);
			s.add(stalk, sway).glow(tip, sway);
		}
		return s;
	}
}
