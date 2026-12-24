package lol.realcat.simpleclient;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lol.realcat.simpleclient.Module.Category;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.lwjgl.input.Keyboard;

/** Every feature in the mod menu. To add one, add a line here and read it where it applies. */
public final class Modules {
	public static final List<Module> ALL = new ArrayList<>();
	public static final List<HudModule> HUD = new ArrayList<>();

	static final ClickCounter LEFT = new ClickCounter(), RIGHT = new ClickCounter();
	private static final long STARTED = System.currentTimeMillis();
	private static long watchSeen, watchStarted;
	private static final String[] FACING = {"South", "South West", "West", "North West", "North", "North East", "East", "South East"};
	private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");

	static {
		hud("fps", "FPS", "Shows your frames per second", true, 0.01, 0.01, "1000 FPS", mc -> List.of(Minecraft.getCurrentFps() + " FPS"));
		hud("cps", "CPS", "Shows left and right clicks per second", true, 0.01, 0.07, "12 | 4 CPS", mc -> {
			long now = System.currentTimeMillis();
			return List.of(LEFT.cps(now) + " | " + RIGHT.cps(now) + " CPS");
		});
		hud("ping", "Ping", "Shows your ping on servers", true, 0.01, 0.13, "24 ms", mc -> {
			var info = mc.isSingleplayer() ? null : mc.getNetworkHandler().getOnlinePlayer(mc.player.getUuid());
			return info == null ? List.of() : List.of(info.getPing() + " ms");
		});
		hud("reach", "Reach Display", "Shows how far away your last hit was", true, 0.5, 0.62, "2.94 blocks", mc -> Combat.reachText());
		hud("combo", "Combo Counter", "Counts hits you land without being hit back", true, 0.5, 0.68, "5 combo", mc -> Combat.comboText());
		hud("coords", "Coordinates", "Shows where you are", false, 0.01, 0.19, List.of("X 120", "Y 64", "Z -340"), mc -> List.of(
				"X " + (int) Math.floor(mc.player.x), "Y " + (int) Math.floor(mc.player.y), "Z " + (int) Math.floor(mc.player.z)));
		hud("potions", "Potion Effects", "Lists active effects and time left", true, 0.99, 0.3, List.of("Speed II 1:30", "Strength 0:25"), Modules::potions);
		hud("clock", "Clock", "Shows the time", false, 0.99, 0.01, "18:42", mc -> List.of(LocalTime.now().format(CLOCK)));
		hud("speed", "Speed", "Shows how fast you move", false, 0.01, 0.3, "5.61 blocks/s", mc -> List.of(
				String.format(Locale.ROOT, "%.2f blocks/s", Math.hypot(mc.player.x - mc.player.prevX, mc.player.z - mc.player.prevZ) * 20)));
		hud("direction", "Direction", "Shows which way you face", false, 0.5, 0.01, "North West", mc -> List.of(FACING[Math.floorMod(Math.round(mc.player.yaw / 45), 8)]));
		hud("server", "Server Address", "Shows the server you're on", false, 0.99, 0.07, "mc.example.net", mc ->
				mc.isSingleplayer() || mc.getCurrentServerEntry() == null ? List.of() : List.of(mc.getCurrentServerEntry().ip));
		hud("playtime", "Play Time", "Shows how long the game has been open", false, 0.99, 0.13, "1:24:05", mc -> {
			long s = (System.currentTimeMillis() - STARTED) / 1000;
			return List.of(String.format("%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60));
		});
		hud("memory", "Memory", "Shows how much memory the game uses", false, 0.99, 0.19, "38% memory", mc -> {
			Runtime r = Runtime.getRuntime();
			return List.of((r.totalMemory() - r.freeMemory()) * 100 / r.maxMemory() + "% memory");
		});
		hud("healing", "Healing Counter", "Counts your health potions, golden apples and soups", false, 0.99, 0.5, List.of("12 potions", "3 gapples"), Modules::healing);
		hud("held", "Held Item", "Counts what you hold, across your whole inventory", false, 0.78, 0.98, "128 Wool", mc -> {
			ItemStack held = mc.player.inventory.getSelectedItem();
			if (held == null) return List.of();
			int total = 0;
			for (ItemStack s : mc.player.inventory.items) if (s != null && s.matchesItem(held)) total += s.size;
			return List.of(total + " " + held.getHoverName());
		});
		hud("saturation", "Saturation", "Shows how long your food lasts before the bar drops", false, 0.99, 0.75, "12.8 saturation", mc ->
				List.of(String.format(Locale.ROOT, "%.1f saturation", mc.player.getHungerManager().getSaturationLevel())));
		hud("session", "Session Stats", "Counts your kills, streak and deaths since you started the game", false, 0.99, 0.62, List.of("7 kills", "4 streak", "2 deaths"), mc ->
				List.of(Combat.kills + " kills", Combat.streak + " streak", Combat.deaths + " deaths"));
		hud("stopwatch", "Stopwatch", "Counts up from when you turn it on. Give it a key to start and stop it", false, 0.5, 0.07, "1:24.5", mc -> {
			long now = System.currentTimeMillis();
			// It isn't asked for a time while it is off, so a gap means it was just turned on.
			if (now - watchSeen > 1000) watchStarted = now;
			watchSeen = now;
			long t = now - watchStarted;
			return List.of(String.format("%d:%02d.%d", t / 60000, t / 1000 % 60, t / 100 % 10));
		});
		hud("day", "Day Counter", "Shows how many days old the world is", false, 0.99, 0.25, "Day 12", mc -> List.of("Day " + mc.world.getTimeOfDay() / 24000));
		hud("biome", "Biome", "Shows the biome you're in", false, 0.01, 0.36, "Taiga", mc -> List.of(mc.world.getBiome(new net.minecraft.util.math.BlockPos(mc.player)).name));
	}

	public static final KeystrokesHud KEYSTROKES = hud(new KeystrokesHud());
	public static final ArmorHud ARMOR = hud(new ArmorHud());
	public static final LyricsHud LYRICS_PILL = hud(new LyricsHud());

	public static final Module TOGGLE_SPRINT = module("toggle_sprint", "Toggle Sprint", "Always sprints when you move forward", Category.PVP, true);
	public static final Module TOGGLE_SNEAK = module("toggle_sneak", "Toggle Sneak", "Tap sneak once to stay crouched, again to stand", Category.PVP, false);
	public static final Module HIT_DELAY = module("hit_delay", "Hit Delay Fix", "Removes the half-second click lockout after a miss. Some servers may not allow it", Category.PVP, false);
	public static final Module BLOCK_HIT = module("block_hit", "1.7 Block Hitting", "Shows your sword swing while you block. Looks only", Category.PVP, true);
	public static final Module HURT_CAMERA = module("hurt_cam", "Hurt Camera", "Controls how much the screen tilts when you're hit", Category.PVP, true);
	public static final Setting.Num HURT_STRENGTH = HURT_CAMERA.add(new Setting.Num("Strength %", 30, 0, 100, 5));

	public static final Module CROSSHAIR = module("crosshair", "Custom Crosshair", "Replaces the crosshair with your own", Category.PVP, false);
	public static final Setting.Num CROSS_SIZE = CROSSHAIR.add(new Setting.Num("Length", 4, 0, 12, 1));
	public static final Setting.Num CROSS_GAP = CROSSHAIR.add(new Setting.Num("Gap", 2, 0, 8, 1));
	public static final Setting.Num CROSS_WIDTH = CROSSHAIR.add(new Setting.Num("Thickness", 1, 1, 4, 1));
	public static final Setting.Bool CROSS_DOT = CROSSHAIR.add(new Setting.Bool("Center dot", false));
	public static final Setting.Bool CROSS_OUTLINE = CROSSHAIR.add(new Setting.Bool("Outline", true));
	public static final Setting.Choice CROSS_COLOR = CROSSHAIR.add(new Setting.Choice("Color", Colors.NAMES));

	public static final Module HIT_MARKER = module("hit_marker", "Hit Marker", "Flashes a mark on your crosshair when you hit something", Category.PVP, false);
	public static final Setting.Choice MARK_COLOR = HIT_MARKER.add(new Setting.Choice("Color", Colors.NAMES));
	public static final Module HIT_COLOR = module("hit_color", "Hit Color", "Changes the red flash on things that get hurt", Category.PVP, false);
	public static final Setting.Choice HURT_TINT = HIT_COLOR.add(new Setting.Choice("Color", Colors.NAMES));
	public static final Setting.Num HURT_TINT_STRENGTH = HIT_COLOR.add(new Setting.Num("Strength %", 45, 10, 100, 5));
	public static final Module HIT_PARTICLES = module("hit_particles", "Hit Particles", "Adds particles to every hit", Category.PVP, false);
	public static final Setting.Choice PARTICLE_KIND = HIT_PARTICLES.add(new Setting.Choice("Kind", "Crits", "Magic", "Hearts", "Flames"));
	public static final Setting.Num PARTICLE_AMOUNT = HIT_PARTICLES.add(new Setting.Num("Amount", 1, 1, 5, 1));
	public static final Module KILL_EFFECT = module("kill_effect", "Kill Effect", "Celebrates your kills. Only you see it", Category.PVP, true);
	public static final Setting.Choice KILL_KIND = KILL_EFFECT.add(new Setting.Choice("Effect", "Lightning", "Sparks", "Hearts", "Flames"));
	public static final Module HIT_SOUND = module("hit_sound", "Hit Sound", "Plays a sound when you hit something", Category.PVP, false);
	public static final Setting.Choice SOUND_KIND = HIT_SOUND.add(new Setting.Choice("Sound", "Ding", "Pop", "Meow", "Pling", "Anvil"));
	public static final Setting.Num SOUND_VOLUME = HIT_SOUND.add(new Setting.Num("Volume %", 60, 10, 100, 10));
	public static final Setting.Num SOUND_PITCH = HIT_SOUND.add(new Setting.Num("Pitch", 1, 0.5, 2, 0.1));
	public static final Module CLICK_PULSE = module("click_pulse", "Click Pulse", "Sends a ring out of your crosshair when you click", Category.PVP, false);
	public static final Setting.Num PULSE_SIZE = CLICK_PULSE.add(new Setting.Num("Size", 14, 6, 40, 2));
	public static final Setting.Choice PULSE_COLOR = CLICK_PULSE.add(new Setting.Choice("Color", Colors.NAMES));
	public static final Module LOW_FIRE = module("low_fire", "Low Fire", "Moves the fire on your screen down so you can see", Category.PVP, true);
	public static final Setting.Num FIRE_DROP = LOW_FIRE.add(new Setting.Num("Lower by %", 50, 10, 100, 10));

	public static final Module HITBOXES = module("hitboxes", "Hitboxes", "Shows the boxes you can hit, like F3+B but in your color. Walls still hide them", Category.PVP, false);
	public static final Setting.Choice HITBOX_COLOR = HITBOXES.add(new Setting.Choice("Color", Colors.NAMES));
	public static final Module STEADY_FOV = module("steady_fov", "Steady FOV", "Your view stops zooming when you sprint, get speed or draw a bow", Category.PVP, false);

	public static final Module KILL_SAY = module("kill_say", "Kill Say", "Says something in chat when you kill a player. Some servers mute for it", Category.CHAT, false);
	public static final Setting.Text KILL_LINES = KILL_SAY.add(new Setting.Text("Messages, split with |", "gg {victim} | good fight {victim} | {victim} got scratched :3 | sent {victim} to the litter box"));
	public static final Setting.Bool KILL_RANDOM = KILL_SAY.add(new Setting.Bool("Random order", true));
	public static final Setting.Num KILL_DELAY = KILL_SAY.add(new Setting.Num("Wait (seconds)", 1, 0.5, 5, 0.5));
	public static final Setting.Bool KILL_MOBS = KILL_SAY.add(new Setting.Bool("Count mobs too", false));
	public static final Module AUTO_GG = module("auto_gg", "Auto GG", "Says gg when a game or duel ends", Category.CHAT, true);
	public static final Setting.Text GG_MESSAGE = AUTO_GG.add(new Setting.Text("Message", "gg"));
	public static final Setting.Num GG_DELAY = AUTO_GG.add(new Setting.Num("Wait (seconds)", 1, 0.5, 5, 0.5));
	public static final Setting.Text GG_LINE = AUTO_GG.add(new Setting.Text("Also when chat says", ""));
	public static final Module NAME_PING = module("name_ping", "Name Ping", "Plays a sound when someone says your name", Category.CHAT, false);
	public static final Module CHAT_TIME = module("chat_time", "Chat Time", "Puts the time in front of every message", Category.CHAT, false);
	public static final Module STACK_CHAT = module("stack_chat", "Stack Repeats", "Shows a message that repeats once, with a count behind it", Category.CHAT, true);
	public static final Module LONG_CHAT = module("long_chat", "Long History", "Keeps 2000 chat lines to scroll back through, up from 100", Category.CHAT, true);
	public static final Module TAB_PING = module("tab_ping", "Ping Numbers", "Shows ping as a number in the player list", Category.CHAT, true);

	public static final Module LYRICS = module("lyrics", "Lyrics in the Air", "Floats Spotify's lyrics in front of you. Looks them up on lrclib.net by title, artist, album and length", Category.FUN, false);
	public static final Setting.Choice LYRICS_PLACE = LYRICS.add(new Setting.Choice("Where", "In front of you", "Above your head"));
	public static final Setting.Choice LYRICS_COLOR = LYRICS.add(new Setting.Choice("Color", "Peach", Colors.NAMES));
	public static final Setting.Num LYRICS_SIZE = LYRICS.add(new Setting.Num("Size %", 100, 50, 200, 10));
	public static final Setting.Num LYRICS_OFFSET = LYRICS.add(new Setting.Num("Earlier (seconds)", 0, -3, 3, 0.1));
	public static final Setting.Bool LYRICS_TITLE = LYRICS.add(new Setting.Bool("Song name between lines", true));
	public static final Setting.Bool LYRICS_THROUGH = LYRICS.add(new Setting.Bool("Show through walls", true));
	public static final Setting.Bool LYRICS_ANY = LYRICS.add(new Setting.Bool("Other players too", false));
	public static final Module EMOTES = add(new Module("emotes", "Emotes", "Hold the key to pick a dance or a pose. Only you see it", Category.FUN, true, Keyboard.KEY_B));
	public static final Setting.Bool EMOTE_CAMERA = EMOTES.add(new Setting.Bool("Turn the camera around", true));
	public static final Setting.Bool EMOTE_IDLE = EMOTES.add(new Setting.Bool("Play one when idle in third person", false));
	public static final Module MINI_YOU = add(new Module("mini_you", "Mini You", "A small you follows you around. Hold the key to grab it, swing the camera and let go to throw it", Category.FUN, false, Keyboard.KEY_G));
	public static final Setting.Num MINI_POWER = MINI_YOU.add(new Setting.Num("Throw power %", 100, 40, 200, 10));
	public static final Setting.Bool MINI_SOUND = MINI_YOU.add(new Setting.Bool("Bounce sounds", true));
	public static final Module TRAIL = module("trail", "Player Trail", "Leaves a ribbon of light behind you", Category.FUN, false);
	public static final Setting.Choice TRAIL_COLOR = TRAIL.add(new Setting.Choice("Color", "Chroma", Colors.NAMES));
	public static final Setting.Num TRAIL_LENGTH = TRAIL.add(new Setting.Num("Length", 25, 10, 60, 5));
	public static final Module SHOT_TRAILS = module("shot_trails", "Shot Trails", "Your own pearls, arrows and snowballs leave a trail", Category.FUN, false);
	public static final Setting.Choice SHOT_COLOR = SHOT_TRAILS.add(new Setting.Choice("Color", "Aqua", Colors.NAMES));
	public static final Module JUMP_RINGS = module("jump_rings", "Jump Rings", "Glowing rings where you jump and land", Category.FUN, false);
	public static final Setting.Choice JUMP_COLOR = JUMP_RINGS.add(new Setting.Choice("Color", "Aqua", Colors.NAMES));
	public static final Module SPARKLES = module("sparkles", "Sparkles", "Small lights drift through the air around you", Category.FUN, false);
	public static final Setting.Choice SPARKLE_KIND = SPARKLES.add(new Setting.Choice("Kind", "Fireflies", "Stars", "Petals", "Snow", "Bubbles"));
	public static final Setting.Num SPARKLE_AMOUNT = SPARKLES.add(new Setting.Num("Amount", 140, 40, 400, 20));
	public static final Module SKY = module("sky", "Custom Sky", "Swaps the sky for a painted one", Category.FUN, false);
	public static final Setting.Choice SKY_KIND = SKY.add(new Setting.Choice("Sky", "Galaxy", "Aurora", "Sunset", "Candy", "Normal"));
	public static final Setting.Bool SKY_METEORS = SKY.add(new Setting.Bool("Shooting stars", true));
	public static final Module PET_TALK = module("pet_talk", "Pet Talk", "Your pet has things to say", Category.FUN, true);

	public static final Module ZOOM = held("zoom", "Zoom", "Hold the key to zoom in", Keyboard.KEY_C, true);
	public static final Setting.Num ZOOM_AMOUNT = ZOOM.add(new Setting.Num("Amount", 4, 2, 10, 0.5));
	public static final Setting.Bool ZOOM_SMOOTH = ZOOM.add(new Setting.Bool("Smooth", true));
	public static final Module FREELOOK = held("freelook", "Freelook", "Hold the key to look around without turning. Not allowed on Hypixel", Keyboard.KEY_LMENU, false);
	public static final Module FULLBRIGHT = module("fullbright", "Fullbright", "Lights up caves and nights", Category.VISUAL, true);
	public static final Module SCOREBOARD = module("scoreboard", "Scoreboard", "Shows the sidebar", Category.VISUAL, true);
	public static final Setting.Bool SCORE_NUMBERS = SCOREBOARD.add(new Setting.Bool("Red numbers", false));

	public static final Module BOSS_BAR = module("boss_bar", "Boss Bar", "Shows the bar at the top of the screen", Category.VISUAL, true);
	public static final Module OWN_NAME = module("own_name", "Own Name Tag", "Shows your name above you in third person", Category.VISUAL, false);
	public static final Module TNT_TIMER = module("tnt_timer", "TNT Timer", "Shows the seconds left above lit TNT. Off by a bit where a server changes the fuse", Category.VISUAL, false);
	public static final Module GLINT = module("glint", "Enchant Color", "Recolors the shine on enchanted items", Category.VISUAL, false);
	public static final Setting.Choice GLINT_COLOR = GLINT.add(new Setting.Choice("Color", "Pink", Colors.NAMES));
	public static final Module BLOCK_OUTLINE = module("block_outline", "Block Outline", "Changes the outline of the block you look at", Category.VISUAL, false);
	public static final Setting.Choice OUTLINE_COLOR = BLOCK_OUTLINE.add(new Setting.Choice("Color", Colors.NAMES));
	public static final Setting.Num OUTLINE_WIDTH = BLOCK_OUTLINE.add(new Setting.Num("Thickness", 3, 1, 8, 1));
	public static final Module TIME_CHANGER = module("time_changer", "Time Changer", "Sets the time of day, just for you", Category.VISUAL, false);
	public static final Setting.Num HOUR = TIME_CHANGER.add(new Setting.Num("Hour", 18, 0, 24, 0.5));
	public static final Module CLEAR_WEATHER = module("clear_weather", "Clear Weather", "Hides rain, snow and storms", Category.VISUAL, false);
	public static final Module HAND_VIEW = module("hand_view", "Hand View", "Moves and resizes what you hold, and slows your swing down. Looks only", Category.VISUAL, false);
	public static final Setting.Num HAND_SIZE = HAND_VIEW.add(new Setting.Num("Size %", 100, 40, 150, 5));
	public static final Setting.Num HAND_X = HAND_VIEW.add(new Setting.Num("Sideways", 0, -50, 50, 5));
	public static final Setting.Num HAND_Y = HAND_VIEW.add(new Setting.Num("Up", 0, -50, 50, 5));
	public static final Setting.Num HAND_Z = HAND_VIEW.add(new Setting.Num("Away", 0, -50, 50, 5));
	public static final Setting.Num SWING_SPEED = HAND_VIEW.add(new Setting.Num("Swing speed %", 100, 30, 200, 10));
	public static final Module ITEM_PHYSICS = module("item_physics", "Item Physics", "Dropped items tumble through the air and lie flat on the ground", Category.VISUAL, false);
	public static final Module MOTION_BLUR = module("motion_blur", "Motion Blur", "Smears the picture when you move", Category.VISUAL, false);
	public static final Setting.Num BLUR_AMOUNT = MOTION_BLUR.add(new Setting.Num("Strength %", 60, 10, 100, 5));
	public static final Module STRETCH = module("stretch", "Stretched View", "Stretches the world wider, like a 4:3 screen. The HUD stays normal", Category.VISUAL, false);
	public static final Setting.Num STRETCH_AMOUNT = STRETCH.add(new Setting.Num("Wider by %", 25, 5, 60, 5));

	public static final Module BOOST = add(new Boost());
	public static final Module ENTITY_DISTANCE = module("entity_distance", "Entity Distance", "Skips drawing far mobs, items and armor stands. Players always show", Category.PERFORMANCE, true);
	public static final Setting.Num ENTITY_BLOCKS = ENTITY_DISTANCE.add(new Setting.Num("Blocks", 48, 8, 128, 8));

	public static final Module NO_FOG = module("no_fog", "No Fog", "Clears the haze in the distance. Water, lava and blindness stay as they are", Category.PERFORMANCE, false);
	public static final Module BACKGROUND = module("background", "Background Saver", "Drops to 30 FPS while you're in another window, so your computer can rest", Category.PERFORMANCE, false);

	private Modules() {}

	static {
		MINI_YOU.holdKey = true;
	}

	private static <M extends Module> M add(M module) {
		ALL.add(module);
		return module;
	}

	private static <M extends HudModule> M hud(M module) {
		HUD.add(module);
		return add(module);
	}

	private static void hud(String id, String name, String description, boolean on, double x, double y, String sample, java.util.function.Function<Minecraft, List<String>> source) {
		hud(id, name, description, on, x, y, List.of(sample), source);
	}

	private static void hud(String id, String name, String description, boolean on, double x, double y, List<String> sample, java.util.function.Function<Minecraft, List<String>> source) {
		hud(new TextHud(id, name, description, on, x, y, sample, source));
	}

	private static Module module(String id, String name, String description, Category category, boolean on) {
		return add(new Module(id, name, description, category, on, Module.NO_KEY));
	}

	private static Module held(String id, String name, String description, int key, boolean on) {
		Module m = add(new Module(id, name, description, Category.VISUAL, on, key));
		m.holdKey = true;
		return m;
	}

	private static List<String> healing(Minecraft mc) {
		int potions = 0, apples = 0, soups = 0;
		for (ItemStack stack : mc.player.inventory.items) {
			if (stack == null) continue;
			if (stack.getItem() == Items.GOLDEN_APPLE) apples += stack.size;
			else if (stack.getItem() == Items.MUSHROOM_STEW) soups += stack.size;
			else if (stack.getItem() == Items.POTION && Items.POTION.getPotionEffects(stack) instanceof List<?> effects
					&& effects.stream().anyMatch(e -> ((StatusEffectInstance) e).getId() == StatusEffect.INSTANT_HEALTH.id)) potions += stack.size;
		}
		List<String> lines = new ArrayList<>();
		if (potions > 0) lines.add(potions + (potions == 1 ? " potion" : " potions"));
		if (apples > 0) lines.add(apples + (apples == 1 ? " gapple" : " gapples"));
		if (soups > 0) lines.add(soups + (soups == 1 ? " soup" : " soups"));
		return lines;
	}

	private static List<String> potions(Minecraft mc) {
		List<String> lines = new ArrayList<>();
		for (var e : mc.player.getStatusEffects()) {
			String level = e.getAmplifier() == 0 ? "" : e.getAmplifier() <= 3 ? " " + List.of("II", "III", "IV").get(e.getAmplifier() - 1) : " " + (e.getAmplifier() + 1);
			lines.add(I18n.translate(e.getName()) + level + " " + StatusEffect.getDurationString(e));
		}
		return lines;
	}
}
