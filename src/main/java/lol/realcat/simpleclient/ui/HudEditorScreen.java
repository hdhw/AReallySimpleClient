package lol.realcat.simpleclient.ui;

import lol.realcat.simpleclient.HudModule;
import lol.realcat.simpleclient.Modules;
import lol.realcat.simpleclient.SimpleClient;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.input.Mouse;

/** Drag HUD elements around and scroll to resize them. */
final class HudEditorScreen extends Panel {
	private static final int SNAP = 5;
	private HudModule dragging;
	private int grabX, grabY;
	private boolean middleX, middleY;

	HudEditorScreen(Screen parent) {
		super(parent);
	}

	@Override
	public void removed() {
		SimpleClient.save();
	}

	@Override
	protected void draw() {
		if (minecraft.world == null) TitleScene.draw(width, height);
		Ui.rect(0, 0, width, height, 0x70000000);
		if (!Mouse.isButtonDown(0)) dragging = null;
		if (dragging != null) {
			drag();
			// Shows what it snapped to.
			if (middleX) Ui.round(width / 2.0 - 0.5, 0, 1, height, 0, Ui.ACCENT);
			if (middleY) Ui.round(0, height / 2.0 - 0.5, width, 1, 0, Ui.ACCENT);
		}
		HudModule hovered = dragging != null ? dragging : at(mx, my);
		for (HudModule m : Modules.HUD) {
			if (!m.enabled()) continue;
			m.render(width, height, true);
			Ui.panel(m.left(width) - 2, m.top(height) - 2, w(m) + 4, h(m) + 4, Ui.clear(Ui.ACCENT, 0.12 + 0.3 * ease(m.id, m == hovered)));
		}
		int x = width / 2 - 105, y = height / 2 - 28;
		Ui.shadow(x, y, 210, 56, 12, 0x90000000);
		Ui.outlined(x, y, 210, 56, 10, Ui.PANEL, Ui.LINE);
		Type.BODY.center(hovered == null ? "Drag, scroll to resize, right-click to edit" : hovered.name, x, 210, y + 15, Ui.TEXT);
		button("Done", "check", width / 2 - 40, height / 2 + 1, 80, 20, true, () -> minecraft.openScreen(parent));
	}

	private void drag() {
		double x = mx - grabX, y = my - grabY;
		int w = w(dragging), h = h(dragging);
		middleX = Math.abs(x + w / 2.0 - width / 2.0) < SNAP;
		middleY = Math.abs(y + h / 2.0 - height / 2.0) < SNAP;
		if (middleX) x = (width - w) / 2.0;
		if (middleY) y = (height - h) / 2.0;
		dragging.moveTo(x, y, width, height);
	}

	private static int w(HudModule m) {
		return (int) Math.ceil(m.width() * m.scale.get());
	}

	private static int h(HudModule m) {
		return (int) Math.ceil(m.height() * m.scale.get());
	}

	private HudModule at(int x, int y) {
		for (int i = Modules.HUD.size() - 1; i >= 0; i--) {
			HudModule m = Modules.HUD.get(i);
			if (m.enabled() && Ui.inside(x, y, m.left(width), m.top(height), w(m), h(m))) return m;
		}
		return null;
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		HudModule m = at(mouseX, mouseY);
		if (button == 1 && m != null) {
			MenuScreen.show(m);
			minecraft.openScreen(parent instanceof MenuScreen ? parent : new MenuScreen(parent));
			return;
		}
		if (button != 0 || m == null || Ui.inside(mouseX, mouseY, width / 2 - 40, height / 2 + 1, 80, 20)) {
			super.mouseClicked(mouseX, mouseY, button);
			return;
		}
		dragging = m;
		grabX = mouseX - m.left(width);
		grabY = mouseY - m.top(height);
	}

	@Override
	protected void wheel(int direction) {
		HudModule m = at(mx, my);
		if (m != null) m.scale.set(m.scale.get() + direction * 0.1);
	}
}
