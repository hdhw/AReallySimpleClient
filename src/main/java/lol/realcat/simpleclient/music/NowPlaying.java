package lol.realcat.simpleclient.music;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import lol.realcat.simpleclient.SimpleClient;

/** Asks Windows which song is playing and where it is. Works with Spotify's desktop app without signing in anywhere. */
public final class NowPlaying {
	public record Song(String title, String artist, String album, double length) {}

	/** {@code at} is the position in seconds at the moment {@code when}. */
	private record State(Song song, double at, long when, boolean playing) {}

	/** Prints one line per player and then a dot, and stops by itself when the game is gone. It has no double quotes because it is passed as one argument. */
	private static final String SCRIPT = """
			$ErrorActionPreference = 'Stop'
			[Console]::OutputEncoding = New-Object System.Text.UTF8Encoding $false
			Add-Type -AssemblyName System.Runtime.WindowsRuntime
			$as = ([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object { $_.Name -eq 'AsTask' -and $_.IsGenericMethod -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1' })[0]
			function Wait-Op($op, $type) { $t = $as.MakeGenericMethod($type).Invoke($null, @($op)); $null = $t.Wait(3000); $t.Result }
			$manager = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager, Windows.Media.Control, ContentType = WindowsRuntime]
			$props = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties, Windows.Media.Control, ContentType = WindowsRuntime]
			$m = Wait-Op ($manager::RequestAsync()) $manager
			$inv = [Globalization.CultureInfo]::InvariantCulture
			while (Get-Process -Id PARENT -ErrorAction SilentlyContinue) {
				try {
					foreach ($s in $m.GetSessions()) {
						$p = Wait-Op ($s.TryGetMediaPropertiesAsync()) $props
						$t = $s.GetTimelineProperties()
						$on = $s.GetPlaybackInfo().PlaybackStatus -eq 'Playing'
						$at = $t.Position.TotalSeconds
						$age = ([DateTimeOffset]::Now - $t.LastUpdatedTime).TotalSeconds
						if ($on -and $age -gt 0 -and $age -lt 7200) { $at += $age }
						$f = @($s.SourceAppUserModelId, $on, $at.ToString($inv), $t.EndTime.TotalSeconds.ToString($inv), $p.Title, $p.Artist, $p.AlbumTitle)
						[Console]::WriteLine((($f | ForEach-Object { ([string]$_) -replace '[\\t\\r\\n]', ' ' }) -join [char]9))
					}
				} catch { }
				[Console]::WriteLine('.')
				Start-Sleep -Milliseconds 700
			}
			""";

	private static volatile State state;
	private static volatile boolean anyPlayer;
	private static Process helper;
	private static long retry;

	private NowPlaying() {}

	/** Call every tick. Starts the helper while something needs it and stops it when nothing does. */
	public static void want(boolean on, boolean any) {
		anyPlayer = any;
		if (!on) {
			if (helper != null) helper.destroy();
			helper = null;
			state = null;
			return;
		}
		long now = System.currentTimeMillis();
		if (helper != null && helper.isAlive() || now < retry) return;
		retry = now + 15_000;
		if (!System.getProperty("os.name").startsWith("Windows")) return;
		try {
			helper = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-Command", SCRIPT.replace("PARENT", String.valueOf(ProcessHandle.current().pid())))
					.redirectError(ProcessBuilder.Redirect.DISCARD).start();
			helper.getOutputStream().close();
			Process mine = helper;
			Thread.ofPlatform().daemon().name("Song reader").start(() -> read(mine));
		} catch (IOException e) {
			SimpleClient.LOGGER.warn("Couldn't ask Windows what's playing", e);
		}
	}

	private static void read(Process from) {
		try (var in = new BufferedReader(new InputStreamReader(from.getInputStream(), StandardCharsets.UTF_8))) {
			State best = null;
			boolean spotify = false;
			for (String line; (line = in.readLine()) != null; ) {
				if (line.equals(".")) {
					if (helper == from) state = steady(state, best);
					best = null;
					spotify = false;
					continue;
				}
				String[] f = line.split("\t", -1);
				boolean isSpotify = f[0].toLowerCase().contains("spotify");
				if (f.length != 7 || f[4].isBlank() || spotify || !isSpotify && (!anyPlayer || best != null && best.playing)) continue;
				spotify = isSpotify;
				best = new State(new Song(clean(f[4]), clean(f[5]), clean(f[6]), Double.parseDouble(f[3])), Double.parseDouble(f[2]), System.nanoTime(), f[1].equals("True"));
			}
		} catch (IOException | NumberFormatException e) {
			SimpleClient.LOGGER.warn("Lost track of the song, trying again soon", e);
			from.destroy();
		}
	}

	/** Players report their position a little unevenly. Small differences are ignored so the lyrics don't jitter. */
	private static State steady(State old, State now) {
		if (old == null || now == null || !old.song.equals(now.song) || !old.playing || !now.playing) return now;
		return Math.abs(position(old) - now.at) < 0.35 ? old : now;
	}

	/** Song names come from other programs, so they lose anything that could format or break text. */
	static String clean(String s) {
		String plain = s.replaceAll("[\\p{Cntrl}\u00a7]", "").strip();
		return plain.length() > 160 ? plain.substring(0, 160) : plain;
	}

	/** The current song, or null when nothing is known. */
	public static Song song() {
		State s = state;
		return s == null ? null : s.song;
	}

	public static boolean playing() {
		State s = state;
		return s != null && s.playing;
	}

	/** Seconds into the song. */
	public static double position() {
		State s = state;
		return s == null ? 0 : position(s);
	}

	private static double position(State s) {
		return s.playing ? s.at + (System.nanoTime() - s.when) / 1e9 : s.at;
	}
}
