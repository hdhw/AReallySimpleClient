package lol.realcat.simpleclient.cosmetics;

import static lol.realcat.simpleclient.cosmetics.Paint.*;

/** Tails. The root is at 0 and they are built straight backwards, then bent joint by joint. */
final class Tails {
	private static final double U = 0.6;

	private interface Slice {
		/** The colour at {@code along}, from 0 at the root to 1 at the tip. */
		int at(double along, int x, int y);
	}

	private interface Thick {
		double at(double along);
	}

	private Tails() {}

	private static Voxels voxels() {
		return new Voxels(U);
	}

	/** Bends every joint up to number {@code k}. The first one lifts the whole tail, and more so when you run. */
	private static void bend(Shape.Motion m, int k, int step, double lift, double curl, double wag, double fan) {
		if (fan != 0) Shape.turn(U, 0, 0, 0, 0, fan, 0);
		for (int j = 0; j <= k; j++) {
			double wave = m.wave(62 - m.speed() * 34, -j * 0.09 + fan * 0.01), nod = m.wave(83, -j * 0.07 + fan * 0.013);
			Shape.turn(U, 0, 0, j * step, (j == 0 ? lift + m.speed() * 34 + m.air() * 20 : curl) + nod * 2.2, wave * wag * (j == 0 ? 0.6 : 1), 0);
		}
	}

	/** Adds a round tail of {@code joints} pieces, each {@code step} cells long. */
	private static void grow(Shape s, int joints, int step, double lift, double curl, double wag, double fan, Thick thick, Slice paint) {
		for (int k = 0; k < joints; k++) {
			Voxels v = voxels();
			for (int z = -1; z <= step; z++) {
				double along = Math.clamp((k * step + z + 0.5) / (joints * (double) step), 0.0, 1.0), r = thick.at(along);
				if (k == joints - 1 && z == step) r *= 0.6;
				for (int x = -8; x < 8; x++) for (int y = -8; y < 8; y++) if (Math.hypot(x + 0.5, y + 0.5) < r) v.set(x, y, k * step + z, paint.at(along, x, y));
			}
			int joint = k;
			s.add(v, m -> bend(m, joint, step, lift, curl, wag, fan));
		}
	}

	private static double fluff(double along, double most) {
		return 1.3 + most * Math.pow(Math.sin(Math.min(1, along * 0.86 + 0.08) * Math.PI), 0.8);
	}

	private static int hair(int rgb, double along, int x, int y) {
		return shade(rgb, 0.92 + hash(x * 7 + y, (int) (along * 60)) * 0.14 + y * 0.012);
	}

	static Shape cat(int fur) {
		Shape s = new Shape();
		grow(s, 9, 4, -58, 15, 7, 0, a -> 1.75 - a * 0.3, (a, x, y) -> hair(fur, a, x, y));
		return s;
	}

	static Shape tabby(int fur) {
		Shape s = new Shape();
		grow(s, 9, 4, -58, 15, 7, 0, a -> 2.1 - a * 0.4, (a, x, y) -> hair(a > 0.9 ? shade(fur, 0.45) : (int) (a * 36) % 6 < 2 ? shade(fur, 0.55) : fur, a, x, y));
		return s;
	}

	static Shape fox(int fur) {
		Shape s = new Shape();
		grow(s, 7, 5, -48, 9, 6, 0, a -> fluff(a, 4), (a, x, y) -> hair(a > 0.74 + hash(x, y) * 0.08 ? 0xFFF6EA : fur, a, x, y));
		return s;
	}

	/** Five fox tails in a fan, with glowing tips. */
	static Shape kitsune(int fire) {
		Shape s = new Shape();
		for (int i = 0; i < 5; i++) grow(s, 5, 6, -18 + (2 - Math.abs(i - 2)) * 14, 9, 4, (i - 2) * 27, a -> fluff(a, 2.7), (a, x, y) -> hair(a > 0.7 + hash(x, y) * 0.1 ? fire : 0xF7F0EC, a, x, y));
		return s;
	}

	static Shape husky(int fur) {
		Shape s = new Shape();
		grow(s, 6, 4, 12, 30, 8, 0, a -> fluff(a, 3), (a, x, y) -> hair(y < 0 && a > 0.25 || a > 0.88 ? 0xF4F4F8 : fur, a, x, y));
		return s;
	}

	static Shape redPanda(int fur) {
		Shape s = new Shape();
		grow(s, 8, 5, -44, 7, 5, 0, a -> fluff(a, 2.6), (a, x, y) -> hair(a > 0.93 ? 0x3A2422 : (int) (a * 40) % 8 < 3 ? shade(fur, 1.55) : fur, a, x, y));
		return s;
	}

	static Shape bunny(int fur) {
		Voxels v = voxels();
		for (int x = -5; x < 5; x++) for (int y = -5; y < 5; y++) for (int z = -1; z < 8; z++) if (Math.sqrt(Math.pow(x + 0.5, 2) + Math.pow(y + 0.5, 2) + Math.pow(z - 2.5, 2)) < 3.7 + hash(x * 11 + y, z) * 0.9) v.set(x, y, z, hair(fur, 0, x, y));
		return new Shape().add(v, m -> Shape.turn(U, 0, 0, 0, 0, Hats.pulse(m.time(), 70, 5) * 16 - Hats.pulse(m.time() + 65, 70, 5) * 16, 0));
	}

	/** Spikes along the back and a spade at the end. */
	static Shape dragon(int scales) {
		Shape s = new Shape();
		int joints = 9, step = 5;
		double lift = -52, curl = 9, wag = 7;
		grow(s, joints, step, lift, curl, wag, 0, a -> 3.6 - a * 2.4, (a, x, y) -> shade(y < -1 ? shade(scales, 1.5) : scales, 0.86 + ((x + y + (int) (a * 45)) & 1) * 0.16));
		for (int k = 0; k < joints; k++) {
			Voxels spike = voxels();
			int top = (int) Math.round(3.4 - k / 9.0 * 2.4), high = k > 6 ? 2 : 3;
			for (int y = 0; y < high; y++) spike.box(-1, top + y, k * step + 1 + y / 2, 2, 1, high - y, shade(scales, 0.55 + y * 0.12));
			if (k == joints - 1) for (int z = 0; z < 8; z++) {
				int half = z < 3 ? z + 2 : 8 - z;
				spike.box(-half, -1, k * step + 4 + z, half * 2, 2, 1, shade(scales, 0.6 + z * 0.05));
			}
			int joint = k;
			s.add(spike, m -> bend(m, joint, step, lift, curl, wag, 0));
		}
		return s;
	}

	static Shape devil(int skin) {
		Shape s = new Shape();
		int joints = 9, step = 5;
		grow(s, joints, step, -55, 14, 9, 0, a -> 1.25, (a, x, y) -> shade(skin, 0.85 + a * 0.3));
		Voxels tip = voxels();
		String[] art = {"..XX..", ".XXXX.", "XXXXXX", "XXXXXX", ".XXXX.", "..XX.."};
		for (int z = 0; z < 6; z++) for (int x = 0; x < 6; x++) if (art[z].charAt(x) == 'X') tip.box(x - 3, -1, joints * step + z - 1, 1, 2, 1, shade(skin, 1.25));
		s.add(tip, m -> bend(m, joints - 1, step, -55, 14, 9, 0));
		return s;
	}

	/** Long hair in every colour, like a unicorn's. */
	static Shape rainbow(int first) {
		Shape s = new Shape();
		int[] colors = {first, 0xFFC94D, 0x6BE58A, 0x5CC8FF, 0xA07BFF};
		grow(s, 9, 5, -56, 5, 6, 0, a -> fluff(a, 2.2) - a * 0.6, (a, x, y) -> hair(colors[Math.floorMod((int) Math.floor(Math.atan2(y + 0.5, x + 0.5) / Math.PI * 5 + Math.sin(a * 9)), 5)], a, x, y));
		return s;
	}
}
