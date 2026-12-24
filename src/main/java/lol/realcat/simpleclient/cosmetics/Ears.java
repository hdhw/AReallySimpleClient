package lol.realcat.simpleclient.cosmetics;

import static lol.realcat.simpleclient.cosmetics.Hats.U;
import static lol.realcat.simpleclient.cosmetics.Paint.*;

/** Ears for every kind of critter. Same cells as the hats. Each one twitches by itself now and then. */
final class Ears {
	private static final int PINK = 0xFF9DB0;

	private interface Paint2 {
		int at(int x, int y, boolean inner, int side);
	}

	private Ears() {}

	private static Voxels voxels() {
		return new Voxels(U);
	}

	/** A pair of pointed ears, {@code tall} cells high and {@code wide} at the bottom. */
	private static Shape pointed(int tall, double wide, double apart, double lean, boolean glow, Paint2 paint) {
		Shape s = new Shape();
		for (int side : new int[] {-1, 1}) {
			Voxels ear = voxels();
			for (int y = -1; y < tall; y++) {
				double half = wide * Math.pow(1 - (y + 1) / (tall + 1.5), 0.85), edge = 1.15;
				for (int x = -7; x < 7; x++) {
					if (Math.abs(x + 0.5) > half) continue;
					boolean inner = Math.abs(x + 0.5) < half - edge && y < tall - 2;
					int cx = x + (int) (side * apart);
					ear.box(cx, y, 0, 1, 1, 2, shade(paint.at(x, y, false, side), 0.82 + y * 0.04));
					ear.set(cx, y, inner ? 0 : -1, shade(paint.at(x, y, inner, side), (inner ? 0.78 : 0.97) + y * 0.045));
				}
			}
			twitch(s, ear, side, apart, lean, glow);
		}
		return s;
	}

	private static void twitch(Shape s, Voxels ear, int side, double apart, double lean, boolean glow) {
		Shape.Pose pose = m -> Shape.turn(U, side * apart, 0, 1, 0, side * -10, side * (lean + 14 * Hats.pulse(m.time() + side * 23, side < 0 ? 90 : 130, 5) + 9 * Hats.pulse(m.time() + side * 23 - 7, side < 0 ? 90 : 130, 5) + m.speed() * 10));
		if (glow) s.glow(ear, pose);
		else s.add(ear, pose);
	}

	static Shape calico(int ginger) {
		return pointed(9, 4.1, 5, 8, false, (x, y, inner, side) -> inner ? PINK : side < 0 ? hash(x + 9, y) > 0.72 && y > 3 ? 0xF7EFE4 : ginger : hash(x + 40, y / 2) > 0.8 ? ginger : 0x3A3340);
	}

	/** Tall, with a tuft of hair on each tip. */
	static Shape lynx(int fur) {
		return pointed(13, 4.4, 5, 10, false, (x, y, inner, side) -> inner ? 0xF2DCC4 : y > 8 ? 0x2B2530 : (x + y * 3) % 7 == 0 ? shade(fur, 0.75) : fur);
	}

	static Shape fox(int fur) {
		return pointed(11, 4.6, 5, 7, false, (x, y, inner, side) -> inner ? 0xFFF3E6 : y > 6 ? 0x35262A : fur);
	}

	static Shape wolf(int fur) {
		return pointed(10, 4.3, 5, 4, false, (x, y, inner, side) -> inner ? 0xD9C9C4 : hash(x + side * 20, y) > 0.7 ? shade(fur, 1.25) : y > 7 ? shade(fur, 0.6) : fur);
	}

	static Shape neon(int light) {
		return pointed(9, 4.2, 5, 8, true, (x, y, inner, side) -> inner ? shade(light, 0.22) : shade(light, 1 + y * 0.05));
	}

	/** Small ears that fold forwards. */
	static Shape fold(int fur) {
		Shape s = new Shape();
		for (int side : new int[] {-1, 1}) {
			Voxels ear = voxels();
			for (int y = 0; y < 5; y++) {
				double half = 3.9 - y * 0.35;
				for (int x = -4; x < 4; x++) if (Math.abs(x + 0.5) < half) {
					ear.box(x + side * 5, y < 3 ? y - 1 : 5 - y, y < 3 ? 0 : -2, 1, 1, 2, shade(fur, 0.88 + y * 0.05));
					if (y > 1) ear.set(x + side * 5, 2, -y + 1, shade(fur, 1.12));
				}
			}
			twitch(s, ear, side, 5, 5, false);
		}
		return s;
	}

	/** Cat ears dressed up with a bow and a bell. */
	static Shape ribbon(int ribbon) {
		Shape s = pointed(8, 3.9, 5, 8, false, (x, y, inner, side) -> inner ? PINK : 0xF7EFE8);
		Voxels bow = voxels(), bell = voxels();
		for (int side : new int[] {-1, 1}) bow.ball(6 + side * 2.4, 1, -3, 2.1, 1.9, 1.1, shade(ribbon, 1)).box(side < 0 ? 4 : 7, -3, -3, 1, 3, 1, shade(ribbon, 0.8));
		bow.ball(6, 1, -3.4, 1, 1, 1, shade(ribbon, 1.35));
		bell.ball(6, -1.6, -4.4, 1.7, 1.7, 1.5, 0xFFD24D).box(5, -3, -6, 2, 1, 1, 0x7A5520);
		return s.add(bow).add(bell, m -> Shape.turn(U, 6, 0, -4, m.wave(24, 0) * (5 + m.speed() * 16), 0, m.wave(31, 0.3) * (6 + m.speed() * 18)));
	}

	private static Shape rounded(int fur, int inside, double r, double apart, double up) {
		Shape s = new Shape();
		for (int side : new int[] {-1, 1}) {
			Voxels ear = voxels().ball(side * apart, up, 1, r, r, 1.3, fur).ball(side * apart, up - 0.3, -0.2, r - 1.3, r - 1.3, 1, inside);
			twitch(s, ear, side, apart, 4, false);
		}
		return s;
	}

	static Shape bear(int fur) {
		return rounded(fur, shade(fur, 1.45), 3.3, 5.6, 1.6);
	}

	static Shape mouse(int fur) {
		return rounded(fur, 0xFFB3C1, 5.4, 7, 3.6);
	}
}
