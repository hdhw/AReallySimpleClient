package lol.realcat.simpleclient.ui;

import lol.realcat.simpleclient.Modules;
import lol.realcat.simpleclient.SimpleClient;
import lol.realcat.simpleclient.fx.Emotes;
import lol.realcat.simpleclient.fx.Emotes.Emote;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.platform.GlStateManager;

/** Shows while its key is held. Point at a move and let go to play it. The mouse wheel turns the page. */
public final class EmoteWheel extends Screen {
	private static final int INNER = 42, OUTER = 100, EACH = 8, PAGES = (Emote.values().length + EACH - 1) / EACH;
	private static int page;
	private Emote picked;
	private final long opened = System.currentTimeMillis();

	@Override
	public void render(int mouseX, int mouseY, float tickDelta) {
		double cx = width / 2.0, cy = height / 2.0, dx = mouseX - cx, dy = mouseY - cy;
		Emote[] all = java.util.Arrays.copyOfRange(Emote.values(), page * EACH, Math.min((page + 1) * EACH, Emote.values().length));
		// The first one is centred at the top and the rest follow clockwise.
		picked = Math.hypot(dx, dy) < INNER * 0.6 ? null : all[Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(dx, -dy)) / (360.0 / all.length)), all.length)];
		double in = Math.min(1, (System.currentTimeMillis() - opened) / 120.0), grow = 0.85 + 0.15 * (1 - Math.pow(1 - in, 3));
		GlStateManager.pushMatrix();
		GlStateManager.translated(cx, cy, 0);
		GlStateManager.scaled(grow, grow, 1);
		for (Emote e : all) {
			double middle = e.ordinal() % EACH * Math.PI * 2 / all.length;
			boolean on = e == picked;
			slice(middle, Math.PI / all.length - 0.025, on);
			Type.STRONG.center(e.label, Math.sin(middle) * 71 - 40, 80, -Math.cos(middle) * 71, on ? Ui.ON_ACCENT : Ui.TEXT);
		}
		Ui.round(-42, OUTER + 5, 84, 25, 9, 0xD01B1626);
		for (int i = 0; i < PAGES; i++) Ui.round((i - (PAGES - 1) / 2.0) * 10 - 2.5, OUTER + 9, 5, 5, 2.5, i == page ? Ui.ACCENT : 0xA0FFFFFF);
		Type.SMALL.center("Scroll for more", -60, 120, OUTER + 22, 0xFFFFFFFF);
		GlStateManager.popMatrix();
		Emotes.preview = picked;
		Wardrobe.entity(minecraft.player, (int) cx, (int) cy + 28, 27, 20);
		Emotes.preview = null;
	}

	@Override
	public void handleMouse() {
		super.handleMouse();
		int wheel = org.lwjgl.input.Mouse.getEventDWheel();
		if (wheel != 0) page = Math.floorMod(page + (wheel > 0 ? -1 : 1), PAGES);
	}

	private static void slice(double middle, double half, boolean on) {
		int steps = 10;
		GlStateManager.disableTexture();
		GlStateManager.enableBlend();
		GlStateManager.disableCull();
		GlStateManager.blendFuncSeparate(770, 771, 1, 771);
		GlStateManager.shadeModel(org.lwjgl.opengl.GL11.GL_SMOOTH);
		var out = net.minecraft.client.render.vertex.Tesselator.getInstance().getBuffer();
		out.begin(org.lwjgl.opengl.GL11.GL_QUADS, net.minecraft.client.render.vertex.DefaultVertexFormat.POSITION_COLOR);
		int near = on ? Ui.ACCENT : 0xE01B1524, far = on ? Ui.ROSE : 0xE0251C30;
		double outer = on ? OUTER + 4 : OUTER;
		for (int i = 0; i < steps; i++) {
			double a = middle - half + half * 2 * i / steps, b = middle - half + half * 2 * (i + 1) / steps;
			ring(out, a, b, INNER, outer, near, far);
			// Fades out over the last unit, because the game's edges aren't smoothed.
			ring(out, a, b, outer, outer + 0.8, far, far & 0xFFFFFF);
			ring(out, a, b, INNER - 0.8, INNER, near & 0xFFFFFF, near);
		}
		net.minecraft.client.render.vertex.Tesselator.getInstance().end();
		GlStateManager.shadeModel(org.lwjgl.opengl.GL11.GL_FLAT);
		GlStateManager.enableCull();
		GlStateManager.enableTexture();
	}

	private static void ring(net.minecraft.client.render.vertex.BufferBuilder out, double a, double b, double inner, double outer, int near, int far) {
		double[][] corners = {{a, inner}, {b, inner}, {b, outer}, {a, outer}};
		for (int k = 0; k < 4; k++) {
			int c = k < 2 ? near : far;
			out.vertex(Math.sin(corners[k][0]) * corners[k][1], -Math.cos(corners[k][0]) * corners[k][1], 0).color(c >> 16 & 255, c >> 8 & 255, c & 255, c >>> 24).nextVertex();
		}
	}

	@Override
	public void tick() {
		if (SimpleClient.isKeyDown(Modules.EMOTES.key)) return;
		minecraft.openScreen(null);
		if (picked != null) Emotes.play(minecraft, picked);
	}

	@Override
	public boolean shouldPauseGame() {
		return false;
	}
}
