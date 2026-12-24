package lol.realcat.simpleclient;

import lol.realcat.simpleclient.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.MathHelper;

/** A dot that swings the way you move your mouse. */
public final class MouseHud extends HudModule {
	private double x, y;
	private float yaw, pitch;
	private long last;

	public MouseHud() {
		super("mouse_strokes", "Mouse Strokes", "A dot that swings the way you move your mouse", false, 0.01, 0.78);
	}

	@Override
	public int width() {
		return 40;
	}

	@Override
	public int height() {
		return 40;
	}

	@Override
	protected void draw(boolean preview) {
		var me = Minecraft.getInstance().player;
		if (me != null) {
			long now = System.nanoTime();
			double fade = Math.exp((last - now) / 7e7);
			x = Math.clamp((x + MathHelper.wrapDegrees(me.yaw - yaw)) * fade, -15.0, 15.0);
			y = Math.clamp((y + me.pitch - pitch) * fade, -15.0, 15.0);
			last = now;
			yaw = me.yaw;
			pitch = me.pitch;
		}
		if (background.get()) Ui.panel(0, 0, 40, 40, Ui.HUD_BACKGROUND);
		int ink = Colors.of(color.get());
		Ui.round(19, 19, 2, 2, 1, 0x80FFFFFF, 0x80FFFFFF);
		Ui.round(17 + x, 17 + y, 6, 6, 3, ink, ink);
	}
}
