package lol.realcat.simpleclient.ui;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.function.DoubleBinaryOperator;
import lol.realcat.simpleclient.SimpleClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.resource.Identifier;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/** Drawing helpers shared by the HUD and the menus. Curves are painted once per size at screen resolution, so edges stay smooth and cost one draw call. */
public final class Ui {
	public static final int PANEL = 0xFF1A1524, SIDE = 0xFF140F1C, CARD = 0xFF241D31, CARD_HOVER = 0xFF2E2540, LINE = 0xFF3D3252,
			TEXT = 0xFFF6F0FA, MUTED = 0xFFA99DB8, ON_ACCENT = 0xFF2B1420, HUD_BACKGROUND = 0x80100E13;
	/** Menu colours to pick from: the main one and the one its gradients run to. */
	static final int[][] THEMES = {{0xFFFFB38A, 0xFFFF8FA3}, {0xFFFFA8D0, 0xFFF27FC0}, {0xFFC9ADFF, 0xFF9C8CFF}, {0xFF93CDFF, 0xFF7FA6FF}, {0xFF93F0C4, 0xFF5FD6CB}, {0xFFFFDC7A, 0xFFFFB057}};
	public static int ACCENT = THEMES[0][0], ROSE = THEMES[0][1];
	private static final int SHADOW = 64;
	private static final Map<Integer, Identifier> CIRCLES = new HashMap<>();
	private static Identifier shadow, dot;
	private static int guiWidth, guiHeight, guiOption, guiScale = 1;
	private static float menuScale;
	/** Fades everything drawn through this class. */
	static float alpha = 1;

	private Ui() {}

	public static TextRenderer font() {
		return Minecraft.getInstance().textRenderer;
	}

	/** Uses the menu colour saved in the profile. */
	public static void theme() {
		String saved = SimpleClient.profiles.cosmetics.get("theme");
		int i = saved != null && saved.matches("[0-9]") ? Math.min(saved.charAt(0) - '0', THEMES.length - 1) : 0;
		ACCENT = THEMES[i][0];
		ROSE = THEMES[i][1];
	}

	/** A dark surface with some of the menu colour in it. */
	static int tint(int base, double amount) {
		return mix(base, ROSE, (float) amount);
	}

	/** Real pixels per unit. */
	static float unit() {
		if (menuScale > 0) return menuScale;
		Minecraft mc = Minecraft.getInstance();
		if (mc.width != guiWidth || mc.height != guiHeight || mc.options.guiScale != guiOption) {
			guiWidth = mc.width;
			guiHeight = mc.height;
			guiOption = mc.options.guiScale;
			guiScale = new Window(mc).getScale();
		}
		return guiScale;
	}

	/** Menus pick their own scale, so they look the same at every GUI size. 0 goes back to the game's. */
	static void menuScale(float scale) {
		menuScale = scale;
	}

	static float snap(double v) {
		return Math.round(v * unit()) / unit();
	}

	public static void rect(int x, int y, int w, int h, int color) {
		GuiElement.fill(x, y, x + w, y + h, fade(color));
	}

	/** The rounded box behind HUD elements and vanilla buttons. */
	public static void panel(double x, double y, double w, double h, int color) {
		round(x, y, w, h, 4, color, color);
	}

	static void round(double x, double y, double w, double h, double radius, int color) {
		round(x, y, w, h, radius, color, color);
	}

	/** A filled box with a one pixel outline. */
	static void outlined(double x, double y, double w, double h, double radius, int fill, int line) {
		round(x, y, w, h, radius, line);
		double p = 1 / unit();
		round(x + p, y + p, w - p * 2, h - p * 2, radius - p, fill);
	}

	/** The colour runs from the top left to the bottom right corner. */
	public static void round(double x, double y, double w, double h, double radius, int from, int to) {
		float u = unit();
		int left = Math.round((float) x * u), top = Math.round((float) y * u), right = Math.round((float) (x + w) * u), bottom = Math.round((float) (y + h) * u);
		int r = Math.min(Math.round((float) radius * u), Math.min(right - left, bottom - top) / 2);
		if (right <= left || bottom <= top) return;
		int size = Math.max(1, r);
		nine(circle(size), left / u, top / u, right / u, bottom / u, r / u, from, to);
	}

	private static Identifier circle(int radius) {
		return CIRCLES.computeIfAbsent(radius, n -> mask("circle" + n, n * 2, (x, y) -> n - Math.hypot(x - n, y - n) + 0.5));
	}

	/** A soft shadow around a box. */
	static void shadow(double x, double y, double w, double h, double spread, int color) {
		if (shadow == null) shadow = mask("shadow", SHADOW * 2, (px, py) -> Math.pow(Math.max(0, 1 - Math.hypot(px - SHADOW, py - SHADOW) / SHADOW), 1.7));
		nine(shadow, x - spread, y - spread, x + w + spread, y + h + spread, spread * 2, color, color);
	}

	/** A plain strip that fades from one colour to another, on top of anything already drawn. */
	static void strip(double x, double y, double w, double h, int top, int bottom) {
		GlStateManager.disableDepthTest();
		BufferBuilder out = begin(circle(8));
		vertex(out, x, y + h, 0.5, 0.5, fade(bottom));
		vertex(out, x + w, y + h, 0.5, 0.5, fade(bottom));
		vertex(out, x + w, y, 0.5, 0.5, fade(top));
		vertex(out, x, y, 0.5, 0.5, fade(top));
		end();
		GlStateManager.enableDepthTest();
	}

	/** Draws a picture in nine pieces so only its corners keep their shape. */
	private static void nine(Identifier texture, double x0, double y0, double x1, double y1, double corner, int from, int to) {
		double[] xs = {x0, x0 + corner, x1 - corner, x1}, ys = {y0, y0 + corner, y1 - corner, y1}, uv = {0, 0.5, 0.5, 1};
		BufferBuilder out = begin(texture);
		for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) for (int c = 0; c < 4; c++) {
			int a = i + (c == 1 || c == 2 ? 1 : 0), b = j + (c < 2 ? 1 : 0);
			int color = fade(from == to ? from : mix(from, to, (float) ((xs[a] - x0) / (x1 - x0) + (ys[b] - y0) / (y1 - y0)) / 2));
			vertex(out, xs[a], ys[b], uv[a], uv[b], color);
		}
		end();
	}

	public static BufferBuilder begin(Identifier texture) {
		GlStateManager.enableTexture();
		Minecraft.getInstance().getTextureManager().bind(texture);
		GlStateManager.enableBlend();
		// The game drops nearly clear pixels by default, which would cut the soft edges off.
		GlStateManager.disableAlphaTest();
		GlStateManager.blendFuncSeparate(770, 771, 1, 771);
		GlStateManager.shadeModel(GL11.GL_SMOOTH);
		BufferBuilder out = Tesselator.getInstance().getBuffer();
		out.begin(GL11.GL_QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
		return out;
	}

	static void vertex(BufferBuilder out, double x, double y, double u, double v, int color) {
		out.vertex(x, y, 0).texture(u, v).color(color >> 16 & 255, color >> 8 & 255, color & 255, color >>> 24).nextVertex();
	}

	static void quad(BufferBuilder out, double x, double y, double w, double h, double u0, double v0, double u1, double v1, int color) {
		vertex(out, x, y + h, u0, v1, color);
		vertex(out, x + w, y + h, u1, v1, color);
		vertex(out, x + w, y, u1, v0, color);
		vertex(out, x, y, u0, v0, color);
	}

	public static void end() {
		Tesselator.getInstance().end();
		GlStateManager.shadeModel(GL11.GL_FLAT);
		GlStateManager.enableAlphaTest();
		GlStateManager.disableBlend();
		GlStateManager.clearColor();
		GlStateManager.color4f(1, 1, 1, 1);
	}

	/** A soft round light, for things that glow. */
	public static Identifier dot() {
		if (dot == null) dot = mask("dot", 32, (x, y) -> {
			double r = Math.hypot(x - 16, y - 16) / 16;
			return Math.clamp((0.42 - r) * 9, 0.0, 1.0) + 0.45 * Math.pow(Math.max(0, 1 - r), 2);
		});
		return dot;
	}

	private static Identifier mask(String name, int size, DoubleBinaryOperator coverage) {
		BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < size; y++) for (int x = 0; x < size; x++) {
			double a = Math.clamp(coverage.applyAsDouble(x + 0.5, y + 0.5), 0.0, 1.0);
			image.setRGB(x, y, (int) Math.round(a * 255) << 24 | 0xFFFFFF);
		}
		return upload(name, new DynamicTexture(image));
	}

	public static Identifier upload(String name, DynamicTexture texture) {
		Identifier id = Minecraft.getInstance().getTextureManager().register("simpleclient_" + name, texture);
		GlStateManager.bindTexture(texture.getGlId());
		smooth();
		return id;
	}

	static void smooth() {
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
	}

	static int fade(int color) {
		return alpha >= 1 ? color : Math.round((color >>> 24) * alpha) << 24 | color & 0xFFFFFF;
	}

	static int clear(int color, double opacity) {
		return (int) ((color >>> 24) * opacity) << 24 | color & 0xFFFFFF;
	}

	public static int mix(int a, int b, float t) {
		int out = 0;
		for (int s = 0; s < 32; s += 8) out |= Math.round((a >>> s & 255) + ((b >>> s & 255) - (a >>> s & 255)) * t) << s;
		return out;
	}

	/** Minecraft's own font, for the HUD. */
	public static void shadowText(String text, float x, float y, int color) {
		GlStateManager.enableBlend();
		font().drawWithShadow(text, x, y, color);
	}

	/** Minecraft's own font, for the HUD. */
	public static void centeredPixels(String text, int x, int w, int y, int color) {
		GlStateManager.enableBlend();
		font().draw(text, x + (w - font().getWidth(text)) / 2, y, color, false);
	}

	public static boolean inside(int mx, int my, double x, double y, double w, double h) {
		return mx >= x && my >= y && mx < x + w && my < y + h;
	}
}
