package lol.realcat.simpleclient;

import java.awt.Color;

public final class Colors {
	public static final String[] NAMES = {"White", "Peach", "Red", "Gold", "Green", "Aqua", "Blue", "Pink", "Chroma"};
	private static final int[] VALUES = {0xFFFFFFFF, 0xFFFFB38A, 0xFFFF5A5F, 0xFFFFC94D, 0xFF6BE58A, 0xFF5CE1E6, 0xFF6C9BFF, 0xFFFF8AC4};

	private Colors() {}

	/** Whether a choice is a list of these colours, so the menu can draw swatches. */
	public static boolean isColor(Setting.Choice c) {
		return c.options.equals(java.util.List.of(NAMES));
	}

	public static int of(String name) {
		for (int i = 0; i < VALUES.length; i++) if (NAMES[i].equals(name)) return VALUES[i];
		return Color.HSBtoRGB((System.currentTimeMillis() % 4000) / 4000f, 0.6f, 1f);
	}
}
