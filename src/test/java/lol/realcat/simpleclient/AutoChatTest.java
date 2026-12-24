package lol.realcat.simpleclient;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AutoChatTest {
	private static String kill(String line) {
		var m = AutoChat.death(AutoChat.plain(line));
		return m == null ? null : m.group("victim") + ">" + m.group("killer");
	}

	@Test
	void readsKillsInDifferentWordings() {
		assertEquals("Bob>Me", kill("Bob was slain by Me"));
		assertEquals("Bob>Me", kill("\u00a7cBob \u00a77was killed by \u00a7aMe\u00a77. \u00a7b\u00a7lFINAL KILL!"));
		assertEquals("Bob>Me", kill("[MVP+] Bob was thrown into the void by [VIP] Me."));
		assertEquals("Me>Bob", kill("Me was shot by Bob using Bow"));
	}

	@ParameterizedTest
	@ValueSource(strings = {"<Bob> I was slain by Me", "[VIP] Bob: lol killed by Me", "Bob was kicked from the party by Me", "Bob fell from a high place", "Bob \u00bb destroyed by Me"})
	void ignoresEverythingElse(String line) {
		assertNull(kill(line));
	}

	@ParameterizedTest
	@ValueSource(strings = {"      1st Killer - [MVP+] Bob - 12", "Winner: Bob", "Winners - Bob, Fred", "VICTORY!", "\u00a7c\u00a7lGAME OVER!", "Bob won the duel!", "You won the match!", "Match Results (click name to view)"})
	void noticesTheEndOfAGame(String line) {
		assertTrue(AutoChat.gameOver(AutoChat.plain(line), ""));
	}

	@ParameterizedTest
	@ValueSource(strings = {"<Bob> Winner: me", "[VIP] Bob: game over", "You won 50 coins", "Bob: gg", "The game starts in 5 seconds", "YOU DIED!"})
	void doesNotSayGgTooEarly(String line) {
		assertFalse(AutoChat.gameOver(AutoChat.plain(line), ""));
	}

	@Test
	void usesYourOwnEndLine() {
		assertTrue(AutoChat.gameOver("The arena is closing", "arena is closing"));
	}

	@Test
	void pastedProfilesCannotRunCommands() {
		assertEquals("", AutoChat.message("/pay Thief 1000", "Bob"));
		assertEquals("", AutoChat.message("  \u00a7a/op Thief", "Bob".replace("B", "B")).startsWith("/") ? "command" : "");
		assertEquals("/ac gg", AutoChat.message("/ac gg", ""));
		assertEquals("gg Bob", AutoChat.message(" gg {victim}\n", "Bob"));
		assertEquals(100, AutoChat.message("a".repeat(150), "").length());
	}

	@Test
	void pingsOnlyWhenSomeoneElseSaysYourName() {
		assertTrue(AutoChat.mentions("<Bob> hi me!", "Me"));
		assertFalse(AutoChat.mentions("<Me> hi me", "Me"));
		assertFalse(AutoChat.mentions("Bob was slain by Me", "Me"));
	}
}
