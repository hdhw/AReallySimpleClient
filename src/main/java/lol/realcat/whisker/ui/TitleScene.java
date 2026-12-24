package lol.realcat.whisker.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.resource.Identifier;

/** The menu background: a cat watching the sunset. Painted once, then drawn as a single picture. */
public final class TitleScene {
	private static final int W = 384, H = 216, DETAIL = 4;
	private static final int[] SKY = {0x171229, 0x2A1C40, 0x4A2850, 0x7A3B5C, 0xB45560, 0xE88A66, 0xFFC08F};
	private static final int[][] STARS = stars();
	private static Identifier texture;

	private TitleScene() {}

	public static void draw(int width, int height) {
		Minecraft mc = Minecraft.getInstance();
		if (texture == null) texture = Ui.upload("title", new DynamicTexture(paint()));
		mc.getTextureManager().bind(texture);
		GlStateManager.color4f(1, 1, 1, 1);
		double scale = Math.max(width / (double) W, height / (double) H);
		int w = (int) Math.ceil(W * scale), h = (int) Math.ceil(H * scale), left = width - w, top = height - h;
		GuiElement.drawTexture(left, top, 0, 0, W, H, w, h, W, H);
		long now = System.currentTimeMillis();
		for (int[] s : STARS) {
			int alpha = (int) (110 + 100 * Math.sin(now / 900.0 + s[2]));
			double size = 0.7 + s[2] % 3 * 0.35;
			Ui.round(left + s[0] * scale, top + s[1] * scale, size, size, size, alpha << 24 | 0xFFF4DC);
		}
	}

	private static int[][] stars() {
		Random random = new Random(21);
		int[][] stars = new int[70][];
		for (int i = 0; i < stars.length; i++) stars[i] = new int[] {random.nextInt(W), random.nextInt(95), random.nextInt(100)};
		return stars;
	}

	private static BufferedImage paint() {
		int w = W * DETAIL, h = H * DETAIL;
		BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		Random grain = new Random(4);
		for (int x = 0; x < w; x++) {
			double at = x / (double) DETAIL, far = hill(0, at), middle = hill(1, at), near = hill(2, at);
			for (int y = 0; y < h; y++) {
				double down = y / (double) DETAIL;
				int rgb = sky(at, down, grain.nextDouble() - 0.5);
				rgb = Ui.mix(rgb, 0x5A2F50, over(down, far));
				rgb = Ui.mix(rgb, 0x2B1B38, over(down, middle));
				image.setRGB(x, y, 0xFF000000 | Ui.mix(rgb, 0x120D1C, over(down, near)));
			}
		}
		Graphics2D g = image.createGraphics();
		double size = 40 * DETAIL, left = 306 * DETAIL - size / 2, top = (hill(2, 306) + 2) * DETAIL - size;
		Icon.paint("tail", g, left + size * 0.72, top + size * 0.2, size * 0.85, new Color(0x120D1C));
		Icon.paint("cat", g, left, top, size, new Color(0x120D1C));
		g.dispose();
		return image;
	}

	/** How much of a pixel is below a line, for smooth edges. */
	private static float over(double y, double line) {
		return (float) Math.clamp((y - line) * DETAIL + 0.5, 0.0, 1.0);
	}

	private static double hill(int layer, double x) {
		return switch (layer) {
			case 0 -> 150 + Math.sin(x / 34.0) * 9 + Math.sin(x / 13.0) * 3;
			case 1 -> 168 + Math.sin(x / 47.0 + 2) * 11 + Math.sin(x / 17.0) * 2;
			default -> 190 - Math.exp(-Math.pow((x - 306) / 70.0, 2)) * 26 + Math.sin(x / 29.0) * 3;
		};
	}

	/** A little grain hides the steps between colours. */
	private static int sky(double x, double y, double grain) {
		double sun = Math.hypot(x - 306, y - 118), t = Math.clamp(y / 160 + Math.max(0, 0.18 - sun / 700) + grain * 0.012, 0.0, 0.999) * (SKY.length - 1);
		int rgb = Ui.mix(SKY[(int) t], SKY[Math.min((int) t + 1, SKY.length - 1)], (float) (t % 1));
		rgb = Ui.mix(rgb, 0xFFE0B0, (float) (Math.exp(-Math.max(0, sun - 34) / 22) * 0.45));
		return Ui.mix(rgb, 0xFFE6C0, over(34, sun));
	}
}
