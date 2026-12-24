package lol.realcat.simpleclient;

import java.time.LocalTime;
import java.util.Locale;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;

/** Fills in the blanks of the Custom Text element. */
final class CustomText {
	private static final Pattern BLANK = Pattern.compile("\\{([a-z]+)}");

	private CustomText() {}

	/** {@code value} returns null for a word it doesn't know, which then stays as it was typed. */
	static String fill(String template, UnaryOperator<String> value) {
		return BLANK.matcher(template).replaceAll(m -> {
			String v = value.apply(m.group(1));
			return Matcher.quoteReplacement(v == null ? m.group() : v);
		});
	}

	static String value(Minecraft mc, String key) {
		return switch (key) {
			case "fps" -> String.valueOf(Minecraft.getCurrentFps());
			case "ping" -> {
				var info = mc.getNetworkHandler().getOnlinePlayer(mc.player.getUuid());
				yield info == null ? "0" : String.valueOf(info.getPing());
			}
			case "cps" -> String.valueOf(Modules.LEFT.cps(System.currentTimeMillis()));
			case "time" -> String.format("%02d:%02d", LocalTime.now().getHour(), LocalTime.now().getMinute());
			case "x" -> String.valueOf((int) Math.floor(mc.player.x));
			case "y" -> String.valueOf((int) Math.floor(mc.player.y));
			case "z" -> String.valueOf((int) Math.floor(mc.player.z));
			case "kills" -> String.valueOf(Combat.kills);
			case "streak" -> String.valueOf(Combat.streak);
			case "tps" -> String.format(Locale.ROOT, "%.1f", Math.max(0, Stats.tps(System.nanoTime())));
			case "server" -> mc.isSingleplayer() || mc.getCurrentServerEntry() == null ? "Singleplayer" : mc.getCurrentServerEntry().ip;
			case "name" -> mc.player.getName();
			default -> null;
		};
	}
}
