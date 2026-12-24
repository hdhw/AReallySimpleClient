package lol.realcat.simpleclient.cosmetics;

import static lol.realcat.simpleclient.cosmetics.Paint.*;

import lol.realcat.simpleclient.cosmetics.Shape.Motion;
import lol.realcat.simpleclient.cosmetics.Shape.Pose;
import net.minecraft.client.render.platform.GlStateManager;

/** The pets that aren't vanilla animals. Feet are at y 0 and they face -z. */
final class PetArt {
	private static final double U = 0.6;

	interface Coat {
		int at(double x, double y, double z);
	}

	private PetArt() {}

	private static Voxels voxels() {
		return new Voxels(U);
	}

	private static Voxels ball(Voxels v, double cx, double cy, double cz, double rx, double ry, double rz, Coat coat) {
		for (int x = (int) Math.floor(cx - rx); x <= cx + rx; x++) for (int y = (int) Math.floor(cy - ry); y <= cy + ry; y++) for (int z = (int) Math.floor(cz - rz); z <= cz + rz; z++) {
			double a = (x + 0.5 - cx) / rx, b = (y + 0.5 - cy) / ry, c = (z + 0.5 - cz) / rz;
			if (a * a + b * b + c * c <= 1) v.set(x, y, z, coat.at(a, b, c));
		}
		return v;
	}

	/** Two big shiny eyes on the front of a face. */
	private static void eyes(Voxels v, int apart, int y, int z, int h) {
		for (int side : new int[] {-1, 1}) {
			int x = side < 0 ? -apart - 2 : apart;
			v.box(x, y, z, 2, h, 1, 0x1C1720).set(side < 0 ? x : x + 1, y + h - 1, z, 0xFFFFFF);
		}
	}

	private static float step(Motion m, double phase) {
		return (float) Math.sin(m.time() * 0.75 + phase) * m.speed();
	}

	private static Shape fourLegs(Coat body, Coat face, int ear, int legs, int tailTip, double tailSize, double snout) {
		Shape s = new Shape();
		for (int side : new int[] {-1, 1}) for (int end : new int[] {-1, 1}) {
			int x = side < 0 ? -4 : 2, z = end < 0 ? -5 : 4;
			Voxels leg = voxels().box(x, 0, z, 2, 6, 2, legs).box(x, 0, z - 1, 2, 1, 1, legs);
			s.add(leg, m -> Shape.turn(U, x + 1, 6, z + 1, step(m, side * end > 0 ? 0 : Math.PI) * 38, 0, 0));
		}
		s.add(ball(voxels(), 0, 7.5, 0.5, 4, 3.6, 7.6, body));
		Voxels head = ball(voxels(), 0, 11.5, -8, 4.9, 4.1, 4.2, face);
		ball(head, 0, 10.2, -11.5, 2, 1.5, snout, (a, b, c) -> 0xFBF3E8);
		int nose = (int) Math.floor(-11.5 - snout);
		head.box(-1, 10, nose, 2, 1, 1, 0x3A2226);
		eyes(head, 2, 11, -13, 2);
		for (int side : new int[] {-1, 1}) for (int y = 0; y < 5; y++) {
			double half = 2.3 - y * 0.45;
			for (int x = -3; x < 3; x++) if (Math.abs(x + 0.5) < half) {
				head.box(x + side * 3, 14 + y, -8, 1, 1, 2, shade(ear, 0.85 + y * 0.05));
				if (Math.abs(x + 0.5) < half - 1) head.set(x + side * 3, 14 + y, -8, 0xFF9DB0);
			}
		}
		s.add(head, m -> Shape.turn(U, 0, 9, -5, m.wave(64, 0) * 3, m.wave(150, 0) * 8 * (1 - m.speed()), 0));
		Voxels tail = voxels();
		for (int i = 0; i < 16; i++) {
			double t = i / 15.0, fat = tailSize * (0.65 + Math.sin(t * Math.PI) * 0.7);
			int c = i > 11 ? tailTip : body.at(0, 0.8, 0.3 + t);
			tail.ball(0, 9 + t * t * 7, 7 + t * 8, fat, fat, fat, c);
		}
		return s.add(tail, m -> Shape.turn(U, 0, 9, 7, m.wave(50, 0.2) * 6 - m.speed() * 14, m.wave(34, 0) * (16 + m.speed() * 10), 0));
	}

	static Shape fox(int fur) {
		return fourLegs((a, b, c) -> b < -0.35 ? 0xFBF3E8 : shade(fur, 0.95 + b * 0.18), (a, b, c) -> b < -0.05 && Math.abs(a) > 0.25 || b < -0.5 ? 0xFBF3E8 : shade(fur, 1 + b * 0.15), fur, 0x3A2622, 0xFBF3E8, 1.9, 3);
	}

	static Shape calico(int patch) {
		return fourLegs((a, b, c) -> b < -0.4 ? 0xFBF3E8 : Hats.calico(a * 4 + 2, c * 8 + b * 3 + 1, patch),
				(a, b, c) -> b < -0.1 || Math.abs(a) < 0.18 ? 0xFBF3E8 : a < 0 ? patch : 0x3A3238, patch, 0xF3E8DA, 0x3A3238, 1.1, 1.6);
	}

	static Shape dragon(int skin) {
		Pose hover = m -> Shape.move(U, 0, m.wave(24, 0) * 0.9, 0);
		int belly = 0xFFE3A8;
		Voxels body = ball(voxels(), 0, 7, 0, 4.4, 5, 4.6, (a, b, c) -> c < -0.35 && Math.abs(a) < 0.62 ? shade(belly, ((int) (b * 5 + 9) & 1) == 0 ? 0.92 : 1.05) : shade(skin, 0.95 + b * 0.15));
		for (int side : new int[] {-1, 1}) body.ball(side * 3, 2.5, -2, 1.7, 1.5, 2.2, shade(skin, 0.85)).ball(side * 3.6, 7.5, -3.6, 1.1, 1.1, 1.8, shade(skin, 1.1));
		Voxels head = ball(voxels(), 0, 14.5, -3, 5.2, 4.4, 4.8, (a, b, c) -> shade(skin, 1 + b * 0.18));
		head.ball(0, 13, -7.5, 3, 2, 2.2, shade(skin, 1.25)).set(-2, 14, -10, 0x3A2A4A).set(1, 14, -10, 0x3A2A4A);
		eyes(head, 2, 14, -8, 3);
		for (int side : new int[] {-1, 1}) for (int i = 0; i < 5; i++) head.ball(side * (2.6 + i * 0.35), 18 + i, -1 + i * 0.9, 1.3 - i * 0.18, 1.1, 1.3 - i * 0.18, shade(belly, 0.9 + i * 0.05));
		for (int i = 0; i < 6; i++) body.box(-1, 11 - i, 3 + (i < 3 ? i / 2 : 1), 2, 1, 2, i % 2 == 0 ? belly : shade(skin, 0.8));
		Shape s = new Shape().add(body, hover).add(head, m -> {
			hover.apply(m);
			Shape.turn(U, 0, 11, -2, m.wave(52, 0) * 4, m.wave(130, 0) * 9, m.wave(90, 0.2) * 4);
		});
		Voxels tail = voxels();
		for (int i = 0; i < 12; i++) tail.ball(0, 4 - Math.sin(i * 0.3) * 1.5, 4 + i, 2 - i * 0.12, 2 - i * 0.12, 1.2, shade(skin, 0.95));
		tail.box(-2, 4, 15, 4, 1, 2, belly).box(-1, 4, 17, 2, 1, 1, belly);
		s.add(tail, m -> {
			hover.apply(m);
			Shape.turn(U, 0, 4, 4, m.wave(30, 0.3) * 8, m.wave(40, 0) * 18, 0);
		});
		for (int side : new int[] {-1, 1}) {
			Voxels wing = voxels();
			for (int x = 0; x < 13; x++) for (int y = -6; y < 7; y++) {
				double top = 5.5 - Math.abs(x - 6) * 0.45, bottom = -4.5 + x * 0.35 + Math.abs(Math.sin(x * 0.75)) * 2.2;
				if (y <= top && y >= bottom) wing.set(side < 0 ? -x - 1 : x, y + 10, 3, y > top - 1.3 || x % 4 == 3 ? shade(skin, 0.7) : shade(belly, 0.82 + x * 0.015));
			}
			s.add(wing, m -> {
				hover.apply(m);
				Shape.turn(U, side * 3, 10, 3, 0, side * (-18 + m.wave(9, 0.1) * 20), side * (8 + m.wave(9, 0) * 32));
			});
		}
		return s;
	}

	static Shape ghost(int tint) {
		Pose drift = m -> {
			Shape.move(U, m.wave(75, 0) * 0.7, m.wave(38, 0) * 1.3, 0);
			Shape.turn(U, 0, 6, 0, m.speed() * 14, 0, m.wave(75, 0.25) * 5);
		};
		Voxels sheet = voxels(), face = voxels();
		for (int x = -6; x < 6; x++) for (int y = 0; y < 15; y++) for (int z = -6; z < 6; z++) {
			double r = Math.hypot(x + 0.5, z + 0.5), a = Math.atan2(z + 0.5, x + 0.5), hem = 1.6 + Math.sin(a * 5) * 1.7;
			double reach = y > 8 ? 5.8 * Math.sqrt(Math.max(0, 1 - Math.pow((y - 8) / 6.6, 2))) : 5.8 + (8 - y) * 0.05;
			if (r < reach && y >= hem) sheet.set(x, y, z, shade(mix(tint, 0xFFFFFF, 0.25 + y * 0.05), 0.92 + y * 0.012));
		}
		sheet.ball(-6.2, 7, -2.5, 1.7, 1.5, 1.9, shade(tint, 1.2)).ball(6.2, 7, -2.5, 1.7, 1.5, 1.9, shade(tint, 1.2));
		eyes(face, 1, 8, -7, 3);
		face.box(-1, 6, -7, 2, 1, 1, 0x1C1720).box(-5, 7, -6, 1, 1, 1, 0xFF9DB0).box(4, 7, -6, 1, 1, 1, 0xFF9DB0);
		return new Shape().add(face, drift).glass(sheet, 0.82f, true, drift);
	}

	static Shape slime(int goo) {
		Pose squash = m -> {
			double hop = Math.abs(Math.sin(m.time() * 0.32)) * m.speed(), flat = m.wave(26, 0) * 0.06 * (1 - m.speed()) + (hop - 0.4) * 0.3 * m.speed();
			Shape.move(U, 0, hop * 7, 0);
			GlStateManager.scaled(1 - flat * 0.6, 1 + flat, 1 - flat * 0.6);
		};
		Voxels core = voxels().box(-4, 2, -3, 8, 7, 7, shade(goo, 0.75)).box(-2, 6, 0, 2, 2, 2, shade(goo, 1.2)), skin = voxels();
		eyes(core, 1, 5, -4, 3);
		core.box(-1, 3, -4, 2, 1, 1, 0x1C1720);
		for (int x = -6; x < 6; x++) for (int y = 0; y < 11; y++) for (int z = -6; z < 6; z++) {
			int edges = (x == -6 || x == 5 ? 1 : 0) + (y == 0 || y == 10 ? 1 : 0) + (z == -6 || z == 5 ? 1 : 0);
			if (edges < 2) skin.set(x, y, z, shade(goo, 1 + y * 0.03));
		}
		Voxels shine = voxels().box(-4, 8, -7, 2, 1, 1, 0xFFFFFF).set(-4, 7, -7, 0xFFFFFF);
		return new Shape().add(core, squash).add(shine, squash).glass(skin, 0.55f, false, squash);
	}

	static Shape penguin(int coat) {
		Pose waddle = m -> Shape.turn(U, 0, 0, 0, 0, 0, step(m, 0) * 11);
		Voxels body = ball(voxels(), 0, 7.5, 0, 5.2, 6.8, 4.6, (a, b, c) -> c < -0.25 && Math.abs(a) < 0.72 && b < 0.55 ? 0xFBF6EE : shade(coat, 1 + b * 0.12));
		ball(body, 0, 14.5, -0.5, 4.4, 4, 4, (a, b, c) -> c < -0.3 && b < 0.45 && Math.abs(a) > 0.1 ? 0xFBF6EE : shade(coat, 1.05 + b * 0.12));
		body.box(-1, 13, -7, 2, 1, 3, 0xFFA23A).box(-1, 12, -6, 2, 1, 2, 0xE8842A).box(-5, 10, -4, 10, 2, 8, 0xE5484D).box(-4, 9, -6, 2, 2, 1, 0xE5484D).box(-4, 6, -6, 2, 3, 1, 0xC93A40);
		eyes(body, 1, 14, -5, 2);
		body.box(-4, 13, -5, 1, 1, 1, 0xFF9DB0).box(3, 13, -5, 1, 1, 1, 0xFF9DB0);
		Shape s = new Shape().add(body, waddle);
		for (int side : new int[] {-1, 1}) {
			s.add(voxels().box(side < 0 ? -4 : 1, 0, -4, 3, 1, 5, 0xFFA23A), m -> Shape.turn(U, 0, 1, 0, step(m, side < 0 ? 0 : Math.PI) * 28, 0, 0));
			Voxels flipper = voxels();
			flipper.ball(side * 5.6, 7, 0, 1, 4, 2, shade(coat, 0.9));
			s.add(flipper, m -> {
				waddle.apply(m);
				Shape.turn(U, side * 5, 10.5, 0, step(m, side) * 20, 0, side * (14 + m.wave(44, 0) * 6 + m.speed() * 18));
			});
		}
		return s;
	}

	static Shape bee(int stripe) {
		Pose hover = m -> {
			Shape.move(U, 0, m.wave(22, 0) * 1.1, 0);
			Shape.turn(U, 0, 7, 0, m.speed() * 12, 0, m.wave(48, 0) * 5);
		};
		Voxels body = ball(voxels(), 0, 7, 0, 5, 4.6, 6.6, (a, b, c) -> c > -0.35 && ((int) Math.floor((c + 0.35) * 4.4) & 1) == 0 ? 0x3B2A20 : shade(stripe, 1 + b * 0.15));
		eyes(body, 2, 7, -7, 3);
		body.box(-1, 6, -7, 2, 1, 1, 0x3B2A20).box(-5, 6, -5, 1, 1, 1, 0xFF9DB0).box(4, 6, -5, 1, 1, 1, 0xFF9DB0).box(-1, 7, 6, 1, 1, 2, 0x3B2A20);
		for (int side : new int[] {-1, 1}) body.box(side < 0 ? -3 : 2, 11, -4, 1, 2, 1, 0x3B2A20).box(side < 0 ? -3 : 2, 13, -5, 1, 1, 1, 0x3B2A20);
		Shape s = new Shape().add(body, hover);
		for (int side : new int[] {-1, 1}) {
			Voxels wing = voxels().ball(side * 5, 12, 1, 4, 0.6, 2.8, 0xDFF4FF).ball(side * 4, 12, 4, 2.8, 0.6, 2, 0xC9E9FF);
			s.glass(wing, 0.65f, false, m -> {
				hover.apply(m);
				Shape.turn(U, side, 11.5, 1, 0, side * 12, side * (24 + m.wave(2.6, 0) * 34));
			});
		}
		return s;
	}

	static Shape axolotl(int skin) {
		Pose swim = m -> {
			Shape.move(U, 0, m.wave(46, 0) * 1.4, 0);
			Shape.turn(U, 0, 5, 0, m.wave(46, 0.25) * 6, m.wave(28, 0) * 5, 0);
		};
		Voxels body = ball(voxels(), 0, 5, 2, 3.4, 3, 7, (a, b, c) -> shade(skin, (b < -0.3 ? 1.3 : 1) + (hash((int) (a * 9), (int) (c * 13)) > 0.9 ? -0.2 : 0)));
		ball(body, 0, 5.8, -6, 5.4, 3.9, 4.2, (a, b, c) -> shade(skin, b < -0.35 ? 1.3 : 1.06));
		eyes(body, 3, 6, -10, 2);
		body.box(-2, 4, -11, 4, 1, 1, shade(skin, 0.55)).box(-5, 5, -9, 1, 1, 1, 0xFF7F9E).box(4, 5, -9, 1, 1, 1, 0xFF7F9E);
		Shape s = new Shape().add(body, swim);
		for (int side : new int[] {-1, 1}) {
			Voxels gills = voxels(), legs = voxels();
			for (int g = 0; g < 3; g++) for (int i = 0; i < 5; i++) {
				double a = Math.toRadians(-8 + g * 34);
				gills.ball(side * (4.8 + Math.cos(a) * i * 1.1), 6.5 + g + Math.sin(a) * i * 1.1, -4 + i * 0.4, 0.9, 0.9, 0.9, i % 2 == 0 ? 0xE0487A : 0xFF7FA6);
			}
			s.add(gills, m -> {
				swim.apply(m);
				Shape.turn(U, side * 4.5, 7, -4, 0, side * m.wave(33, 0.1) * 12, side * m.wave(40, 0) * 9);
			});
			legs.ball(side * 3.8, 3, -1, 1.8, 0.9, 1, shade(skin, 0.9)).ball(side * 3.6, 3, 6, 1.8, 0.9, 1, shade(skin, 0.9));
			s.add(legs, m -> {
				swim.apply(m);
				Shape.turn(U, 0, 4, 2, 0, side * m.wave(22, 0) * 14, 0);
			});
		}
		Voxels tail = voxels();
		for (int z = 0; z < 11; z++) for (int y = -3; y < 5; y++) if (Math.abs(y - 0.5) < 3.8 * Math.sin((z + 2.5) / 13.5 * Math.PI)) tail.set(0, y + 5, z + 8, Math.abs(y - 0.5) < 1 ? shade(skin, 0.95) : 0xFF9DC0).set(-1, y + 5, z + 8, Math.abs(y - 0.5) < 1 ? shade(skin, 0.95) : Voxels.NONE);
		return s.add(tail, m -> {
			swim.apply(m);
			Shape.turn(U, 0, 5, 8, 0, m.wave(28, 0.3) * 24, 0);
		});
	}

	static Shape redPanda(int fur) {
		return fourLegs((a, b, c) -> a == 0 && b == 0.8 ? (int) (c * 7) % 2 == 0 ? fur : 0xF3C08A : b < -0.3 ? 0x33211F : shade(fur, 0.95 + b * 0.18),
				(a, b, c) -> b < -0.35 || Math.abs(a) > 0.62 && b < 0.25 && c < 0 || b > 0.2 && b < 0.5 && Math.abs(a) > 0.2 && Math.abs(a) < 0.6 && c < -0.5 ? 0xFFF3E4 : shade(fur, 1 + b * 0.15), 0xFFF3E4, 0x33211F, 0x33211F, 2, 1.8);
	}

	/** Two round feet that take turns. */
	private static void feet(Shape s, int x, int y, int rgb) {
		for (int side : new int[] {-1, 1}) s.add(voxels().box(side < 0 ? -x - 2 : x - 1, 0, -3, 3, 1, 4, rgb).box(side < 0 ? -x - 1 : x, 1, -1, 1, y, 1, shade(rgb, 0.9)),
				m -> Shape.turn(U, 0, y, 0, step(m, side < 0 ? 0 : Math.PI) * 32, 0, 0));
	}

	static Shape duck(int down) {
		Pose waddle = m -> Shape.turn(U, 0, 0, 0, 0, 0, step(m, 0) * 9);
		Voxels body = ball(voxels(), 0, 6.5, 1, 4.6, 4, 6, (a, b, c) -> shade(down, 0.98 + b * 0.12));
		body.ball(0, 9, 6.5, 1.6, 1.5, 1.8, shade(down, 1.1));
		Voxels head = ball(voxels(), 0, 13.5, -3.5, 3.8, 3.7, 3.7, (a, b, c) -> shade(down, 1.05 + b * 0.12));
		head.box(-2, 12, -9, 4, 1, 3, 0xFF8A3A).box(-2, 13, -8, 4, 1, 2, 0xFFA04F).box(0, 17, -3, 1, 2, 1, shade(down, 1.15));
		eyes(head, 2, 14, -7, 2);
		Shape s = new Shape().add(body, waddle).add(head, m -> {
			waddle.apply(m);
			Shape.turn(U, 0, 10, -2, m.wave(40, 0) * 3 + step(m, 1) * 6, m.wave(120, 0) * 14 * (1 - m.speed()), 0);
		});
		feet(s, 2, 3, 0xFF8A3A);
		for (int side : new int[] {-1, 1}) s.add(voxels().ball(side * 4.6, 7, 1.5, 1, 2.3, 3.8, shade(down, 0.88)), m -> {
			waddle.apply(m);
			Shape.turn(U, side * 4, 9, 0, 0, 0, side * (4 + m.speed() * 22 * Math.abs(m.wave(7, 0))));
		});
		return s;
	}

	static Shape turtle(int shell) {
		int skin = 0x8CC474;
		Voxels v = voxels();
		for (int x = -7; x < 7; x++) for (int y = 0; y < 8; y++) for (int z = -8; z < 8; z++) {
			double r = Math.sqrt(Math.pow((x + 0.5) / 6.6, 2) + Math.pow((y + 0.5) / 7, 2) + Math.pow((z + 0.5) / 7.6, 2));
			if (r > 1) continue;
			double u = Math.abs(Math.floorMod(x + (Math.floorDiv(z, 4) & 1) * 3, 6) - 2.5), w = Math.floorMod(z, 4);
			v.set(x, y + 3, z, y == 0 ? 0xE9D9A6 : u > 2.4 || w == 0 ? shade(shell, 0.68) : shade(shell, 1 + y * 0.04));
		}
		v.box(-5, 2, -6, 10, 1, 12, 0xE9D9A6);
		Voxels head = ball(voxels(), 0, 6.5, -10, 2.9, 2.7, 3, (a, b, c) -> shade(skin, 1 + b * 0.12));
		eyes(head, 1, 7, -13, 2);
		head.box(-1, 5, -13, 2, 1, 1, shade(skin, 0.6)).box(-3, 6, -12, 1, 1, 1, 0xFF9DB0).box(2, 6, -12, 1, 1, 1, 0xFF9DB0);
		Shape s = new Shape().add(v).add(voxels().ball(0, 4, 8.4, 0.9, 0.9, 1.8, skin)).add(head, m -> {
			// It tucks its head in for a moment now and then.
			Shape.move(U, 0, 0, 3.6 * Hats.pulse(m.time(), 190, 30) * (1 - m.speed()));
			Shape.turn(U, 0, 5, -7, m.wave(56, 0) * 4, m.wave(130, 0) * 12 * (1 - m.speed()), 0);
		});
		for (int side : new int[] {-1, 1}) for (int end : new int[] {-1, 1}) {
			int x = side < 0 ? -7 : 4, z = end < 0 ? -6 : 3;
			s.add(voxels().box(x, 0, z, 3, 4, 3, shade(skin, 0.92)), m -> Shape.turn(U, x + 1.5, 4, z + 1.5, step(m, side * end > 0 ? 0 : Math.PI) * 30, 0, 0));
		}
		return s;
	}

	static Shape jellyfish(int main) {
		Pose drift = m -> {
			Shape.move(U, m.wave(90, 0) * 0.8, m.wave(44, 0) * 1.8, 0);
			Shape.turn(U, 0, 8, 0, m.speed() * 24, 0, m.wave(90, 0.25) * 6);
		};
		Voxels bell = voxels(), core = voxels();
		for (int x = -7; x < 7; x++) for (int y = 0; y < 8; y++) for (int z = -7; z < 7; z++) {
			double r = Math.hypot(x + 0.5, z + 0.5), out = 6.8 * Math.sqrt(1 - Math.pow(y / 8.4, 2));
			if (r < out && (r > out - 1.6 || y > 6)) bell.set(x, y + 9, z, y == 0 ? shade(main, 1.5) : shade(main, 1 + y * 0.05));
		}
		core.ball(0, 11.5, 0, 3, 2.6, 3, shade(main, 1.5));
		core.box(-3, 11, -7, 2, 2, 1, 0x1C1720).box(1, 11, -7, 2, 2, 1, 0x1C1720).set(-3, 12, -8, 0xFFFFFF).set(2, 12, -8, 0xFFFFFF).box(-1, 10, -7, 2, 1, 1, 0x1C1720);
		Shape s = new Shape().glow(core, drift);
		for (int i = 0; i < 6; i++) {
			double a = i * Math.PI / 3, x = Math.sin(a) * 4, z = Math.cos(a) * 4;
			Voxels arm = voxels();
			for (int y = 0; y < 9 + i % 2 * 3; y++) arm.set((int) Math.floor(x + Math.sin(y * 0.7 + i) * 1.1), 8 - y, (int) Math.floor(z + Math.cos(y * 0.6 + i) * 0.9), shade(main, 1.45 - y * 0.05));
			int k = i;
			s.glow(arm, m -> {
				drift.apply(m);
				Shape.turn(U, x, 9, z, m.wave(33, k * 0.17) * 12 + m.speed() * 22, 0, m.wave(39, k * 0.23) * 12);
			});
		}
		return s.glass(bell, 0.62f, true, m -> {
			drift.apply(m);
			double squeeze = m.wave(22, 0) * 0.07;
			GlStateManager.scaled(1 + squeeze, 1 - squeeze * 0.5, 1 + squeeze);
		});
	}

	static Shape owl(int feathers) {
		Pose hover = m -> Shape.move(U, 0, m.wave(20, 0) * 1.1, 0);
		Voxels body = ball(voxels(), 0, 7, 0, 5, 6, 4.6, (a, b, c) -> c < -0.3 && Math.abs(a) < 0.7 ? ((int) Math.floor(b * 6 + 9) + (int) Math.floor(a * 5 + 9) & 1) == 0 ? 0xF7E7CB : shade(feathers, 1.45) : shade(feathers, 0.95 + b * 0.12));
		body.box(-3, 0, -3, 2, 2, 2, 0xFFA23A).box(1, 0, -3, 2, 2, 2, 0xFFA23A).box(-2, 2, 4, 4, 2, 3, shade(feathers, 0.75));
		Voxels head = ball(voxels(), 0, 14.5, -0.5, 5.4, 4.4, 4.6, (a, b, c) -> shade(feathers, 1.02 + b * 0.12));
		for (int side : new int[] {-1, 1}) {
			for (int x = -6; x < 6; x++) for (int y = 11; y < 18; y++) {
				double r = Math.hypot((x + 0.5) * side - 2.5, y + 0.5 - 14.8);
				if (r < 2.7) head.box(x, y, -6, 1, 1, 2, r < 1.1 ? 0x1C1720 : r < 2 ? 0xFFC94D : 0xF7E7CB);
			}
			head.set(side < 0 ? -2 : 2, 15, -7, 0xFFFFFF);
			for (int i = 0; i < 4; i++) head.box(side < 0 ? -5 - i / 2 : 3 + i / 2, 17 + i, -2, 2, 1, 2, shade(feathers, 0.8));
		}
		head.box(-1, 12, -7, 2, 2, 2, 0xFFA23A);
		Shape s = new Shape().add(body, hover).add(head, m -> {
			hover.apply(m);
			// Owls look over their shoulder.
			Shape.turn(U, 0, 11, 0, 0, m.wave(160, 0) * 55 * (1 - m.speed()), m.wave(75, 0) * 7);
		});
		for (int side : new int[] {-1, 1}) {
			Voxels wing = voxels();
			for (int i = 0; i < 10; i++) wing.box(side < 0 ? -5 - i : 4 + i, (int) (10 - Math.abs(i - 3) * 0.3) - 5 + i / 2, 0, 1, 6 - i / 2, 2, i % 3 == 2 ? shade(feathers, 1.4) : shade(feathers, 0.82));
			s.add(wing, m -> {
				hover.apply(m);
				Shape.turn(U, side * 4.5, 10, 1, 0, side * -10, side * (4 + m.wave(10, 0) * 34));
			});
		}
		return s;
	}

	static Shape frog(int skin) {
		Pose hop = m -> {
			double up = Math.abs(Math.sin(m.time() * 0.3)) * m.speed();
			Shape.move(U, 0, up * 8, 0);
			Shape.turn(U, 0, 3, 0, -up * 14, 0, 0);
		};
		Voxels v = ball(voxels(), 0, 5, 0, 6, 4.4, 5.6, (a, b, c) -> b < -0.25 ? 0xF2F2C4 : shade(skin, 0.98 + b * 0.14));
		for (int side : new int[] {-1, 1}) {
			v.ball(side * 3.4, 9.5, -2.2, 2.2, 2.2, 2.2, shade(skin, 1.12)).box(side < 0 ? -5 : 3, 9, -5, 2, 2, 1, 0x1C1720).set(side < 0 ? -5 : 4, 10, -5, 0xFFFFFF);
			v.ball(side * 5.6, 2.4, 2, 1.9, 2.4, 3.4, shade(skin, 0.86)).box(side < 0 ? -7 : 4, 0, -4, 3, 1, 3, shade(skin, 0.95)).box(side < 0 ? -8 : 5, 0, 0, 3, 1, 4, shade(skin, 0.95));
			v.set(side < 0 ? -6 : 5, 5, -4, 0xFF9DB0);
		}
		v.box(-3, 5, -6, 6, 1, 1, shade(skin, 0.55)).box(-4, 6, -6, 1, 1, 1, shade(skin, 0.55)).box(3, 6, -6, 1, 1, 1, shade(skin, 0.55));
		Voxels throat = voxels().ball(0, 3, -4.6, 2.6, 1.7, 1.4, 0xFBFBDC);
		return new Shape().add(v, hop).add(throat, m -> {
			hop.apply(m);
			Shape.move(U, 0, 0, -0.9 * Math.max(0, m.wave(24, 0)));
		});
	}
}
