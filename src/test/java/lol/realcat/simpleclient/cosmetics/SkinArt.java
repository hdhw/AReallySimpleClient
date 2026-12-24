package lol.realcat.simpleclient.cosmetics;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/** Skins made for the tests and pictures, so nobody's real skin is needed. */
public final class SkinArt {
	private SkinArt() {}

	/** Someone in a cat hoodie. {@code old} is the 64x32 kind, which has one arm and one leg for both sides. */
	public static BufferedImage hoodie(int hood, int fur, boolean slim, boolean old) {
		BufferedImage out = new BufferedImage(64, old ? 32 : 64, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = out.createGraphics();
		int dark = new Color(hood).darker().getRGB(), arm = slim ? 3 : 4;
		box(g, 0, 0, 8, 8, 8, hood);
		fill(g, 9, 9, 6, 7, fur);
		fill(g, 10, 11, 1, 2, 0x2B1420);
		fill(g, 13, 11, 1, 2, 0x2B1420);
		fill(g, 11, 13, 2, 1, 0xFF8FA3);
		fill(g, 9, 0, 2, 2, dark);
		fill(g, 13, 0, 2, 2, dark);
		box(g, 16, 16, 8, 12, 4, hood);
		fill(g, 22, 26, 4, 3, dark);
		fill(g, 23, 20, 1, 3, 0xFFFFFF);
		fill(g, 25, 20, 1, 3, 0xFFFFFF);
		limb(g, 40, 16, arm, hood, fur);
		limb(g, 0, 16, 4, 0x3A3550, 0xF6F0FA);
		if (!old) {
			limb(g, 32, 48, arm, hood, fur);
			limb(g, 16, 48, 4, 0x3A3550, 0xF6F0FA);
		}
		g.dispose();
		return out;
	}

	private static void limb(Graphics2D g, int x, int y, int w, int cloth, int end) {
		box(g, x, y, w, 12, 4, cloth);
		fill(g, x, y + 13, w * 2 + 8, 3, end);
		fill(g, x + 4 + w, y, w, 4, end);
	}

	private static void box(Graphics2D g, int x, int y, int w, int h, int d, int color) {
		fill(g, x + d, y, w * 2, d, color);
		fill(g, x, y + d, w * 2 + d * 2, h, color);
	}

	private static void fill(Graphics2D g, int x, int y, int w, int h, int color) {
		g.setColor(new Color(color));
		g.fillRect(x, y, w, h);
	}
}
