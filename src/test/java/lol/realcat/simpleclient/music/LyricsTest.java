package lol.realcat.simpleclient.music;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class LyricsTest {
	@Test
	void readsTimedLines() {
		var lines = Lyrics.parse("[ar:The Testers]\n[00:12.50] a cat sat down\n[01:02.3]\nno time here\n[00:15.00][00:40.00] on my keyboard\n");
		assertEquals(4, lines.size());
		assertEquals(new Lyrics.Line(12.5, 15, "a cat sat down"), lines.get(0));
		assertEquals(new Lyrics.Line(15, 40, "on my keyboard"), lines.get(1));
		assertEquals(new Lyrics.Line(40, 62.3, "on my keyboard"), lines.get(2));
		assertEquals("", lines.get(3).text());
	}

	@Test
	void survivesNonsense() {
		assertTrue(Lyrics.parse("").isEmpty());
		assertTrue(Lyrics.parse("[xx:yy] hi\n[1:] hi\n[]").isEmpty());
	}

	@Test
	void cleansNamesFromOtherPrograms() {
		assertEquals("abc", NowPlaying.clean(" a\u0007b\u00a7c "));
		assertEquals(160, NowPlaying.clean("x".repeat(500)).length());
	}
}
