package lol.realcat.simpleclient.fx;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.IntStream;
import lol.realcat.simpleclient.Modules;
import lol.realcat.simpleclient.SimpleClient;
import lol.realcat.simpleclient.ui.Ui;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.resource.Identifier;
import org.lwjgl.opengl.GL11;

/** Painted skies. Each one is worked out once, as a picture wrapped around the world; the northern lights and shooting stars move on top. */
public final class Sky {
	private static final int W = 2048, H = 1024, AROUND = 32, UP = 16;
	private static final double FAR = 60;
	private static final Map<String, Identifier> PAINTED = new HashMap<>();

	private Sky() {}

	private static boolean on(Minecraft mc) {
		return Modules.SKY.enabled() && mc.world != null && mc.world.dimension.isNatural() && mc.getCamera() != null;
	}

	/** Whether the game should leave its own sky out. */
	public static boolean replaces(Minecraft mc) {
		return on(mc) && !Modules.SKY_KIND.get().equals("Normal");
	}

	/** The colour far terrain fades into, or -1 to leave it alone. */
	public static int fog(Minecraft mc) {
		if (!replaces(mc) || mc.getCamera().isSubmergedIn(Material.WATER) || mc.getCamera().isSubmergedIn(Material.LAVA)) return -1;
		return color(Modules.SKY_KIND.get(), 1, 0, 0, false);
	}

	public static void render(Minecraft mc) {
		String kind = Modules.SKY_KIND.get();
		GlStateManager.disableFog();
		GlStateManager.depthMask(false);
		GlStateManager.disableCull();
		dome(PAINTED.computeIfAbsent(kind, Sky::paint));
		if (kind.equals("Aurora")) lights();
		if (Modules.SKY_METEORS.get()) meteors();
		after();
	}

	/** Shooting stars over the game's own sky, at night. */
	public static void overlay(Minecraft mc) {
		if (!on(mc) || replaces(mc) || !Modules.SKY_METEORS.get() || mc.world.getStarBrightness(1) < 0.1f) return;
		GlStateManager.disableFog();
		GlStateManager.depthMask(false);
		GlStateManager.disableCull();
		meteors();
		after();
	}

	private static void after() {
		GlStateManager.enableCull();
		GlStateManager.depthMask(true);
		GlStateManager.enableFog();
		GlStateManager.blendFuncSeparate(770, 771, 1, 0);
		GlStateManager.color4f(1, 1, 1, 1);
	}

	private static void dome(Identifier picture) {
		BufferBuilder out = Ui.begin(picture);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
		// A full turn takes twenty minutes, like the game's own day.
		double turn = System.nanoTime() / 1_000_000 % 1_200_000 / 1_200_000.0;
		for (int i = 0; i < AROUND; i++) for (int j = 0; j < UP; j++) for (int k = 0; k < 4; k++) {
			double u = (i + (k == 1 || k == 2 ? 1 : 0)) / (double) AROUND, v = (j + (k < 2 ? 1 : 0)) / (double) UP;
			double a = u * Math.PI * 2, up = Math.PI / 2 - v * Math.PI;
			out.vertex(Math.cos(a) * Math.cos(up) * FAR, Math.sin(up) * FAR, Math.sin(a) * Math.cos(up) * FAR).texture(u + turn, v).color(255, 255, 255, 255).nextVertex();
		}
		Ui.end();
	}

	private static Identifier paint(String kind) {
		long start = System.nanoTime();
		DynamicTexture picture = new DynamicTexture(W, H);
		int[] pixels = picture.getPixels();
		IntStream.range(0, H).parallel().forEach(y -> {
			for (int x = 0; x < W; x++) {
				double a = (x + 0.5) / W * Math.PI * 2, up = Math.PI / 2 - (y + 0.5) / H * Math.PI;
				pixels[y * W + x] = 0xFF000000 | color(kind, Math.cos(a) * Math.cos(up), Math.sin(up), Math.sin(a) * Math.cos(up), true);
			}
		});
		picture.upload();
		SimpleClient.LOGGER.info("Painted the {} sky in {} ms", kind, (System.nanoTime() - start) / 1_000_000);
		return Ui.upload("sky_" + kind.toLowerCase(java.util.Locale.ROOT), picture);
	}

	private static int color(String kind, double x, double y, double z, boolean detail) {
		double h = Math.max(0, y);
		switch (kind) {
			case "Galaxy" -> {
				int c = ramp(h * 1.3, 0x2A1B4D, 0x140F33, 0x080818);
				if (!detail) return c;
				double off = x * 0.45 + y * 0.62 - z * 0.64, dust = cloud(x * 2.3 + 5, y * 2.3, z * 2.3), arm = Math.exp(-Math.pow((off + (dust - 0.5) * 0.35) * 3.4, 2));
				c = Ui.mix(c, ramp(cloud(x * 3 + 20, y * 3, z * 3) * 1.7 - 0.35, 0x3B2A8C, 0x8E3FA8, 0xF07AB0, 0xFFD9C0), (float) Math.clamp(arm * (0.25 + dust), 0.0, 0.92));
				c = Ui.mix(c, 0x05040F, (float) Math.clamp((cloud(x * 5, y * 5 + 9, z * 5) - 0.56) * 5 * arm, 0.0, 0.75));
				return stars(c, x, y, z, 0.95 - arm * 0.08);
			}
			case "Aurora" -> {
				int c = ramp(h * 1.4, 0x12394A, 0x0B1F3A, 0x060B1E);
				return detail ? stars(c, x, y, z, 0.955) : c;
			}
			case "Sunset" -> {
				int c = ramp(h * 1.15, 0xFFC27A, 0xFF8E72, 0xD9608F, 0x7A4C9E, 0x35306E);
				if (!detail) return c;
				double haze = cloud(x * 1.6, y * 9, z * 1.6 + 4);
				return Ui.mix(c, ramp(h * 2, 0xFFE3A8, 0xFF9E8A, 0xB05C98), (float) (Math.clamp((haze - 0.48) * 4, 0.0, 0.8) * Math.min(1, h * 9)));
			}
			default -> {
				int c = ramp(h * 1.2, 0xFFD3E4, 0xF5BFEA, 0xBDB8FF, 0x9AD0FF);
				if (!detail) return c;
				double puff = cloud(x * 2.4 + 3, y * 4.5, z * 2.4);
				c = Ui.mix(c, ramp(puff * 1.6 - 0.4, 0xFFB9DA, 0xFFFFFF), (float) (Math.clamp((puff - 0.47) * 5, 0.0, 0.9) * Math.min(1, h * 8)));
				return stars(c, x, y, z, 0.975);
			}
		}
	}

	/** Space is cut into small boxes and a few of them hold a star, which is pulled onto the sky so that it's round from below. */
	private static int stars(int c, double x, double y, double z, double rare) {
		int sx = (int) Math.floor(x * 70), sy = (int) Math.floor(y * 70), sz = (int) Math.floor(z * 70);
		double lucky = (hash(sx, sy, sz) - rare) / (1 - rare);
		if (lucky < 0 || y < 0.02) return c;
		double cx = sx + 0.3 + 0.4 * hash(sy, sx, sz), cy = sy + 0.3 + 0.4 * hash(sz, sy, sx), cz = sz + 0.3 + 0.4 * hash(sx, sz, sy), r = Math.sqrt(cx * cx + cy * cy + cz * cz);
		double away = Math.sqrt(Math.pow(x - cx / r, 2) + Math.pow(y - cy / r, 2) + Math.pow(z - cz / r, 2)), size = 0.0026 + 0.0034 * lucky * lucky;
		return Ui.mix(c, hash(sz, sx, sy) > 0.7 ? 0xBFD6FF : hash(sy, sz, sx) > 0.7 ? 0xFFE6C4 : 0xFFFFFF, (float) (Math.clamp((size - away) / size * 1.8, 0.0, 1.0) * (0.45 + 0.55 * lucky)));
	}

	private static int ramp(double t, int... colors) {
		double at = Math.clamp(t, 0.0, 1.0) * (colors.length - 1);
		int i = Math.min((int) at, colors.length - 2);
		return Ui.mix(colors[i], colors[i + 1], (float) (at - i));
	}

	static double hash(int x, int y, int z) {
		int h = x * 374761393 + y * 668265263 + z * 1274126177;
		h = (h ^ h >>> 13) * 1103515245;
		return ((h ^ h >>> 16) & 0xFFFFFF) / (double) 0x1000000;
	}

	private static double noise(double x, double y, double z) {
		int ix = (int) Math.floor(x), iy = (int) Math.floor(y), iz = (int) Math.floor(z);
		double fx = x - ix, fy = y - iy, fz = z - iz, out = 0;
		fx = fx * fx * (3 - 2 * fx);
		fy = fy * fy * (3 - 2 * fy);
		fz = fz * fz * (3 - 2 * fz);
		for (int c = 0; c < 8; c++) out += hash(ix + (c & 1), iy + (c >> 1 & 1), iz + (c >> 2)) * ((c & 1) == 0 ? 1 - fx : fx) * ((c & 2) == 0 ? 1 - fy : fy) * ((c & 4) == 0 ? 1 - fz : fz);
		return out;
	}

	/** Soft shapes from 0 to 1, mostly around a half. */
	private static double cloud(double x, double y, double z) {
		double sum = 0, size = 0.5;
		for (int i = 0; i < 5; i++) {
			sum += noise(x, y, z) * size;
			x = x * 2.03 + 11;
			y = y * 2.03 + 7;
			z = z * 2.03 + 3;
			size /= 2;
		}
		return sum / 0.96875;
	}

	private static double seconds() {
		return System.nanoTime() / 1_000_000 % 10_000_000 / 1000.0;
	}

	/** Curtains of light that wave slowly. */
	private static void lights() {
		double t = seconds() * 0.12;
		BufferBuilder out = WorldFx.begin();
		GlStateManager.blendFunc(770, 1);
		int[][] colors = {{0x5CFFB0, 0x3FC8FF}, {0x4DF0C0, 0x9A6BFF}, {0x7DFF9A, 0xFF6BC8}};
		for (int c = 0; c < 3; c++) {
			double[] last = null;
			for (int i = 0; i <= 90; i++) {
				double along = i / 90.0, a = -1.5 + c * 1.9 + along * 2.6 + Math.sin(along * 7 + t * 2 + c) * 0.13, r = 46 + Math.sin(along * 11 - t * 3 + c * 2) * 5;
				double low = 13 + c * 4 + Math.sin(along * 5 + t * 2.2 + c) * 3, tall = 15 + 7 * Math.sin(along * 23 + t * 6) * Math.sin(along * 9 - t * 4), seen = Math.sin(along * Math.PI) * (0.3 + 0.16 * Math.sin(along * 31 + t * 9 + c));
				double[] now = {Math.cos(a) * r, low, Math.sin(a) * r, tall, seen};
				if (last != null) {
					double[][] pair = {last, now, now, last};
					for (int part = 0; part < 2; part++) for (int k = 0; k < 4; k++) {
						double[] p = pair[k];
						double up = part == 0 ? k < 2 ? 0 : 0.22 : k < 2 ? 0.22 : 1;
						WorldFx.vertex(out, p[0], p[1] + p[3] * up, p[2], up < 0.5 ? colors[c][0] : colors[c][1], up == 0.22 ? p[4] : 0);
					}
				}
				last = now;
			}
		}
		WorldFx.end();
	}

	/** Each one has its own lane and falls again every few seconds somewhere else. */
	private static void meteors() {
		double t = seconds();
		BufferBuilder out = WorldFx.begin();
		GlStateManager.blendFunc(770, 1);
		for (int i = 0; i < 9; i++) {
			double wait = 3.5 + hash(i, 5, 1) * 5, at = t / wait + hash(i, 6, 1), p = (at - Math.floor(at)) * wait / 1.1;
			if (p > 1.35) continue;
			int trip = (int) Math.floor(at);
			double a = hash(i, trip, 2) * Math.PI * 2, up = 0.55 + hash(i, trip, 3) * 0.6;
			double x = Math.cos(a) * Math.cos(up) * 50, y = Math.sin(up) * 50, z = Math.sin(a) * Math.cos(up) * 50, way = hash(i, trip, 4) > 0.5 ? 1 : -1;
			double dx = -Math.sin(a) * way * 22, dy = -13, dz = Math.cos(a) * way * 22, head = Math.min(p, 1), tail = Math.max(0, p - 0.35), wide = 0.16;
			double seen = Math.min(1, (1.35 - p) * 3);
			double[] h = {x + dx * head, y + dy * head, z + dz * head}, e = {x + dx * tail, y + dy * tail, z + dz * tail};
			for (int side = -1; side <= 1; side += 2) {
				WorldFx.vertex(out, e[0], e[1], e[2], 0x7FB8FF, 0);
				WorldFx.vertex(out, h[0], h[1], h[2], 0xFFFFFF, seen);
				WorldFx.vertex(out, h[0], h[1] + wide * side, h[2], 0x9FD0FF, 0);
				WorldFx.vertex(out, e[0], e[1], e[2], 0x7FB8FF, 0);
			}
		}
		WorldFx.end();
	}
}
