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
}
