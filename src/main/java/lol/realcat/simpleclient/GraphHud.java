package lol.realcat.simpleclient;

import java.util.Locale;
import lol.realcat.simpleclient.fx.WorldFx;
import lol.realcat.simpleclient.ui.Ui;

/** A bar for each of the last frames, so a stutter shows as a spike. */
public final class GraphHud extends HudModule {
	private static final int BARS = 100;

	public GraphHud() {
		super("fps_graph", "FPS Graph", "A bar for each frame, so stutters show up as spikes", false, 0.01, 0.98);
	}

	@Override
	public int width() {
		return BARS + 8;
	}

	@Override
	public int height() {
		return 44;
	}

	@Override
	protected void draw(boolean preview) {
		if (background.get()) Ui.panel(0, 0, width(), height(), Ui.HUD_BACKGROUND);
		float worst = 0;
		for (int i = 0; i < BARS; i++) worst = Math.max(worst, Stats.frameTime(i));
		// At least 4 ms tall, or a smooth game would look like a rough one.
		double tall = 26 / Math.max(4, worst);
		var out = WorldFx.begin();
		for (int i = 0; i < BARS; i++) {
			float ms = Stats.frameTime(i);
			int rgb = ms > 33.4f ? 0xFF5A5F : ms > 16.7f ? 0xFFC94D : 0x6BE58A;
			double x = 4 + BARS - 1 - i, top = 40 - Math.max(0.5, ms * tall);
			WorldFx.vertex(out, x, 40, 0, rgb, 0.9);
			WorldFx.vertex(out, x + 1, 40, 0, rgb, 0.9);
			WorldFx.vertex(out, x + 1, top, 0, rgb, 0.9);
			WorldFx.vertex(out, x, top, 0, rgb, 0.9);
		}
		WorldFx.end();
		Ui.shadowText(String.format(Locale.ROOT, "%.1f ms worst", worst), 4, 3, Colors.of(color.get()));
	}
}
