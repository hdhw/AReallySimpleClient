package lol.realcat.simpleclient.fx;

import java.util.ArrayList;
import java.util.List;
import lol.realcat.simpleclient.Colors;
import lol.realcat.simpleclient.Modules;
import lol.realcat.simpleclient.music.Lyrics;
import lol.realcat.simpleclient.music.NowPlaying;
import lol.realcat.simpleclient.ui.Type;
import lol.realcat.simpleclient.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;

/** Lyrics as big letters in the air. Each line appears where you are looking and stays there, lights up as it is sung, and then drifts off. */
final class AirLyrics {
	/** {@code yaw} and {@code pitch} are the direction from your head to the line. */
	private record Placed(Lyrics.Line line, List<String> rows, float yaw, float pitch, float roll, long born) {}

	private static final double DISTANCE = 4.6, LEAVE = 1.6;
	private static final List<Placed> PLACED = new ArrayList<>();
	private static int count;

	private AirLyrics() {}

	static void render(Minecraft mc, float t) {
		var song = NowPlaying.song();
		if (song == null) {
			PLACED.clear();
			return;
		}
		double at = NowPlaying.position() + Modules.LYRICS_OFFSET.get();
		Lyrics.Line line = Lyrics.at(at);
		if (line == null || line.text().isEmpty()) {
			// Between lines, say what's playing instead.
			boolean intro = Modules.LYRICS_TITLE.get() && NowPlaying.playing() && (!Lyrics.known() || line == null && at < 30 || line != null && line.until() - line.at() > 6);
			line = intro ? new Lyrics.Line(line == null ? 0 : line.at(), line == null ? Math.max(song.length(), at + 1) : line.until(), "\u266a " + song.title() + (song.artist().isEmpty() ? "" : " by " + song.artist())) : null;
		}
		if (line != null && !NowPlaying.playing()) line = null;
		boolean overhead = Modules.LYRICS_PLACE.get().equals("Above your head");
		if (line != null && (PLACED.isEmpty() || !same(PLACED.getLast().line, line))) {
			int side = count++ % 2 == 0 ? 1 : -1;
			PLACED.add(new Placed(line, rows(line.text()), WorldFx.yaw + side * 13, Math.clamp(WorldFx.pitch, -50f, 40f) - 9 - count % 3 * 3, side * (2 + count % 3), System.nanoTime()));
			if (PLACED.size() > 4) PLACED.removeFirst();
		}
		boolean through = Modules.LYRICS_THROUGH.get();
		if (through) GlStateManager.disableDepthTest();
		double size = Modules.LYRICS_SIZE.get() / 100 * 0.0115;
		Lyrics.Line now = line;
		PLACED.removeIf(p -> {
			double age = (System.nanoTime() - p.born) / 1e9, gone = now != null && same(p.line, now) ? 0 : leaving(p, at);
			if (gone >= 1) return true;
			GlStateManager.pushMatrix();
			var me = mc.player;
			if (overhead) {
				WorldFx.billboard(me.prevX + (me.x - me.prevX) * t, me.prevY + (me.y - me.prevY) * t + 2.75 + p.rows.size() * 0.12 + gone * 0.7, me.prevZ + (me.z - me.prevZ) * t, size);
			} else {
				double y = Math.toRadians(p.yaw), up = Math.toRadians(p.pitch), d = DISTANCE + gone * 1.5;
				GlStateManager.translated(-Math.sin(y) * Math.cos(up) * d, me.getEyeHeight() - Math.sin(up) * d + gone * 0.5, Math.cos(y) * Math.cos(up) * d);
				WorldFx.face(p.yaw, p.pitch, size);
				GlStateManager.rotatef(p.roll, 0, 0, 1);
			}
			draw(p, at, age, 1 - gone);
			GlStateManager.popMatrix();
			return false;
		});
		if (through) GlStateManager.enableDepthTest();
	}

	/** Splits a line into rows of about the same width, so no word ends up alone. */
	private static List<String> rows(String text) {
		List<String> best = Type.LYRIC.wrap(text, 380, 3);
		for (int room = 370; room > 60; room -= 10) {
			List<String> tighter = Type.LYRIC.wrap(text, room, 3);
			if (tighter.size() > best.size() || !String.join(" ", tighter).equals(text)) break;
			best = tighter;
		}
		return best;
	}

	private static boolean same(Lyrics.Line a, Lyrics.Line b) {
		return a.at() == b.at() && a.text().equals(b.text());
	}

	/** How far a finished line has drifted off, from 0 to 1. Lines also leave when the song is paused or skipped. */
	private static double leaving(Placed p, double at) {
		return at < p.line.until() - 0.5 || at > p.line.until() + LEAVE + 1 ? 1 : Math.clamp((at - p.line.until()) / LEAVE, 0.0, 1.0);
	}

	private static void draw(Placed p, double at, double age, double seen) {
		int light = Colors.of(Modules.LYRICS_COLOR.get()), n = p.line.text().length(), before = 0;
		// Lines are usually sung a bit faster than the time until the next one.
		double sung = Math.clamp((at - p.line.at()) / Math.max(0.4, Math.min(p.line.until() - p.line.at(), n * 0.14 + 0.6) * 0.88), 0.0, 1.0) * n;
		for (int r = 0; r < p.rows.size(); r++) {
			String row = p.rows.get(r);
			int skipped = before;
			double x = -Type.LYRIC.width(row) / 2, middle = (r - (p.rows.size() - 1) / 2.0) * 34;
			Type.Letter shadow = letter(age, seen, skipped, i -> 0x90000000), front = letter(age, seen, skipped, i -> Ui.mix(0x9CFFFFFF, light, (float) Math.clamp(sung - i, 0.0, 1.0)));
			Type.LYRIC.letters(row, x + 1.6, middle + 1.8, shadow);
			Type.LYRIC.letters(row, x, middle, front);
			before += row.length() + 1;
		}
	}

	/** Letters pop up one after another and keep bobbing a little. */
	private static Type.Letter letter(double age, double seen, int skipped, java.util.function.IntUnaryOperator color) {
		return (i, move) -> {
			int k = skipped + i;
			double in = Math.clamp((age - k * 0.022) / 0.28, 0.0, 1.0), ease = 1 - Math.pow(1 - in, 3);
			move[0] = (1 - ease) * 16 + Math.sin(age * 2.2 + k * 0.35) * 1.3;
			int c = color.applyAsInt(k);
			return (int) ((c >>> 24) * ease * seen) << 24 | c & 0xFFFFFF;
		};
	}
}
