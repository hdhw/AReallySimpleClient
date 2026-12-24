package lol.realcat.simpleclient;

import lol.realcat.simpleclient.music.Lyrics;
import lol.realcat.simpleclient.music.NowPlaying;
import lol.realcat.simpleclient.ui.Type;
import lol.realcat.simpleclient.ui.Ui;

/** The current lyric in a pill, with bars that bounce while music plays. */
public final class LyricsHud extends HudModule {
	private static final int HEIGHT = 20;
	public final Setting.Bool any = add(new Setting.Bool("Other players too", false));
	private double wide;
	private long last;

	public LyricsHud() {
		super("lyrics_pill", "Lyrics Pill", "Shows Spotify's lyrics in a pill. Looks them up on lrclib.net by title, artist, album and length", false, 0.5, 0.06);
	}

	private String text(boolean preview) {
		var song = NowPlaying.song();
		if (song == null || preview) return "Your song's lyrics show up here";
		Lyrics.Line line = Lyrics.at(NowPlaying.position() + Modules.LYRICS_OFFSET.get());
		return Type.STRONG.fit(line == null || line.text().isEmpty() ? song.title() + " - " + song.artist() : line.text(), 300);
	}

	@Override
	public boolean hasContent() {
		return NowPlaying.song() != null;
	}

	@Override
	public int width() {
		// Slides to the size of the new line.
		long now = System.nanoTime();
		double want = 36 + Type.STRONG.width(text(net.minecraft.client.Minecraft.getInstance().screen != null)), passed = Math.min(0.1, (now - last) / 1e9);
		last = now;
		wide += wide == 0 ? want : (want - wide) * Math.min(1, passed * 14);
		return (int) Math.round(wide);
	}

	@Override
	public int height() {
		return HEIGHT;
	}

	@Override
	protected void draw(boolean preview) {
		int ink = Colors.of(color.get());
		int w = (int) Math.round(wide);
		if (background.get()) Ui.round(0, 0, w, HEIGHT, HEIGHT / 2.0, 0xD0141019, 0xD0141019);
		double t = System.nanoTime() / 1_000_000 % 1_000_000 / 1000.0;
		boolean moving = preview || NowPlaying.playing();
		for (int i = 0; i < 3; i++) {
			double tall = moving ? 3 + 6 * Math.abs(Math.sin(t * (4.1 + i * 1.3) + i * 2)) : 3;
			Ui.round(10 + i * 4, (HEIGHT - tall) / 2, 2.4, tall, 1.2, Ui.ACCENT, Ui.ROSE);
		}
		Type.STRONG.draw(text(preview), 26, HEIGHT / 2.0, ink);
	}
}
