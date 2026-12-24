package lol.realcat.simpleclient;

import lol.realcat.simpleclient.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.MathHelper;

/** A strip that turns with you, with your waypoints on it. */
public final class CompassHud extends HudModule {
	private static final String[] NAMES = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
	private static final int HALF = 95, VIEW = 80;
	private final Setting.Bool points = add(new Setting.Bool("Waypoints", true));

	public CompassHud() {
		super("compass", "Compass", "A strip that shows where you face, with your waypoints on it", false, 0.5, 0.01);
	}

	@Override
	public int width() {
		return HALF * 2;
	}

	@Override
	public int height() {
		return 22;
	}

	/** Where an angle goes on the strip, counted from its middle. */
	static double offset(double angle, double yaw) {
		return MathHelper.wrapDegrees((float) (angle - yaw)) * HALF / VIEW;
	}

	private static int faded(int color, double at) {
		return (int) (255 * Math.clamp((HALF - Math.abs(at)) / 30, 0.0, 1.0)) << 24 | color & 0xFFFFFF;
	}

	@Override
	protected void draw(boolean preview) {
		var me = Minecraft.getInstance().player;
		double yaw = me == null ? 200 : me.yaw;
		if (background.get()) Ui.panel(0, 0, width(), height(), Ui.HUD_BACKGROUND);
		int ink = Colors.of(color.get());
		for (int angle = 0; angle < 360; angle += 15) {
			double at = offset(angle, yaw);
			if (Math.abs(at) > HALF - 8) continue;
			int shade = faded(ink, at);
			if (angle % 45 != 0) Ui.panel(HALF + at - 0.5, 7, 1, 4, shade);
			else {
				String name = NAMES[angle / 45];
				Ui.shadowText(name, (float) (HALF + at - Ui.font().getWidth(name) / 2.0), 5, shade);
			}
		}
		Ui.panel(HALF - 0.5, 1, 1, 3, ink);
		if (me == null || !points.get()) return;
		for (Waypoints.Point p : Waypoints.shown()) {
			double at = Math.clamp(offset(Math.toDegrees(Math.atan2(p.z() + 0.5 - me.z, p.x() + 0.5 - me.x)) - 90, yaw), -HALF + 5.0, HALF - 5.0);
			Ui.round(HALF + at - 2.5, 15, 5, 5, 2.5, Colors.of(p.color()), Colors.of(p.color()));
		}
	}
}
