package lol.realcat.simpleclient;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import lol.realcat.simpleclient.cosmetics.Cosmetics;
import lol.realcat.simpleclient.cosmetics.PetFollower;
import lol.realcat.simpleclient.cosmetics.Skins;
import lol.realcat.simpleclient.fx.ScreenFx;
import lol.realcat.simpleclient.fx.WorldFx;
import lol.realcat.simpleclient.ui.EmoteWheel;
import lol.realcat.simpleclient.ui.MenuScreen;
import lol.realcat.simpleclient.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

public final class SimpleClient {
	public static final Logger LOGGER = LogManager.getLogger("AReallySimpleClient");
	public static final int MENU_KEY = Keyboard.KEY_RSHIFT;
	/** Profiles, skins and capes. */
	public static Path folder;
	public static Profiles profiles;
	/** The last server you were on, for the reconnect button. */
	public static ServerListEntry lastServer;
	private static boolean sneaking;
	private static int perspective;

	private SimpleClient() {}

	public static void start(Minecraft mc) {
		Display.setTitle("AReallySimpleClient");
		folder = folder(mc.gameDir.toPath().resolve("config"));
		Cosmetics.load();
		Skins.reload();
		Waypoints.load(folder.resolve("waypoints.json"));
		profiles = new Profiles(folder.resolve("profiles"), Modules.ALL);
		try {
			profiles.start();
		} catch (IOException e) {
			LOGGER.error("Couldn't load your profile, using defaults", e);
		}
		Ui.theme();
	}

	/** This was called Whisker up to 0.6.0. Brings those settings along, or keeps using them where they are if they can't be moved. */
	static Path folder(Path config) {
		Path old = config.resolve("whisker"), now = config.resolve("areallysimpleclient");
		if (Files.exists(now) || !Files.exists(old)) return now;
		try {
			return Files.move(old, now);
		} catch (IOException e) {
			LOGGER.warn("Couldn't rename {}, using it as it is", old, e);
			return old;
		}
	}

	public static void save() {
		try {
			profiles.save();
		} catch (IOException e) {
			LOGGER.error("Couldn't save your profile", e);
		}
	}

	public static void tick(Minecraft mc) {
		if (mc.player == null || mc.world == null) {
			AutoChat.reset();
			return;
		}
		if (!mc.isSingleplayer() && mc.getCurrentServerEntry() != null) lastServer = mc.getCurrentServerEntry();
		// F5 goes first person, behind you, in front of you. Emotes go straight to the last one, and that has to keep working.
		if (Modules.SKIP_FRONT.enabled() && perspective == 1 && mc.options.perspective == 2) {
			mc.options.perspective = 0;
			mc.worldRenderer.onViewChanged();
		}
		perspective = mc.options.perspective;
		Stats.tick(mc);
		Reminders.tick(mc);
		Combat.tick(mc);
		AutoChat.tick(mc);
		PetFollower.tick(mc);
		WorldFx.tick(mc);
		for (HudModule m : Modules.HUD) if (m.enabled()) m.tick(mc);
	}

	/** A key or mouse button went down in-game. Mouse buttons are button - 100, as in the game's own key settings. */
	public static void onKey(int code) {
		Minecraft mc = Minecraft.getInstance();
		if (code == mc.options.attackKey.getKeyCode()) {
			Modules.LEFT.click(System.currentTimeMillis());
			ScreenFx.click();
		}
		if (code == mc.options.useKey.getKeyCode()) Modules.RIGHT.click(System.currentTimeMillis());
		if (code == mc.options.sneakKey.getKeyCode()) sneaking = !sneaking;
		if (code == Module.NO_KEY) return;
		if (code == MENU_KEY) {
			mc.openScreen(new MenuScreen(null));
			return;
		}
		if (code == Modules.EMOTES.key && Modules.EMOTES.enabled()) {
			mc.openScreen(new EmoteWheel());
			return;
		}
		for (Module m : Modules.ALL) {
			if (m.key != code || m.holdKey || m == Modules.EMOTES) continue;
			if (m.press != null) {
				if (m.enabled()) m.press.run();
				continue;
			}
			m.setEnabled(!m.enabled());
			if (Modules.KEY_NOTES.enabled()) Toasts.show(m.name + (m.enabled() ? " on" : " off"));
			save();
		}
	}

	public static boolean isPressed(KeyBinding key, boolean pressed) {
		Minecraft mc = Minecraft.getInstance();
		// The game releases every key while a menu is open, and servers expect that.
		if (mc == null || mc.options == null || mc.screen != null) return pressed;
		if (key == mc.options.sprintKey && Modules.TOGGLE_SPRINT.enabled()) return true;
		if (key == mc.options.sneakKey && Modules.TOGGLE_SNEAK.enabled()) return sneaking;
		return pressed;
	}

	public static boolean isKeyDown(int code) {
		if (code == Module.NO_KEY) return false;
		return code < 0 ? Mouse.isButtonDown(code + 100) : Keyboard.isKeyDown(code);
	}

	public static String keyName(int code) {
		if (code == Module.NO_KEY) return "None";
		String name = code < 0 ? "Mouse " + (code + 101) : Keyboard.getKeyName(code);
		return name == null ? "Key " + code : name;
	}

	public static void renderHud(boolean crosshair) {
		Minecraft mc = Minecraft.getInstance();
		Window window = new Window(mc);
		int w = window.getWidth(), h = window.getHeight();
		if (crosshair) crosshair(w / 2, h / 2);
		if (Modules.HIT_MARKER.enabled()) hitMarker(w / 2, h / 2);
		if (Modules.CLICK_PULSE.enabled() && mc.options.perspective == 0) ScreenFx.pulse(w / 2.0, h / 2.0);
		if (!(mc.screen instanceof MenuScreen)) Toasts.draw(w);
		if (mc.options.debugEnabled || mc.screen instanceof MenuScreen) return;
		for (HudModule m : Modules.HUD) if (m.enabled()) m.render(w, h, false);
		GlStateManager.color4f(1, 1, 1, 1);
	}

	/** Four short diagonal strokes around the crosshair. */
	private static void hitMarker(int cx, int cy) {
		float seen = Combat.mark();
		if (seen == 0) return;
		int color = Math.round(seen * 255) << 24 | Colors.of(Modules.MARK_COLOR.get()) & 0xFFFFFF;
		GlStateManager.pushMatrix();
		int edge = Math.round(seen * 170) << 24;
		GlStateManager.translatef(cx + 0.5f, cy + 0.5f, 0);
		for (int i = 0; i < 4; i++) {
			GlStateManager.rotatef(i == 0 ? 45 : 90, 0, 0, 1);
			double from = 4 + (1 - seen) * 2;
			// A dark edge, or white strokes vanish on snow and sky.
			Ui.round(from - 0.5, -1, 6, 2, 0, edge, edge);
			Ui.round(from, -0.5, 5, 1, 0, color, color);
		}
		GlStateManager.popMatrix();
	}

	public static void crosshair(int cx, int cy) {
		int len = Modules.CROSS_SIZE.get().intValue(), gap = Modules.CROSS_GAP.get().intValue(), t = Modules.CROSS_WIDTH.get().intValue();
		int color = Colors.of(Modules.CROSS_COLOR.get()), o = t / 2;
		String shape = Modules.CROSS_SHAPE.get();
		if (shape.equals("Circle")) {
			ScreenFx.ring(cx + 0.5, cy + 0.5, gap + len, t, color, Modules.CROSS_OUTLINE.get());
			if (Modules.CROSS_DOT.get()) Ui.rect(cx - o, cy - o, t, t, color);
			return;
		}
		int[][] bars = {{-gap - len - o, -o, len, t}, {gap + t - o, -o, len, t}, {-o, -gap - len - o, t, len}, {-o, gap + t - o, t, len},
				Modules.CROSS_DOT.get() ? new int[] {-o, -o, t, t} : new int[] {0, 0, 0, 0}};
		if (shape.equals("T")) bars[2] = new int[4];
		if (shape.equals("Square")) {
			int r = gap + len;
			bars[0] = new int[] {-r - o, -r - o, r * 2 + t, t};
			bars[1] = new int[] {-r - o, r - o, r * 2 + t, t};
			bars[2] = new int[] {-r - o, -r - o + t, t, r * 2 - t};
			bars[3] = new int[] {r - o, -r - o + t, t, r * 2 - t};
		}
		if (Modules.CROSS_OUTLINE.get()) for (int[] b : bars) if (b[2] * b[3] > 0) Ui.rect(cx + b[0] - 1, cy + b[1] - 1, b[2] + 2, b[3] + 2, 0xA0000000);
		for (int[] b : bars) if (b[2] * b[3] > 0) Ui.rect(cx + b[0], cy + b[1], b[2], b[3], color);
	}
}
