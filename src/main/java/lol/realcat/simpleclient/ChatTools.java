package lol.realcat.simpleclient;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ChatMessage;

/** Hiding, highlighting and copying chat, friends, and the shortcuts for what you type. */
public final class ChatTools {
	/** A setting with words split by commas. It is read for every name in the player list, so it's only split when it changes. */
	static final class Words {
		private final Setting.Text setting;
		private String raw = "";
		private List<String> list = List.of();

		Words(Setting.Text setting) {
			this.setting = setting;
		}

		List<String> get() {
			if (!raw.equals(setting.get())) {
				raw = setting.get();
				list = split(raw);
			}
			return list;
		}
	}

	private static final Words HIDE = new Words(Modules.HIDE_LIST), LIGHT = new Words(Modules.HIGHLIGHT_LIST), FRIENDS = new Words(Modules.FRIEND_LIST);
	private static final Map<String, String> FACES = Map.of(":shrug:", "\u00af\\_(\u30c4)_/\u00af", ":flip:", "(\u256f\u00b0\u25a1\u00b0)\u256f\ufe35 \u253b\u2501\u253b", ":unflip:", "\u252c\u2500\u252c \u30ce( \u309c-\u309c\u30ce)",
			":heart:", "\u2764", ":star:", "\u2605", ":cat:", "(=^\u30fb\u03c9\u30fb^=)", ":lenny:", "( \u0361\u00b0 \u035c\u0296 \u0361\u00b0)", ":skull:", "\u2620", ":check:", "\u2714", ":music:", "\u266b");
	private static final Pattern FACE = Pattern.compile(":[a-z]+:");
	/** The line under the mouse when chat was last asked what is there. */
	public static ChatMessage pointed;

	private ChatTools() {}

	static List<String> split(String words) {
		return Arrays.stream(words.toLowerCase(Locale.ROOT).split(",")).map(String::strip).filter(w -> !w.isEmpty()).toList();
	}

	static boolean has(String line, List<String> words) {
		if (words.isEmpty()) return false;
		String low = AutoChat.plain(line).toLowerCase(Locale.ROOT);
		return words.stream().anyMatch(low::contains);
	}

	public static boolean hidden(String line) {
		return Modules.HIDE_WORDS.enabled() && has(line, HIDE.get());
	}

	/** Whether a message has one of your words in it. Plays the sound that goes with it. */
	public static boolean highlighted(String line) {
		if (!Modules.HIGHLIGHT.enabled() || !has(line, LIGHT.get())) return false;
		if (Modules.HIGHLIGHT_SOUND.get()) Minecraft.getInstance().player.playSound("random.orb", 0.5f, 1.2f);
		return true;
	}

	public static boolean friend(String name) {
		return Modules.FRIENDS.enabled() && name != null && FRIENDS.get().contains(name.toLowerCase(Locale.ROOT));
	}

	/** Swaps :shrug: and friends for the real thing in what you send. */
	public static String faces(String message) {
		if (!Modules.CHAT_FACES.enabled() || message.indexOf(':') < 0) return message;
		String out = FACE.matcher(message).replaceAll(m -> java.util.regex.Matcher.quoteReplacement(FACES.getOrDefault(m.group(), m.group())));
		// The server kicks for anything longer.
		return out.length() > 100 ? message : out;
	}

	/** Everything your name appears in, with the other name instead. */
	public static String nick(String text) {
		if (text == null || !Modules.NICK_HIDER.enabled()) return text;
		var session = Minecraft.getInstance().getSession();
		return session == null || !text.contains(session.getUsername()) ? text : text.replace(session.getUsername(), Modules.NICK_NAME.get());
	}

	/** The whole message a line of chat belongs to, without colours. A long one is spread over several lines. */
	public static String whole(ChatMessage line, List<ChatMessage> messages) {
		String part = AutoChat.plain(line.getText().getString());
		for (ChatMessage m : messages) {
			if (m.getTimeOfCreation() != line.getTimeOfCreation() || m.getId() != line.getId()) continue;
			String all = AutoChat.plain(m.getText().getString());
			if (all.contains(part)) return all;
		}
		return part;
	}
}
