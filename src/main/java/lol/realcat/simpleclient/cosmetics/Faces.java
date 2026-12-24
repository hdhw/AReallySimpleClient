package lol.realcat.simpleclient.cosmetics;

import static lol.realcat.simpleclient.cosmetics.Hats.U;
import static lol.realcat.simpleclient.cosmetics.Paint.*;

/** Things worn on the face. Same cells as the hats: the head's top is at y 0, the eyes sit around y -8 and the skin's outer layer ends at z -8.5. */
final class Faces {
	private static final int Z = -10;

	private interface Lens {
		/** Distance from the rim: below 0 is glass, 0 to 1 is frame. */
		double at(double dx, double dy);
	}

	private Faces() {}

	private static Voxels voxels() {
		return new Voxels(U);
	}

	private static Shape glasses(int frame, int glass, float alpha, Lens lens) {
		Voxels rim = voxels(), panes = voxels();
		for (int side : new int[] {-1, 1}) {
			for (int x = -9; x < 9; x++) for (int y = -15; y < 0; y++) {
				if ((x + 0.5) * side < 0) continue;
				double dx = (x + 0.5) * side - 4.4, dy = y + 0.5 + 7.6, d = lens.at(dx, dy);
				if (d < 0) panes.set(x, y, Z, dx * 0.7 + dy > 0.6 && dx * 0.7 + dy < 1.8 ? shade(glass, 1.7) : shade(glass, 1 + dy * 0.05));
				else if (d <= 1) rim.box(x, y, Z, 1, 1, 1, shade(frame, 1 + dy * 0.04)).set(x, y, Z - 1, shade(frame, 1.1 + dy * 0.04));
			}
			rim.box(side < 0 ? -10 : 9, -8, Z, 1, 1, 12, shade(frame, 0.85)).box(side < 0 ? -10 : 8, -8, Z, 2, 1, 1, frame);
		}
		rim.box(-1, -8, Z, 2, 1, 1, frame);
		return new Shape().add(rim).glass(panes, alpha, false, null);
	}

	/** :3 */
	static Shape catMouth(int ink) {
		Voxels v = voxels();
		String[] art = {"...XXX...", "....X....", "X...X...X", ".XXX.XXX."};
		for (int r = 0; r < art.length; r++) for (int i = 0; i < 9; i++) if (art[r].charAt(i) == 'X') v.set(i - 4, -10 - r, Z + 1, r == 0 || r == 1 ? 0xFF8FA3 : ink);
		return new Shape().add(v);
	}

	static Shape starEyes(int light) {
		String[] art = {"...X...", "...X...", "XXXXXXX", ".XXXXX.", "..XXX..", ".XX.XX."};
		Shape s = new Shape();
		for (int side : new int[] {-1, 1}) {
			Voxels star = voxels();
			for (int r = 0; r < art.length; r++) for (int i = 0; i < 7; i++) if (art[r].charAt(i) == 'X') star.set(i - 3 + (side < 0 ? -5 : 4), -5 - r, Z + 1, shade(light, r < 3 ? 1.25 : 0.95));
			s.glow(star, m -> Shape.turn(U, side * 4.5, -8, Z, 0, 0, m.wave(40, 0) * 12 * side));
		}
		return s;
	}

	static Shape shades(int frame) {
		return glasses(frame, 0x1D1A26, 0.92f, (x, y) -> Math.max(Math.abs(x) - 2.9, Math.max(y - 1.6, -y - 2.2 + Math.abs(x) * 0.25)));
	}

	static Shape round(int frame) {
		return glasses(frame, 0xCFEFFF, 0.35f, (x, y) -> Math.hypot(x, y) - 2.7);
	}

	static Shape hearts(int frame) {
		return glasses(frame, shade(frame, 1.3), 0.6f, (x, y) -> {
			double a = Math.abs(x) / 3.6, b = y / 3.4 + 0.15 - Math.sqrt(a) * 0.55;
			return (Math.sqrt(a * a + b * b * 1.5) - 0.8) * 3.4;
		});
	}

	static Shape pixel(int frame) {
		String[] art = {"XXXXXXXXXXXXXXXXXX", ".XWXXXXX..XWXXXXX.", ".XXWXXXX..XXWXXXX.", "..XXXXX....XXXXX.."};
		Voxels v = voxels();
		for (int row = 0; row < art.length; row++) for (int i = 0; i < 18; i++) {
			char c = art[row].charAt(i);
			if (c != '.') v.box(i - 9, -7 - row, Z, 1, 1, 2, c == 'W' ? 0xFFFFFF : shade(frame, 1));
		}
		v.box(-10, -7, Z, 1, 1, 12, frame).box(9, -7, Z, 1, 1, 12, frame);
		// They slide down onto your nose every now and then.
		return new Shape().add(v, m -> Shape.move(U, 0, Hats.pulse(m.time() + 60, 220, 14) * 5, 0));
	}

	static Shape monocle(int gold) {
		Voxels v = voxels(), glass = voxels(), chain = voxels();
		for (int x = 0; x < 9; x++) for (int y = -13; y < -3; y++) {
			double r = Math.hypot(x + 0.5 - 4.2, y + 0.5 + 8.3);
			if (r < 2.7) glass.set(x, y, Z, x - y > 13 && x - y < 15 ? 0xFFFFFF : 0xCFEFFF);
			else if (r < 3.8) v.box(x, y, Z - 1, 1, 1, 2, shade(gold, 1 + (y + 8) * 0.06));
		}
		for (int i = 0; i < 9; i++) chain.set((int) (7.5 + Math.sin(i * 0.45) * 1.6), -10 - i, Z + i / 4, i % 2 == 0 ? gold : shade(gold, 0.75));
		return new Shape().add(v).add(chain, m -> Shape.turn(U, 7.5, -10, Z, m.wave(38, 0) * 3 + m.speed() * 10, 0, m.wave(46, 0) * 6)).glass(glass, 0.4f, false, null);
	}

	static Shape visor(int light) {
		Voxels shell = voxels(), glow = voxels();
		for (int x = -10; x < 10; x++) for (int y = -11; y < -4; y++) {
			boolean edge = y == -11 || y == -5 || Math.abs(x + 0.5) > 9;
			int z = Z + (Math.abs(x + 0.5) > 8 ? 1 : 0);
			if (edge) shell.box(x, y, z, 1, 1, 2, 0x2B2936);
			else glow.set(x, y, z, shade(light, 0.7 + (y + 11) * 0.09));
		}
		for (int side : new int[] {-10, 9}) shell.box(side, -10, Z + 1, 1, 4, 8, 0x3A3746).box(side, -10, -1, 1, 5, 4, 0x2B2936);
		Voxels scan = voxels().box(-2, -10, Z - 1, 4, 5, 1, shade(light, 1.7));
		return new Shape().add(shell).glow(glow, null).glass(scan, 0.7f, true, m -> Shape.move(U, m.wave(64, 0) * 6.5, 0, 0));
	}

	/** A band around the whole head, tilted by {@code tilt} cells from one side to the other. */
	private static void strap(Voxels v, int y, double tilt, int h, int rgb) {
		for (int i = -10; i < 10; i++) {
			int up = y + (int) Math.round(tilt * i / 10.0);
			v.box(i, up, Z, 1, h, 1, rgb).box(i, up, 9, 1, h, 1, rgb);
		}
		for (int z = Z; z < 10; z++) v.box(-10, y - (int) Math.round(tilt), z, 1, h, 1, rgb).box(9, y + (int) Math.round(tilt), z, 1, h, 1, rgb);
	}

	static Shape eyepatch(int cloth) {
		Voxels v = voxels();
		strap(v, -7, 3, 1, shade(cloth, 0.8));
		for (int x = -9; x < 1; x++) for (int y = -14; y < -4; y++) {
			double r = Math.hypot((x + 0.5 + 4.2) / 3.7, (y + 0.5 + 8.6) / (y > -8 ? 2.8 : 3.8));
			if (r < 1) v.set(x, y, Z - 1, r > 0.75 ? shade(cloth, 1.5) : cloth).set(x, y, Z, cloth);
		}
		return new Shape().add(v);
	}

	static Shape bandana(int cloth) {
		Voxels v = voxels(), knot = voxels();
		for (int y = -16; y < -9; y++) for (int i = -10; i < 10; i++) {
			int fold = shade(cloth, 0.92 + Math.sin(i * 0.8 + y * 0.6) * 0.07 + (y == -10 ? 0.2 : 0));
			boolean dot = Math.floorMod(i + (y & 2) * 2, 5) == 0 && y % 2 == 0;
			// The front hangs in a point.
			if (y >= -13 - (10 - Math.abs(i + 0.5)) * 0.35) v.set(i, y, Z, dot ? 0xFFF6E8 : fold);
			if (y < -13) continue;
			v.set(-10, y, i, dot ? 0xFFF6E8 : fold).set(9, y, i, dot ? 0xFFF6E8 : fold).set(i, y, 9, fold);
		}
		knot.ball(0, -11, 11, 1.8, 1.6, 1.4, shade(cloth, 1.15));
		for (int side : new int[] {-1, 1}) for (int i = 0; i < 9; i++) knot.box((int) (side * (1 + i * 0.45)) - 1, -12 - i, 11 + i / 3, 2, 1, 1, shade(cloth, 1.05 - i * 0.03));
		return new Shape().add(v).add(knot, m -> Shape.turn(U, 0, -11, 10, m.wave(34, 0) * 6 + m.speed() * 40, 0, m.wave(47, 0) * 5));
	}

	static Shape whiskers(int hair) {
		Shape s = new Shape().add(voxels().box(-2, -10, Z - 1, 4, 1, 2, 0xFF9DB0).box(-1, -11, Z - 1, 2, 1, 2, 0xF27F98).box(-1, -13, Z, 2, 1, 1, 0x6A3A48).set(-2, -12, Z, 0x6A3A48).set(1, -12, Z, 0x6A3A48));
		for (int side : new int[] {-1, 1}) {
			Voxels v = voxels();
			for (int row = -1; row <= 1; row++) for (int i = 0; i < 9; i++) v.set(side * (4 + i) - (side < 0 ? 1 : 0), -11 + row * 2 + (int) Math.round(row * i * 0.28), Z + i / 4, shade(hair, 1 - i * 0.02));
			s.add(v, m -> Shape.turn(U, side * 4, -11, Z, 0, 0, side * (m.wave(60, 0) * 3 + 11 * Hats.pulse(m.time(), 85, 4) - 9 * Hats.pulse(m.time() + 80, 85, 4))));
		}
		return s;
	}

	static Shape blush(int pink) {
		Voxels v = voxels();
		for (int side : new int[] {-1, 1}) for (int x = -9; x < 9; x++) for (int y = -14; y < -9; y++) {
			double r = Math.hypot(((x + 0.5) * side - 5.5) / 2.6, (y + 0.5 + 11.5) / 1.7);
			if (r < 1) v.set(x, y, -9, Math.floorMod(x * side + y, 3) == 0 ? shade(pink, 0.8) : pink);
		}
		return new Shape().glass(v, 0.75f, false, null);
	}

	static Shape moustache(int hair) {
		Voxels v = voxels();
		for (int x = -10; x < 10; x++) for (int y = -15; y < -7; y++) {
			double a = Math.abs(x + 0.5), middle = -11.2 - Math.sin(a * 0.42) * 1.5 + Math.max(0, a - 6) * 1.15, thick = 1.7 * Math.sqrt(Math.max(0, 1 - Math.pow((a - 3) / 6.8, 2))) + 0.35;
			if (Math.abs(y + 0.5 - middle) < thick) v.box(x, y, Z - (a < 6 ? 1 : 0), 1, 1, a < 6 ? 2 : 1, shade(hair, 1 + ((x + y & 1) == 0 ? 0.12 : -0.05)));
		}
		return new Shape().add(v, m -> Shape.turn(U, 0, -11, Z, 0, 0, 5 * Hats.pulse(m.time(), 110, 6) - 5 * Hats.pulse(m.time() + 104, 110, 6)));
	}

	static Shape fish(int scales) {
		Voxels body = voxels(), tail = voxels();
		for (int x = -8; x < 7; x++) for (int y = -16; y < -8; y++) for (int z = -13; z < -8; z++) {
			double a = (x + 0.5 + 1) / 7, b = (y + 0.5 + 12) / 2.9, c = (z + 0.5 + 11) / 1.9;
			if (a * a + b * b + c * c < 1) body.set(x, y, z, b < -0.2 ? shade(scales, 1.6) : (x + (y & 1) & 3) == 0 ? shade(scales, 0.82) : scales);
		}
		body.box(-7, -12, -13, 1, 1, 1, 0x1C1720).box(-7, -12, -10, 1, 1, 1, 0x1C1720).box(-2, -9, -11, 4, 1, 1, shade(scales, 0.7));
		for (int i = 0; i < 5; i++) tail.box(5 + i, -12 - i / 2 - 1, -11, 1, 2 + i / 2 * 2, 1, shade(scales, 0.75 + i * 0.06));
		return new Shape().add(body).add(tail, m -> Shape.turn(U, 5, -12, -11, 0, m.wave(9, 0) * 24 * (0.35 + Math.max(0, m.wave(70, 0))), 0));
	}
}
