package lol.realcat.simpleclient.music;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lol.realcat.simpleclient.SimpleClient;
import lol.realcat.simpleclient.music.NowPlaying.Song;

/** Timed lyrics from lrclib.net, a free public database. It gets the song's title, artist, album and length, and nothing else. Kept in memory only. */
public final class Lyrics {
	/** One line, shown from {@code at} until {@code until}, in seconds. The text is empty during instrumental parts. */
	public record Line(double at, double until, String text) {}

	private static final Pattern STAMP = Pattern.compile("\\[(\\d{1,3}):(\\d{1,2}(?:[.:]\\d{1,3})?)]");
	private static final int MAX_BYTES = 1 << 20;
	private static final Map<Song, List<Line>> KNOWN = new LinkedHashMap<>() {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Song, List<Line>> eldest) {
			return size() > 40;
		}
	};
	private static HttpClient http;
	private static Song song;
	private static long askAt;
	private static int tries;
	private static volatile List<Line> lines = List.of();

	private Lyrics() {}

	/** Call every tick while lyrics are on. */
	public static void tick() {
		Song now = NowPlaying.song();
		long time = System.currentTimeMillis();
		if (now == null) return;
		if (!now.equals(song)) {
			song = now;
			lines = KNOWN.getOrDefault(now, List.of());
			// Wait a moment, so skipping through songs doesn't ask about every one.
			askAt = KNOWN.containsKey(now) ? Long.MAX_VALUE : time + 1200;
			tries = 0;
		}
		if (time < askAt || now.artist().isEmpty()) return;
		askAt = ++tries < 4 ? time + 30_000 : Long.MAX_VALUE;
		Thread.ofVirtual().start(() -> {
			try {
				List<Line> found = find(now);
				net.minecraft.client.Minecraft.getInstance().executeTask((Runnable) () -> {
					KNOWN.put(now, found);
					if (!now.equals(song)) return;
					lines = found;
					askAt = Long.MAX_VALUE;
				});
			} catch (IOException | RuntimeException e) {
				SimpleClient.LOGGER.warn("Couldn't get lyrics: {}", e.toString());
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		});
	}

	/** Whether the current song has timed lyrics. */
	public static boolean known() {
		return !lines.isEmpty();
	}

	/** The line being sung, or null before the first one and after the last. */
	public static Line at(double seconds) {
		List<Line> all = lines;
		int low = 0, high = all.size() - 1;
		while (low < high) {
			int mid = low + high + 1 >>> 1;
			if (all.get(mid).at <= seconds) low = mid;
			else high = mid - 1;
		}
		if (all.isEmpty() || all.get(low).at > seconds || all.get(low).until < seconds) return null;
		return all.get(low);
	}

	/** Reads the usual "[01:23.45] words" format. A line can have several times. */
	static List<Line> parse(String text) {
		List<Line> starts = new ArrayList<>();
		for (String row : text.split("\\R")) {
			Matcher m = STAMP.matcher(row);
			List<Double> times = new ArrayList<>();
			int end = 0;
			while (m.find() && m.start() == end) {
				times.add(Integer.parseInt(m.group(1)) * 60 + Double.parseDouble(m.group(2).replace(':', '.')));
				end = m.end();
			}
			for (double t : times) starts.add(new Line(t, 0, NowPlaying.clean(row.substring(end))));
		}
		starts.sort(java.util.Comparator.comparingDouble(Line::at));
		List<Line> done = new ArrayList<>();
		for (int i = 0; i < starts.size(); i++) {
			Line l = starts.get(i);
			done.add(new Line(l.at, i + 1 < starts.size() ? starts.get(i + 1).at : l.at + 6, l.text));
		}
		return List.copyOf(done);
	}

	private static List<Line> find(Song s) throws IOException, InterruptedException {
		String exact = ask("get", "track_name", s.title(), "artist_name", s.artist(), "album_name", s.album(), "duration", String.valueOf(Math.round(s.length())));
		if (exact != null) {
			String timed = timed(new JsonParser().parse(exact));
			if (timed != null) return parse(timed);
		}
		// Other releases of a song are listed under a slightly different name.
		String title = s.title().replaceAll("(?i)\\s*[(\\[][^)\\]]*(feat|with|remaster|version|edit|live)[^)\\]]*[)\\]]|\\s+-\\s+.*(remaster|version|edit|live).*$", "");
		String all = ask("search", "track_name", title, "artist_name", s.artist().split(",|;| & ")[0]);
		if (all == null || !(new JsonParser().parse(all) instanceof JsonArray list)) return List.of();
		String best = null;
		double off = 4;
		for (JsonElement e : list) {
			String timed = timed(e);
			if (timed == null || !(e instanceof JsonObject o) || o.get("duration") == null || o.get("duration").isJsonNull()) continue;
			double d = Math.abs(o.get("duration").getAsDouble() - s.length());
			if (d >= off) continue;
			off = d;
			best = timed;
		}
		return best == null ? List.of() : parse(best);
	}

	private static String timed(JsonElement e) {
		return e instanceof JsonObject o && o.get("syncedLyrics") != null && !o.get("syncedLyrics").isJsonNull() ? o.get("syncedLyrics").getAsString() : null;
	}

	/** Returns null when there is no such song. */
	private static String ask(String what, String... query) throws IOException, InterruptedException {
		StringBuilder url = new StringBuilder("https://lrclib.net/api/").append(what);
		for (int i = 0; i < query.length; i += 2) url.append(i == 0 ? '?' : '&').append(query[i]).append('=').append(URLEncoder.encode(query[i + 1], StandardCharsets.UTF_8));
		if (http == null) http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
		var request = HttpRequest.newBuilder(URI.create(url.toString())).timeout(Duration.ofSeconds(15)).header("User-Agent", "AReallySimpleClient Minecraft client").build();
		var answer = http.send(request, HttpResponse.BodyHandlers.ofInputStream());
		try (var body = answer.body()) {
			if (answer.statusCode() == 404) return null;
			if (answer.statusCode() != 200) throw new IOException("lrclib.net answered " + answer.statusCode());
			byte[] bytes = body.readNBytes(MAX_BYTES);
			if (bytes.length == MAX_BYTES) throw new IOException("the answer was too long");
			return new String(bytes, StandardCharsets.UTF_8);
		}
	}
}
