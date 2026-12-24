package lol.realcat.simpleclient.cosmetics;

import static lol.realcat.simpleclient.cosmetics.Paint.*;

import lol.realcat.simpleclient.cosmetics.Shape.Motion;
import lol.realcat.simpleclient.cosmetics.Shape.Pose;

/** The wings. Each shape is the wing on the wearer's left, starting at the shoulder; the other side is mirrored. */
final class WingArt {
	private static final double U = 0.5;
	/** Where the outer half bends. */
	private static final int HINGE = 14;

	private WingArt() {}

	private static Voxels voxels() {
		return new Voxels(U).lit();
	}

	private static double beat(Motion m, double lag) {
		return Math.sin((m.beats() - lag) * Math.PI * 2);
	}

	private static double strength(Motion m) {
		return 6 + m.speed() * 6 + m.air() * 16;
	}

	private static final Pose INNER = m -> Shape.turn(U, 0, 0, 0, 0, -(24 + beat(m, 0) * strength(m)), beat(m, 0.1) * strength(m) * 0.35);
	private static final Pose OUTER = m -> {
		INNER.apply(m);
		Shape.turn(U, HINGE, 8, 0, 0, -(12 + beat(m, 0.16) * strength(m) * 1.1), 0);
	};

	private static double segment(double x, double y, double[] a, double[] b) {
		double dx = b[0] - a[0], dy = b[1] - a[1], t = Math.clamp(((x - a[0]) * dx + (y - a[1]) * dy) / (dx * dx + dy * dy), 0.0, 1.0);
		return Math.hypot(x - a[0] - dx * t, y - a[1] - dy * t);
	}

	/** Skin stretched from the wrist to each finger tip, with a curved bite between tips. The last two points are where it meets the back. */
	private static Shape membrane(int skin, int bone, double[] wrist, double[]... tips) {
		Voxels inner = voxels(), outer = voxels();
		double[] shoulder = {0, 0};
		for (int cx = 0; cx < 42; cx++) for (int cy = -28; cy < 26; cy++) {
			double x = cx + 0.5, y = cy + 0.5;
			Voxels v = cx < HINGE ? inner : outer;
			for (int i = 0; i + 1 < tips.length; i++) {
				double ax = tips[i][0] - wrist[0], ay = tips[i][1] - wrist[1], bx = tips[i + 1][0] - wrist[0], by = tips[i + 1][1] - wrist[1];
				double det = ax * by - ay * bx, p = ((x - wrist[0]) * by - (y - wrist[1]) * bx) / det, q = (ax * (y - wrist[1]) - ay * (x - wrist[0])) / det;
				if (p < 0 || q < 0) continue;
				double reach = p + q, along = q / Math.max(reach, 1e-6), bite = i + 2 == tips.length ? 0 : 0.8 * along * (1 - along);
				if (reach > 1 - bite) continue;
				double edge = reach / (1 - bite), fold = Math.abs(along - 0.5) * 2;
				v.set(cx, cy, 0, edge > 0.94 ? shade(skin, 0.6) : shade(skin, 0.72 + edge * 0.5 - fold * 0.12 + (hash(cx, cy) - 0.5) * 0.05));
			}
			double arm = segment(x, y, shoulder, wrist);
			for (int i = 0; i + 1 < tips.length; i++) {
				double t = Math.hypot(x - wrist[0], y - wrist[1]) / Math.hypot(tips[i][0] - wrist[0], tips[i][1] - wrist[1]);
				if (i < tips.length - 2 && segment(x, y, wrist, tips[i]) < 1.25 - t * 0.6) v.box(cx, cy, t < 0.6 ? -1 : 0, 1, 1, t < 0.6 ? 3 : 2, shade(bone, 1.1 - t * 0.35));
			}
			if (arm < 1.5) v.box(cx, cy, -1, 1, 1, 3, shade(bone, arm < 0.7 ? 1.2 : 0.95));
		}
		outer.ball(wrist[0] + 0.5, wrist[1] + 1.5, 0.5, 1.3, 2.4, 1.3, shade(bone, 1.35));
		return new Shape().add(inner, INNER).add(outer, OUTER);
	}

	private static double[] p(double x, double y) {
		return new double[] {x, y};
	}

	static Shape dragon(int skin) {
		return membrane(skin, 0x2E2440, p(16, 14), p(39, 17), p(39, -4), p(30, -20), p(15, -24), p(0, -13), p(0, 0));
	}

	static Shape bat(int skin) {
		return membrane(skin, shade(skin, 0.5), p(12, 9), p(33, 13), p(31, -4), p(20, -13), p(9, -13), p(0, -8), p(0, 0));
	}

	private static void feather(Voxels v, double x, double y, int z, double degrees, double length, double width, int root, int tip) {
		double a = Math.toRadians(degrees), dx = Math.cos(a), dy = Math.sin(a);
		for (int cx = (int) (x - length - 3); cx < x + length + 3; cx++) for (int cy = (int) (y - length - 3); cy < y + length + 3; cy++) {
			double rx = cx + 0.5 - x, ry = cy + 0.5 - y, along = rx * dx + ry * dy, across = Math.abs(ry * dx - rx * dy);
			if (along < -0.5 || along > length) continue;
			double half = width * Math.min(1, Math.sqrt(Math.max(0, (length - along) / width / 1.6)));
			if (across > half || cx < 0) continue;
			int c = mix(root, tip, Math.pow(Math.max(0, along / length), 1.6));
			v.set(cx, cy, z, across > half - 0.75 ? shade(c, 0.84) : across < 0.45 ? shade(c, 1.12) : c);
		}
	}

	private static Shape feathers(int root, int tip, int down, boolean glows) {
		Voxels inner = voxels(), outer = voxels();
		int n = 15;
		for (int i = 0; i < n; i++) {
			double t = i / (n - 1.0), x = 1 + t * 23, y = t < 0.6 ? t / 0.6 * 10 : 10 - (t - 0.6) * 5;
			Voxels v = x < HINGE ? inner : outer;
			double angle = -98 + t * t * 92;
			feather(v, x, y, i % 2, angle, 13 + Math.sin(t * Math.PI * 0.62) * 9, 2.3, root, tip);
			for (int z : new int[] {-1, 2}) {
				feather(v, x, y + 0.5, z, angle + 3, 7.5 + t * 3.5, 2.1, mix(root, down, 0.35), mix(root, tip, 0.3));
				feather(v, x, y + 1, z < 0 ? -2 : 3, angle + 6, 4 + t * 1.5, 1.9, down, mix(down, root, 0.6));
			}
			v.ball(x, y + 0.8, 0.8, 1.9, 1.7, 2.2, shade(down, 1.06));
		}
		return glows ? new Shape().glow(inner, INNER).glow(outer, OUTER) : new Shape().add(inner, INNER).add(outer, OUTER);
	}

	static Shape angel(int tint) {
		return feathers(0xD3D8E4, mix(tint, 0x8FA3CC, 0.35), 0xE6E8EE, false);
	}

	static Shape phoenix(int main) {
		return feathers(main, 0xFFD85A, shade(main, 0.55), true);
	}

	static Shape starlight(int main) {
		Shape s = feathers(shade(main, 0.75), shade(main, 1.35), shade(main, 0.5), false);
		for (int half = 0; half < 2; half++) {
			Voxels stars = voxels();
			for (int i = 0; i < 16; i++) {
				int x = half * HINGE + (int) (hash(i, 3 + half) * 13), y = 6 - (int) (hash(i, 9 + half) * 16);
				for (int z : new int[] {-3, 4}) {
					stars.set(x, y, z, 0xFFFFFF);
					if (i % 5 == 0) stars.set(x + 1, y, z, 0xBFD4FF).set(x - 1, y, z, 0xBFD4FF).set(x, y + 1, z, 0xBFD4FF).set(x, y - 1, z, 0xBFD4FF);
				}
			}
			s.glow(stars, half == 0 ? INNER : OUTER);
		}
		return s;
	}

	/** Distance from the middle of a tilted egg: 0 in the centre, 1 at the rim. */
	private static double lobe(double x, double y, double cx, double cy, double rx, double ry, double degrees) {
		double a = Math.toRadians(degrees), dx = x - cx, dy = y - cy, u = dx * Math.cos(a) + dy * Math.sin(a), v = dy * Math.cos(a) - dx * Math.sin(a);
		return Math.hypot(u / rx, v / (ry * (1 + u / rx * 0.3)));
	}

	private static final Pose FLUTTER = m -> Shape.turn(U, 0, 0, 0, 0, -(30 + m.wave(8, 0) * 36 * m.air() + (m.wave(46, 0) * 18 + m.wave(17, 0) * 4) * (1 - m.air())), 0);

	static Shape butterfly(int main) {
		Voxels v = voxels();
		for (int cx = 0; cx < 36; cx++) for (int cy = -26; cy < 28; cy++) {
			double x = cx + 0.5, y = cy + 0.5, top = lobe(x, y, 16.5, 11, 18, 11, 38), low = lobe(x, y, 11.5, -10, 13.5, 8.5, -48);
			double r = Math.min(top, low);
			if (r > 1) continue;
			boolean upper = top <= low;
			double angle = Math.atan2(y - (upper ? 0 : 1), x + 2);
			int c;
			if (r > 0.8) c = r < 0.95 && Math.sin(angle * (upper ? 26 : 22)) > 0.55 ? 0xFFF4E2 : 0x1E1726;
			else if (Math.abs(Math.sin(angle * (upper ? 7.5 : 6))) < 0.13) c = shade(main, 0.4);
			else c = mix(shade(main, 1.55), shade(main, 0.85), r * 1.25);
			double eye = Math.hypot(x - (upper ? 20 : 13), y - (upper ? 14 : -12));
			if (eye < 3.4) c = eye < 1.4 ? 0xFFFFFF : eye < 2.4 ? 0x1E1726 : 0xFFD66B;
			v.set(cx, cy, 0, c);
		}
		return new Shape().add(v, FLUTTER);
	}

	static Shape fairy(int main) {
		Voxels film = voxels(), veins = voxels();
		double[][] lobes = {{15, 15, 18, 5.2, 50}, {17, 2, 17, 4.6, 8}, {11, -9, 13, 4, -42}};
		for (int cx = 0; cx < 38; cx++) for (int cy = -24; cy < 34; cy++) {
			double x = cx + 0.5, y = cy + 0.5;
			for (double[] l : lobes) {
				double r = lobe(x, y, l[0], l[1], l[2], l[3], l[4]), a = Math.toRadians(l[4]), across = (y - l[1]) * Math.cos(a) - (x - l[0]) * Math.sin(a), along = (x - l[0]) * Math.cos(a) + (y - l[1]) * Math.sin(a);
				if (r > 1) continue;
				if (r > 0.85 || Math.abs(across) < 0.5 || Math.abs(Math.sin(along * 0.45 + Math.abs(across) * 0.5)) < 0.12) veins.set(cx, cy, 0, shade(main, 1.5));
				else film.set(cx, cy, 0, ramp((along / l[2] + 1) / 2, 0xBFF6FF, main, shade(main, 1.6)));
			}
		}
		return new Shape().glow(veins, FLUTTER).glass(film, 0.5f, true, FLUTTER);
	}

	static Shape crystal(int main) {
		Shape s = new Shape();
		double[][] shards = {{7, 6, 62, 15, 3}, {13, 5, 38, 20, 3.6}, {15, 0, 14, 21, 3.4}, {13, -5, -12, 17, 3}, {9, -9, -36, 13, 2.5}};
		for (int i = 0; i < shards.length; i++) {
			double[] d = shards[i];
			Voxels v = voxels();
			double a = Math.toRadians(d[2]);
			for (int cx = 0; cx < 42; cx++) for (int cy = -26; cy < 34; cy++) for (int z = -2; z < 2; z++) {
				double rx = cx + 0.5 - d[0], ry = cy + 0.5 - d[1], along = rx * Math.cos(a) + ry * Math.sin(a), across = ry * Math.cos(a) - rx * Math.sin(a);
				if (along < 0 || along > d[3]) continue;
				double half = d[4] * Math.min(along / (d[3] * 0.3), (d[3] - along) / (d[3] * 0.7)), depth = Math.abs(z + 0.5) * 1.3;
				if (Math.abs(across) + depth > half) continue;
				v.set(cx, cy, z, shade(across > 0 ? shade(main, 1.35) : shade(main, 0.85), 0.85 + along / d[3] * 0.65));
			}
			int k = i;
			s.glow(v, m -> {
				Shape.turn(U, 0, 0, 0, 0, -(24 + beat(m, k * 0.05) * strength(m) * 0.8), beat(m, 0.1 + k * 0.07) * 4);
				Shape.move(U, m.wave(70, k * 0.17) * 0.9 + m.air() * 2, m.wave(90, k * 0.23) * 0.9, 0);
			});
		}
		return s;
	}

	static Shape raven(int main) {
		return feathers(shade(main, 0.75), shade(main, 1.25), shade(main, 0.55), false);
	}

	/** Metal blades on a jointed arm, with lit edges. */
	static Shape mecha(int light) {
		int steel = 0x5C6274;
		Voxels[] plates = {voxels(), voxels()}, edges = {voxels(), voxels()};
		double[][] blades = {{2, 3, -96, 17}, {7, 6, -80, 20}, {12, 8, -62, 23}, {17, 9, -42, 24}, {21, 9, -20, 23}, {24, 10, 4, 18}};
		for (double[] b : blades) {
			double a = Math.toRadians(b[2]);
			for (int cx = 0; cx < 46; cx++) for (int cy = -24; cy < 20; cy++) {
				double rx = cx + 0.5 - b[0], ry = cy + 0.5 - b[1], along = rx * Math.cos(a) + ry * Math.sin(a), across = ry * Math.cos(a) - rx * Math.sin(a);
				double end = b[3] - Math.max(0, across + 2) * 1.5;
				if (along < 0 || along > end || Math.abs(across) > 2.1) continue;
				int half = b[0] < HINGE ? 0 : 1;
				if (across < -1.1 && along > 4) edges[half].box(cx, cy, 0, 1, 1, 2, shade(light, 0.9 + along / b[3] * 0.5));
				else plates[half].box(cx, cy, 0, 1, 1, 2, shade(steel, (across > 1 ? 1.35 : 1) - along / b[3] * 0.25 + ((int) along % 7 == 0 ? -0.25 : 0)));
			}
		}
		for (int cx = 0; cx < 27; cx++) for (int cy = -2; cy < 14; cy++) {
			double d = Math.min(segment(cx + 0.5, cy + 0.5, p(0, 1), p(14, 9)), segment(cx + 0.5, cy + 0.5, p(14, 9), p(25, 10)));
			if (d < 2) plates[cx < HINGE ? 0 : 1].box(cx, cy, -1, 1, 1, 4, shade(0x3B4050, d < 0.8 ? 1.5 : 1));
		}
		plates[1].ball(14.5, 9, 1, 2.6, 2.6, 2.6, 0x2C303D);
		edges[1].box(13, 8, -2, 3, 3, 1, shade(light, 1.4)).box(13, 8, 3, 3, 3, 1, shade(light, 1.4));
		return new Shape().add(plates[0], INNER).add(plates[1], OUTER).glow(edges[0], INNER).glow(edges[1], OUTER);
	}

	static Shape leaf(int main) {
		Voxels v = voxels();
		double[][] leaves = {{16, 13, 19, 8.5, 42}, {16, 0, 17, 7.5, -4}, {10, -11, 14, 6.5, -50}};
		for (int cx = 0; cx < 40; cx++) for (int cy = -28; cy < 34; cy++) for (int i = 0; i < 3; i++) {
			double[] l = leaves[i];
			double a = Math.toRadians(l[4]), x = cx + 0.5 - l[0], y = cy + 0.5 - l[1], along = x * Math.cos(a) + y * Math.sin(a), across = y * Math.cos(a) - x * Math.sin(a), t = along / l[2];
			if (Math.abs(t) > 1) continue;
			// Pointed at the tip, with small teeth along the edge.
			double half = l[3] * Math.pow(1 - t * t, 0.75) * (1 - t * 0.25) - Math.floorMod((int) Math.floor(along), 4) * 0.35;
			if (Math.abs(across) > half) continue;
			boolean vein = Math.abs(across) < 0.6 || Math.floorMod((int) Math.floor(along - Math.abs(across) * 0.9), 5) == 0;
			int c = ramp((t + 1) / 2 + (hash(cx / 2, cy / 2) - 0.5) * 0.12, shade(main, 0.8), main, 0xFFB23E, 0xFFDF7A);
			v.set(cx, cy, i % 2, vein ? shade(c, 0.72) : c);
		}
		return new Shape().add(v, FLUTTER);
	}

	static Shape moth(int main) {
		Voxels v = voxels();
		for (int cx = 0; cx < 38; cx++) for (int cy = -26; cy < 28; cy++) {
			double x = cx + 0.5, y = cy + 0.5, top = lobe(x, y, 17, 8, 19, 10.5, 24), low = lobe(x, y, 11, -9, 13, 9, -56), r = Math.min(top, low);
			double fuzz = 1 - hash(cx, cy) * 0.07;
			if (r > fuzz) continue;
			boolean upper = top <= low;
			int c = r > 0.86 ? 0xF4E4C8 : r > 0.76 ? shade(main, 0.45) : r > 0.52 ? main : r > 0.45 ? 0xF4E4C8 : shade(main, 0.72);
			double eye = Math.hypot(x - (upper ? 21 : 13), y - (upper ? 10 : -12));
			if (eye < 3.8) c = eye < 1.3 ? 0x2B1C22 : eye < 2.5 ? 0xFFC95C : 0x2B1C22;
			v.set(cx, cy, 0, shade(c, 0.95 + hash(cx * 3, cy) * 0.1));
		}
		return new Shape().add(v, FLUTTER);
	}
}
