package lol.realcat.simpleclient.fx;

import lol.realcat.simpleclient.Modules;
import lol.realcat.simpleclient.ui.Ui;
import net.minecraft.client.render.vertex.BufferBuilder;

/** Small lights that drift through the air around you. They stay where they are in the world while you walk past them. */
final class Sparkles {
	private static final double BOX = 18;

	private Sparkles() {}

	static void render() {
		String kind = Modules.SPARKLE_KIND.get();
		double time = System.nanoTime() / 1_000_000 % 100_000_000 / 1000.0, yaw = Math.toRadians(WorldFx.yaw), pitch = Math.toRadians(WorldFx.pitch);
		// The camera's right and up.
		double rx = Math.cos(yaw), rz = Math.sin(yaw), ux = -Math.sin(yaw) * Math.sin(pitch), uy = Math.cos(pitch), uz = Math.cos(yaw) * Math.sin(pitch);
		BufferBuilder out = Ui.begin(Ui.dot());
		int n = Modules.SPARKLE_AMOUNT.get().intValue();
		for (int i = 0; i < n; i++) {
			double a = Sky.hash(i, 1, 7), b = Sky.hash(i, 2, 7), c = Sky.hash(i, 3, 7), d = Sky.hash(i, 4, 7), x = a * BOX, y = b * BOX, z = c * BOX, size = 0.05, light = 1;
			int rgb = 0xFFFFFF;
			switch (kind) {
				case "Snow" -> {
					y -= time * (0.9 + d * 0.6);
					x += Math.sin(time * 0.7 + d * 9) * 0.6;
					size = 0.035 + d * 0.035;
				}
				case "Petals" -> {
					y -= time * (0.5 + d * 0.4);
					x += Math.sin(time * 0.9 + d * 9) * 1.1 + time * 0.3;
					size = 0.05 + 0.03 * Math.abs(Math.sin(time * 2 + d * 20));
					rgb = d > 0.5 ? 0xFFA8C8 : 0xFFD0E0;
				}
				case "Bubbles" -> {
					y += time * (0.4 + d * 0.5);
					x += Math.sin(time * 1.6 + d * 9) * 0.3;
					size = 0.04 + d * 0.07;
					light = 0.55;
					rgb = 0xA8E4FF;
				}
				case "Stars" -> {
					y += Math.sin(time * 0.3 + d * 9) * 0.5;
					size = 0.05 + 0.03 * d;
					light = Math.pow(0.5 + 0.5 * Math.sin(time * (1 + d) + a * 40), 2);
					rgb = d > 0.6 ? 0xC9B4FF : d > 0.3 ? 0xFFF0C0 : 0xFFFFFF;
				}
				default -> {
					x += Math.sin(time * 0.5 + d * 9) * 1.4;
					y += Math.sin(time * 0.8 + a * 9) * 0.8;
					z += Math.cos(time * 0.4 + b * 9) * 1.4;
					size = 0.06;
					light = Math.max(0, Math.sin(time * (0.8 + d) + c * 30));
					rgb = 0xEFFF8A;
				}
			}
			x = near(x, WorldFx.camX);
			y = near(y, WorldFx.camY + 1.5);
			z = near(z, WorldFx.camZ);
			// Fade out at the edge of the box, so nothing pops in, and right at the camera.
			double away = Math.sqrt(x * x + y * y + z * z), alpha = light * Math.clamp((BOX / 2 - away) / 2, 0.0, 1.0) * Math.clamp(away - 0.7, 0.0, 1.0);
			if (alpha < 0.02) continue;
			y += 1.5;
			int color = (int) (alpha * 255) << 24 | rgb;
			// The dot has a soft glow around it, so its picture is much bigger than the bright part.
			double s = size * 2.6;
			for (int k = 0; k < 4; k++) {
				double h = k == 1 || k == 2 ? s : -s, v = k < 2 ? -s : s;
				out.vertex(x + rx * h + ux * v, y + uy * v, z + rz * h + uz * v).texture(h > 0 ? 1 : 0, v > 0 ? 0 : 1).color(color >> 16 & 255, color >> 8 & 255, color & 255, color >>> 24).nextVertex();
			}
		}
		Ui.end();
	}

	/** The copy of a repeating position that is closest to the camera, relative to it. */
	private static double near(double at, double camera) {
		double d = (at - camera) % BOX;
		return d < -BOX / 2 ? d + BOX : d > BOX / 2 ? d - BOX : d;
	}
}
