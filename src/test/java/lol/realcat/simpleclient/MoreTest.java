package lol.realcat.simpleclient;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The parts of the 0.8.0 features that can go wrong without a game running. */
class MoreTest {
	@Test
	void customTextKeepsWhatItDoesntKnow() {
		var known = Map.of("fps", "900", "name", "$1\\x");
		assertEquals("900 FPS {nope} $1\\x {", CustomText.fill("{fps} FPS {nope} {name} {", known::get));
	}

	@Test
	void theLowIsTheSlowestHundredth() {
		float[] times = new float[1000];
		java.util.Arrays.fill(times, 1);
		for (int i = 0; i < 10; i++) times[i * 7] = 20;
		assertEquals(50, Stats.low(times));
		assertEquals(0, Stats.low(new float[0]));
	}

	@Test
	void serverSpeedFollowsTheClock() {
		long second = 1_000_000_000L, now = 100 * second;
		Stats.time(now);
		for (int i = 0; i < 10; i++) Stats.time(now += second);
		assertEquals(20, Stats.tps(now), 0.01);
		for (int i = 0; i < 10; i++) Stats.time(now += 2 * second);
		assertEquals(10, Stats.tps(now), 0.01);
		assertTrue(Stats.tps(now + 10 * second) < 8, "a server that hangs shows as slow");
		Stats.time(now + 60 * second);
		assertEquals(-1, Stats.tps(now + 60 * second));
	}

	@Test
	void wordsAreFoundWhateverTheCaseOrColour() {
		var words = ChatTools.split(" Free Ranks, ,duel ");
		assertEquals(List.of("free ranks", "duel"), words);
		assertTrue(ChatTools.has("get \u00a7cFREE \u00a7lRanks", words));
		assertFalse(ChatTools.has("hello", words));
		assertFalse(ChatTools.has("anything", ChatTools.split(" , ")), "an empty list hides nothing");
	}

	@Test
	void compassPutsThingsWhereTheyAre() {
		assertEquals(0, CompassHud.offset(0, 360), 1e-4);
		assertTrue(CompassHud.offset(10, 350) > 0 && CompassHud.offset(350, 10) < 0);
		assertEquals(CompassHud.offset(20, 0), CompassHud.offset(20, -720), 1e-3);
	}

	@Test
	void warnsOnlyWhenNearlyBroken() {
		assertTrue(Reminders.breaking(226, 250, 10));
		assertFalse(Reminders.breaking(200, 250, 10));
	}

	@Test
	void aBrokenWaypointFileIsKept(@TempDir Path dir) throws Exception {
		Path file = dir.resolve("waypoints.json");
		Files.writeString(file, "{\"mc.example.net\": [{\"name\": \"Base\"");
		Waypoints.load(file);
		assertEquals(Files.readString(file), Files.readString(dir.resolve("waypoints.json.broken")));
	}
}
