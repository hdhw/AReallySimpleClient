package lol.realcat.simpleclient;

import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;

/** Reads chat and titles for kills and finished games, and answers in chat. */
public final class AutoChat {
	/** Slower than any chat limit: vanilla allows one message a second, and the big servers one every three. */
	private static final long GAP_MS = 3200, GAME_MS = 20_000;
	private static final String NAME = "[A-Za-z0-9_]{1,16}";
	private static final Pattern GAME_OVER = Pattern.compile("(?i)(1st (killer|place)\\b.*|winners?\\b ?[:-].*|winning team\\b.*|(the )?(game|match) (over|has ended|is over)[.!]*"
			+ "|(victory|defeat|winner|draw|you win|you lose|game end)[.!]*|(you|your team) (won|lost)( the (game|match|duel))?[.!]*|\\w+ (has )?won the (game|match|duel)\\b[^:]*|match results\\b.*)");

	private static String waiting;
	private static long sendAt, lastSent, lastGame;
	private static String waitingFor;
	private static int next;

	private AutoChat() {}

	/** A line of chat arrived. */
	public static void onChat(String raw) {
		String line = plain(raw), me = Minecraft.getInstance().player.getName();
		Matcher death = death(line);
		if (death != null) {
			String victim = death.group("victim");
			if (death.group("killer").equals(me)) {
				if (Combat.fighting(victim) || Minecraft.getInstance().getNetworkHandler().getOnlinePlayer(victim) != null) Combat.killed(victim);
			}
			// Someone else got the last hit.
			else if (victim.equals(waitingFor)) waiting = waitingFor = null;
		}
		if (gameOver(line, Modules.GG_LINE.get())) gameEnded();
		if (Modules.NAME_PING.enabled() && mentions(line, me)) Minecraft.getInstance().player.playSound("random.orb", 0.6f, 1.4f);
	}

	public static void onTitle(String raw) {
		if (gameOver(plain(raw), "")) gameEnded();
	}

	static String plain(String raw) {
		return raw.replaceAll("\u00a7.", "").strip();
	}

	private static final Pattern DEATH = Pattern.compile("(?!.*(?i:party|guild|kicked|removed|invited|muted|built))[^\\w\\[<:>\u00bb]*(?:\\[[^\\]]*] ?)*(?<victim>" + NAME + ") [^:>\u00bb]*\\bby (?:\\[[^\\]]*] ?)*(?<killer>" + NAME + ")\\b[^:>\u00bb]*");

	/** "Victim was slain by Killer" in any server's wording, but never something a player typed. */
	static Matcher death(String line) {
		Matcher m = DEATH.matcher(line);
		return m.matches() ? m : null;
	}

	static boolean gameOver(String line, String extra) {
		return GAME_OVER.matcher(line).matches() || !extra.isBlank() && line.toLowerCase().contains(extra.strip().toLowerCase());
	}

	/** Someone said your name in chat. */
	static boolean mentions(String line, String me) {
		return line.matches("(?i)[^:>\u00bb]*[:>\u00bb].*\\b" + Pattern.quote(me) + "\\b.*") && !line.matches("[^:>\u00bb]*\\b" + Pattern.quote(me) + "\\b[^:>\u00bb]*[:>\u00bb].*");
	}

	static void onKill(String victim) {
		if (!Modules.KILL_SAY.enabled()) return;
		List<String> lines = Stream.of(Modules.KILL_LINES.get().split("\\|")).map(l -> message(l, victim)).filter(l -> !l.isEmpty()).toList();
		if (lines.isEmpty()) return;
		say(lines.get(Math.floorMod(Modules.KILL_RANDOM.get() ? ThreadLocalRandom.current().nextInt(lines.size()) : next++, lines.size())), Modules.KILL_DELAY.get());
		waitingFor = victim;
	}

	private static void gameEnded() {
		long now = System.currentTimeMillis();
		if (now - lastGame < GAME_MS) return;
		lastGame = now;
		if (Modules.WIN_PARTY.enabled()) lol.realcat.simpleclient.fx.Party.win();
		String line = message(Modules.GG_MESSAGE.get(), "");
		if (!Modules.AUTO_GG.enabled() || line.isEmpty()) return;
		say(line, Modules.GG_DELAY.get());
		waitingFor = null;
	}

	/**
	 * What really gets sent. Profiles can come from other people, so commands are dropped: a pasted one could otherwise make you run /pay.
	 * Only the usual ways to talk to everyone are let through.
	 */
	static String message(String text, String victim) {
		StringBuilder out = new StringBuilder();
		// Servers kick for control characters and the colour sign.
		text.strip().replace("{victim}", victim).chars().filter(c -> c >= 32 && c != 127 && c != '\u00a7').forEach(c -> out.append((char) c));
		String clean = out.toString().strip();
		if (clean.startsWith("/") && !clean.matches("/(ac|all|shout) .+")) return "";
		return clean.substring(0, Math.min(clean.length(), 100));
	}

	/** A message you sent with a key. Goes out at once, but not faster than you could type it. */
	static void quick(String text) {
		String line = message(text, "");
		long now = System.currentTimeMillis();
		if (line.isEmpty() || now - lastSent < 1000) return;
		lastSent = now;
		Minecraft.getInstance().player.sendChat(line);
	}

	/** Only one message waits at a time, so a killing spree never floods chat. */
	private static void say(String line, double seconds) {
		long now = System.currentTimeMillis();
		waiting = line;
		sendAt = Math.max(now + (long) (seconds * 1000) + ThreadLocalRandom.current().nextInt(300), lastSent + GAP_MS);
	}

	static void tick(Minecraft mc) {
		if (waiting == null || System.currentTimeMillis() < sendAt) return;
		lastSent = System.currentTimeMillis();
		mc.player.sendChat(waiting);
		waiting = waitingFor = null;
	}

	/** Forget what was waiting when you change worlds, so it never lands in the wrong lobby. */
	static void reset() {
		waiting = waitingFor = null;
	}

	public static String clock() {
		return String.format("\u00a77[%02d:%02d]\u00a7r ", LocalTime.now().getHour(), LocalTime.now().getMinute());
	}
}
