package lol.realcat.simpleclient.fx;

import lol.realcat.simpleclient.Colors;
import lol.realcat.simpleclient.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/** Effects on the finished picture. */
public final class ScreenFx {
	/** The kept picture is refreshed this often instead of every frame, or it would never fade out completely at high frame rates. */
	private static final long STEP = 8_000_000;
	private static int kept, width, height;
	private static long keptAt, clicked;

	private ScreenFx() {}

	/** Mixes in what the world looked like a moment ago. Runs before the HUD, so text stays sharp. */
	public static void blur(Minecraft mc) {
		if (!Modules.MOTION_BLUR.enabled() || mc.world == null) {
			if (kept != 0) GlStateManager.deleteTextures(kept);
			kept = 0;
			return;
		}
		long now = System.nanoTime(), passed = now - keptAt;
		boolean fresh = kept == 0 || width != mc.width || height != mc.height || passed > 250_000_000;
		if (kept == 0) kept = GlStateManager.genTextures();
		GlStateManager.enableTexture();
		GlStateManager.bindTexture(kept);
		if (width != mc.width || height != mc.height || fresh) {
			width = mc.width;
			height = mc.height;
			GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGB8, width, height, 0, GL11.GL_RGB, GL11.GL_UNSIGNED_BYTE, (java.nio.ByteBuffer) null);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
		} else {
			mc.gameRenderer.setupGuiState();
			Window window = new Window(mc);
			double w = window.getScaledWidth(), h = window.getScaledHeight();
			int alpha = (int) (255 * Math.pow(Modules.BLUR_AMOUNT.get() / 100 * 0.88, Math.max(1, passed / (double) STEP)));
			GlStateManager.disableLighting();
			GlStateManager.disableDepthTest();
			GlStateManager.depthMask(false);
			GlStateManager.disableAlphaTest();
			GlStateManager.enableBlend();
			GlStateManager.blendFuncSeparate(770, 771, 0, 1);
			var out = Tesselator.getInstance().getBuffer();
			out.begin(GL11.GL_QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
			out.vertex(0, h, 0).texture(0, 0).color(255, 255, 255, alpha).nextVertex();
			out.vertex(w, h, 0).texture(1, 0).color(255, 255, 255, alpha).nextVertex();
			out.vertex(w, 0, 0).texture(1, 1).color(255, 255, 255, alpha).nextVertex();
			out.vertex(0, 0, 0).texture(0, 1).color(255, 255, 255, alpha).nextVertex();
			Tesselator.getInstance().end();
			GlStateManager.blendFuncSeparate(770, 771, 1, 0);
			GlStateManager.disableBlend();
			GlStateManager.enableAlphaTest();
			GlStateManager.depthMask(true);
			GlStateManager.enableDepthTest();
			GlStateManager.clearColor();
			GlStateManager.color4f(1, 1, 1, 1);
		}
		if (!fresh && passed < STEP) return;
		GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height);
		keptAt = now;
	}

	public static void click() {
		clicked = System.currentTimeMillis();
	}

	/** A ring that grows out of the crosshair. */
	public static void pulse(double cx, double cy) {
		double p = (System.currentTimeMillis() - clicked) / 320.0;
		if (p >= 1) return;
		double grow = 1 - Math.pow(1 - p, 3), outer = 4 + grow * Modules.PULSE_SIZE.get(), inner = outer * (0.55 + 0.35 * p);
		int rgb = Colors.of(Modules.PULSE_COLOR.get());
		var out = WorldFx.begin();
		for (int i = 0; i < 36; i++) {
			double a = i * Math.PI / 18, b = (i + 1) * Math.PI / 18;
			WorldFx.vertex(out, cx + Math.cos(b) * inner, cy + Math.sin(b) * inner, 0, rgb, 0);
			WorldFx.vertex(out, cx + Math.cos(b) * outer, cy + Math.sin(b) * outer, 0, rgb, 0.8 * (1 - p));
			WorldFx.vertex(out, cx + Math.cos(a) * outer, cy + Math.sin(a) * outer, 0, rgb, 0.8 * (1 - p));
			WorldFx.vertex(out, cx + Math.cos(a) * inner, cy + Math.sin(a) * inner, 0, rgb, 0);
		}
		GlStateManager.disableCull();
		WorldFx.end();
		GlStateManager.enableCull();
	}

	/** A circle for the crosshair. */
	public static void ring(double cx, double cy, double radius, double thick, int color, boolean edge) {
		GlStateManager.disableCull();
		var out = WorldFx.begin();
		if (edge) circle(out, cx, cy, radius - 0.8, radius + thick + 0.8, 0, 0.6);
		circle(out, cx, cy, radius, radius + thick, color, 1);
		WorldFx.end();
		GlStateManager.enableCull();
	}

	private static void circle(net.minecraft.client.render.vertex.BufferBuilder out, double cx, double cy, double inner, double outer, int rgb, double alpha) {
		for (int i = 0; i < 40; i++) {
			double a = i * Math.PI / 20, b = (i + 1) * Math.PI / 20;
			WorldFx.vertex(out, cx + Math.cos(b) * inner, cy + Math.sin(b) * inner, 0, rgb, alpha);
			WorldFx.vertex(out, cx + Math.cos(b) * outer, cy + Math.sin(b) * outer, 0, rgb, alpha);
			WorldFx.vertex(out, cx + Math.cos(a) * outer, cy + Math.sin(a) * outer, 0, rgb, alpha);
			WorldFx.vertex(out, cx + Math.cos(a) * inner, cy + Math.sin(a) * inner, 0, rgb, alpha);
		}
	}

	private static double bars;
	private static long framed;

	/** Color mood, dark or red edges and cinematic bars. Under the HUD, like the blur. */
	public static void picture(Minecraft mc) {
		long now = System.nanoTime();
		double slide = Math.exp((framed - now) / 9e7);
		framed = now;
		bars = Modules.BARS.enabled() ? 1 - (1 - bars) * slide : bars * slide;
		boolean mood = Modules.MOOD.enabled(), bar = bars > 0.004;
		double danger = mc.world == null || mc.player == null || !Modules.LOW_HEALTH.enabled() ? 0 : danger(mc.player.getHealth(), Modules.LOW_HEARTS.get() * 2);
		if (mc.world == null || !mood && !bar && danger == 0) return;
		mc.gameRenderer.setupGuiState();
		Window window = new Window(mc);
		double w = window.getScaledWidth(), h = window.getScaledHeight();
		GlStateManager.disableLighting();
		GlStateManager.disableDepthTest();
		GlStateManager.depthMask(false);
		GlStateManager.disableCull();
		if (mood) {
			// This blend doubles what it multiplies, so half grey changes nothing and more than that brightens.
			double[] c = switch (Modules.MOOD_KIND.get()) {
				case "Cool" -> new double[] {0.42, 0.5, 0.6};
				case "Rose" -> new double[] {0.6, 0.45, 0.53};
				case "Dusk" -> new double[] {0.5, 0.38, 0.52};
				case "Bright" -> new double[] {0.62, 0.62, 0.6};
				default -> new double[] {0.6, 0.5, 0.38};
			};
			double k = Modules.MOOD_STRENGTH.get() / 100;
			int rgb = 0;
			for (double v : c) rgb = rgb << 8 | (int) Math.round(255 * (0.5 + (v - 0.5) * k));
			var out = WorldFx.begin();
			GlStateManager.blendFuncSeparate(GL11.GL_DST_COLOR, GL11.GL_SRC_COLOR, 0, 1);
			box(out, 0, 0, w, h, rgb, 1, 1);
			WorldFx.end();
			if (Modules.MOOD_EDGES.get() > 0) edges(w, h, 0x080510, 0.8 * Modules.MOOD_EDGES.get() / 100, 0.45);
		}
		if (danger > 0) edges(w, h, 0xE0182A, danger * Modules.LOW_GLOW.get() / 100 * (0.8 + 0.2 * Math.sin(System.currentTimeMillis() / 180.0)), 0.3);
		if (bar) {
			double tall = h * Modules.BAR_SIZE.get() / 100 * bars;
			var out = WorldFx.begin();
			box(out, 0, 0, w, tall, 0, 1, 1);
			box(out, 0, h - tall, w, h, 0, 1, 1);
			WorldFx.end();
		}
		GlStateManager.blendFuncSeparate(770, 771, 1, 0);
		GlStateManager.enableCull();
		GlStateManager.depthMask(true);
		GlStateManager.enableDepthTest();
		GlStateManager.color4f(1, 1, 1, 1);
	}

	/** How red the screen gets: nothing at the limit, everything at half a heart. */
	static double danger(float health, double limit) {
		return health <= 0 || health > limit ? 0 : 0.45 + 0.55 * Math.clamp((limit - health) / Math.max(limit - 1, 1), 0.0, 1.0);
	}

	private static void box(net.minecraft.client.render.vertex.BufferBuilder out, double x0, double y0, double x1, double y1, int rgb, double top, double bottom) {
		WorldFx.vertex(out, x0, y1, 0, rgb, bottom);
		WorldFx.vertex(out, x1, y1, 0, rgb, bottom);
		WorldFx.vertex(out, x1, y0, 0, rgb, top);
		WorldFx.vertex(out, x0, y0, 0, rgb, top);
	}

	/** Four strips that fade towards the middle. */
	private static void edges(double w, double h, int rgb, double alpha, double reach) {
		double dx = w * reach, dy = h * reach;
		var out = WorldFx.begin();
		box(out, 0, 0, w, dy, rgb, alpha, 0);
		box(out, 0, h - dy, w, h, rgb, 0, alpha);
		for (int side = 0; side < 2; side++) {
			double from = side * w, to = side == 0 ? dx : w - dx;
			WorldFx.vertex(out, from, 0, 0, rgb, alpha);
			WorldFx.vertex(out, to, 0, 0, rgb, 0);
			WorldFx.vertex(out, to, h, 0, rgb, 0);
			WorldFx.vertex(out, from, h, 0, rgb, alpha);
		}
		WorldFx.end();
	}
}
