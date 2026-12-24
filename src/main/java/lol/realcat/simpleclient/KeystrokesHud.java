package lol.realcat.simpleclient;

import lol.realcat.simpleclient.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.KeyBinding;
import org.lwjgl.input.Keyboard;

public final class KeystrokesHud extends HudModule {
	private static final int KEY = 20, GAP = 2, WIDE = 31;

	public KeystrokesHud() {
		super("keystrokes", "Keystrokes", "Shows your movement keys and mouse buttons", true, 0.01, 0.55);
	}

	@Override
	public int width() {
		return KEY * 3 + GAP * 2;
	}

	@Override
	public int height() {
		return KEY * 3 + GAP * 3 + 10;
	}

	@Override
	protected void draw(boolean preview) {
		var o = Minecraft.getInstance().options;
		int row = KEY + GAP;
		key(o.forwardKey, null, row, 0, KEY, KEY);
		key(o.leftKey, null, 0, row, KEY, KEY);
		key(o.backKey, null, row, row, KEY, KEY);
		key(o.rightKey, null, row * 2, row, KEY, KEY);
		key(o.attackKey, "LMB", 0, row * 2, WIDE, KEY);
		key(o.useKey, "RMB", WIDE + GAP, row * 2, WIDE, KEY);
		key(o.jumpKey, "", 0, row * 3, width(), 10);
	}

	private void key(KeyBinding key, String label, int x, int y, int w, int h) {
		boolean down = key.isPressed();
		int tint = Colors.of(color.get());
		if (down) Ui.panel(x, y, w, h, tint);
		else if (background.get()) Ui.panel(x, y, w, h, Ui.HUD_BACKGROUND);
		int ink = down ? Ui.ON_ACCENT : tint;
		if (label == null) label = SimpleClient.keyName(key.getKeyCode());
		if (label.isEmpty()) Ui.rect(x + w / 2 - 8, y + h / 2 - 1, 16, 1, ink);
		else Ui.centeredPixels(label, x + 1, w, y + h / 2 - 3, ink);
	}
}
