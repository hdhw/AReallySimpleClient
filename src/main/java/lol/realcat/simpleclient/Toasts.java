package lol.realcat.simpleclient;

import lol.realcat.simpleclient.ui.Type;
import lol.realcat.simpleclient.ui.Ui;
import net.minecraft.client.render.platform.GlStateManager;

/** A short note at the top of the screen. A new one takes the place of the last. */
public final class Toasts {
	private static final long SHOW_MS = 2400;
	private static String text = "";
	private static long since;

	private Toasts() {}

	public static void show(String line) {
		// The next one starts where this one is, instead of sliding in again.
		since = System.currentTimeMillis() - (visible() ? 200 : 0);
		text = line;
	}

	static boolean visible() {
		return System.currentTimeMillis() - since < SHOW_MS;
	}

	static String text() {
		return visible() ? text : "";
	}

	static void draw(int screenWidth) {
		if (!visible()) return;
		double age = System.currentTimeMillis() - since, in = Math.min(1, Math.min(age / 200, (SHOW_MS - age) / 200)), ease = 1 - Math.pow(1 - in, 3);
		double w = Type.STRONG.width(text) + 22;
		GlStateManager.pushMatrix();
		GlStateManager.translated((screenWidth - w) / 2, 40 * ease - 20, 0);
		Ui.round(0, 0, w, 18, 9, 0xE61A1524, 0xE61A1524);
		Ui.round(7, 7, 4, 4, 2, Ui.ACCENT, Ui.ROSE);
		Type.STRONG.draw(text, 15, 9, Ui.TEXT);
		GlStateManager.popMatrix();
	}
}
