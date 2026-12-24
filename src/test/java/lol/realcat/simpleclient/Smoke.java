package lol.realcat.simpleclient;

import static lol.realcat.simpleclient.Bench.*;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import lol.realcat.simpleclient.cosmetics.Cosmetics;
import lol.realcat.simpleclient.cosmetics.Cosmetics.Slot;
import lol.realcat.simpleclient.cosmetics.SkinArt;
import lol.realcat.simpleclient.cosmetics.Skins;
import lol.realcat.simpleclient.ui.MenuScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.GameMenuScreen;
import net.minecraft.client.gui.screen.menu.TitleScreen;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.gen.WorldGeneratorType;

/** Walks the real client through every screen and feature. Run with `gradlew runSmoke`. */
public final class Smoke {
	public static int heldKey;
	private static final Minecraft mc = Minecraft.getInstance();

	static void steps() {
		step(40, () -> check(mc.screen instanceof TitleScreen, "title screen opens"));
		shot("1-title");
		step(0, () -> mc.openScreen(new MenuScreen(mc.screen)));
		shot("2-menu-from-title");
		step(0, () -> mc.startGame("smoke", "smoke", new WorldSettings(1234, WorldSettings.GameMode.SURVIVAL, false, false, WorldGeneratorType.DEFAULT)));
		step(240, () -> {
			mc.openScreen(null);
			mc.getServer().worlds[0].setTimeOfDay(1000);
			mc.player.pitch = 8;
			check(mc.world != null && mc.player != null, "world loads");
		});
		shot("3-hud");
		// Tells the server the inventory was opened once, or a new world's tutorial popup covers the corner of every picture.
		step(0, () -> mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket(net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket.Status.OPEN_INVENTORY_ACHIEVEMENT)));
		step(80, () -> {});
		if (Boolean.getBoolean("simpleclient.live")) {
			live();
			return;
		}
		if (Boolean.getBoolean("simpleclient.gallery")) {
			gallery();
			return;
		}
		if (Boolean.getBoolean("simpleclient.film")) {
			film();
			return;
		}
		if (Boolean.getBoolean("simpleclient.throw")) {
			throwing();
			return;
		}
		if (Boolean.getBoolean("simpleclient.skin")) {
			skins();
			return;
		}
		if (Boolean.getBoolean("simpleclient.extras")) {
			extras();
			return;
		}
		if (Boolean.getBoolean("simpleclient.more")) {
			SmokeMore.steps();
			return;
		}
		if (Boolean.getBoolean("simpleclient.fx")) {
			visuals();
			return;
		}
		outfit("4-back", 1, "rainbow", "cat_ears", "whiskers", null, "fireflies", "ginger_cat");
		outfit("5-wings", 1, "city", "pirate", "eyepatch", "mecha", "flames", "owl");
		outfit("5b-wings", 1, "sakura", "fishbowl", "round", "leaf", "circle", "jellyfish");
		outfit("5e-front", 2, "autumn", "viking", "moustache", "raven", "rain_cloud", "red_panda");
		step(0, () -> {
			net.minecraft.client.options.KeyBinding.set(mc.options.forwardKey.getKeyCode(), true);
			mc.player.setSprinting(true);
		});
		step(20, () -> {});
		shot("5c-running");
		step(0, () -> mc.player.jump());
		step(4, () -> Screenshot.take(mc.gameDir, "5d-jumping.png", mc.width, mc.height, mc.getRenderTarget()));
		step(0, () -> net.minecraft.client.options.KeyBinding.set(mc.options.forwardKey.getKeyCode(), false));
		step(20, () -> {});
		outfit("6-front", 2, "paw", "sleepy_cat", "heart_glasses", "angel", "hearts", "duckling");
		step(0, () -> {
			mc.options.perspective = 0;
			mc.openScreen(new MenuScreen(null));
			set("page", "Mods");
		});
		shot("7-menu-mods");
		step(0, () -> {
			var hud = Modules.ALL.stream().filter(m -> m.category == Module.Category.HUD).toList();
			Module first = hud.getFirst(), second = hud.get(1);
			boolean before = first.enabled(), other = second.enabled();
			// The first row and its switch, laid out like MenuScreen does it.
			int x = get("px") + 12, column = (get("pw") - 40) / 2, y = get("top") + 60;
			click(x + column - 10, y);
			check(first.enabled() != before, "clicking a switch toggles the mod");
			click(x + column - 10, y);
			check(first.enabled() == before && field(MenuScreen.class, "picked").get(null) == null, "clicking again toggles it back");
			click(x + column + 16 + 30, y);
			check(field(MenuScreen.class, "picked").get(null) == second && second.enabled() == other, "clicking a name opens its settings without toggling it");
		});
		shot("8-picked");
		for (Module m : List.of(Modules.KILL_SAY, Modules.AUTO_GG, Modules.CROSSHAIR, Modules.KILL_EFFECT, Modules.BLOCK_OUTLINE, Modules.ZOOM)) {
			step(0, () -> {
				mc.openScreen(new MenuScreen(null));
				set("filter", m.category);
				set("picked", m);
			});
			shot("8-" + m.id);
		}
		step(0, () -> set("filter", null));
		step(0, () -> mc.openScreen(new net.minecraft.client.gui.screen.menu.options.OptionsScreen(null, mc.options)));
		shot("8-options");
		for (Slot s : Slot.values()) {
			step(0, () -> {
				mc.openScreen(new MenuScreen(null));
				set("page", "Wardrobe");
				field(Class.forName("lol.realcat.simpleclient.ui.Wardrobe"), "slot").set(null, s);
			});
			shot("9-" + s.name().toLowerCase(Locale.ROOT));
		}
		gallery();
		step(0, () -> {
			var before = List.copyOf(SimpleClient.profiles.cosmetics.entrySet());
			Cosmetics.tryOn(Slot.HAT, Cosmetics.in(Slot.HAT).getLast(), () -> check(Cosmetics.worn(Slot.HAT) == Cosmetics.in(Slot.HAT).getLast(), "trying on a hat shows it"));
			check(before.equals(List.copyOf(SimpleClient.profiles.cosmetics.entrySet())), "trying on doesn't change what you wear");
			var hat = Cosmetics.in(Slot.HAT).getFirst();
			Cosmetics.dye(hat, Cosmetics.DYES[0]);
			check(Cosmetics.colorOf(hat) == Cosmetics.DYES[0], "recolouring sticks");
			Cosmetics.dye(hat, hat.color());
			check(Cosmetics.colorOf(hat) == hat.color(), "its own colour resets it");
			mc.openScreen(new MenuScreen(null));
			set("page", "Profiles");
		});
		shot("10-profiles");
		step(0, () -> {
			var editor = Class.forName("lol.realcat.simpleclient.ui.HudEditorScreen").getDeclaredConstructor(Screen.class);
			editor.setAccessible(true);
			mc.openScreen((Screen) editor.newInstance((Screen) null));
		});
		shot("11-hud-editor");
		step(0, () -> mc.openScreen(new GameMenuScreen()));
		shot("12-pause");
		chat();
		step(0, () -> {
			mc.openScreen(null);
			Modules.CROSSHAIR.setEnabled(true);
		});
		shot("13-crosshair");
		step(0, () -> {
			Modules.CROSSHAIR.setEnabled(false);
			var pig = new net.minecraft.entity.living.mob.passive.animal.PigEntity(mc.world);
			var eye = mc.player.getEyePosition(1);
			mc.crosshairTarget = new net.minecraft.world.HitResult(pig, new net.minecraft.util.math.Vec3d(eye.x + 2.5, eye.y, eye.z));
			Combat.onAttack(pig);
			check(Combat.reachText().equals(List.of("2.50 blocks")), "reach shows 2.50 for a hit 2.5 blocks away");
			heldKey = Modules.ZOOM.key;
		});
		step(20, () -> check(View.zoom() == 4, "zoom reaches 4x"));
		shot("15-zoom");
		step(0, () -> {
			Modules.FREELOOK.setEnabled(true);
			heldKey = Modules.FREELOOK.key;
		});
		step(5, () -> {
			float yaw = mc.player.yaw;
			check(View.turn(600, 0) && mc.player.yaw == yaw && mc.options.perspective == 1, "freelook turns the camera, not the player");
		});
		shot("16-freelook");
		step(0, () -> heldKey = 0);
		step(5, () -> check(!View.turn(1, 0) && mc.options.perspective == 0, "freelook lets go"));
		step(0, () -> Modules.BOOST.setEnabled(true));
		step(100, () -> check(mc.options.viewDistance == 6 && !mc.options.fancyGraphics, "max FPS mode applies"));
		shot("14-boost");
		step(0, () -> {
			Modules.BOOST.setEnabled(false);
			check(mc.options.viewDistance == 12 && mc.options.fancyGraphics, "max FPS mode restores settings");
		});
	}

	/** Room for 40 of each. The items aren't loaded yet when the steps are lined up, so their real number isn't known here. */
	private static void gallery() {
		for (Slot s : Slot.values()) for (int from = 0; from < 40; from += 8) {
			int start = from;
			float angle = switch (s) { case WINGS -> 180; case TAIL -> 130; case HAT, FACE -> 25; default -> 35; };
			step(0, () -> mc.openScreen(new Gallery(s, angle, start)));
			shot("g-" + s.name().toLowerCase(Locale.ROOT) + from);
		}
	}

	private static java.nio.file.Path picture(String name, java.awt.image.BufferedImage image) throws java.io.IOException {
		var file = java.nio.file.Files.createDirectories(java.nio.file.Path.of("test-skins")).resolve(name + ".png");
		javax.imageio.ImageIO.write(image, "png", file.toFile());
		return file;
	}

	static void look(int view, float pitch) {
		mc.options.perspective = view;
		mc.player.pitch = pitch;
	}

	/** Swaps skins in the middle of a game. */
	private static void skins() {
		var old = new Object() { net.minecraft.resource.Identifier skin; String arms; net.minecraft.client.entity.living.player.RemoteClientPlayerEntity other; };
		step(0, () -> {
			for (Module m : Modules.ALL) m.reset();
			undress();
			for (String key : List.of("skin", "skin_arms", "skin_everyone")) SimpleClient.profiles.cosmetics.remove(key);
			SimpleClient.profiles.cosmetics.put(Slot.CAPE.name(), "cat_face");
			Skins.reload();
			for (String name : Skins.names()) java.nio.file.Files.delete(Skins.folder().resolve(name + ".png"));
			Skins.reload();
			look(2, 8);
			old.skin = mc.player.getSkinTextureLocation();
			old.arms = mc.player.getModelType();
			check(Skins.names().isEmpty() && Skins.wornName() == null, "no skins to start with");
		});
		step(10, () -> {});
		shot("s1-before");
		step(0, () -> menu("Skin"));
		shot("s2-page-empty");
		step(0, () -> {
			Skins.add(picture("Orange hoodie", SkinArt.hoodie(0xFF8A4C, 0xFFE0C0, true, false)));
			check("Orange hoodie".equals(Skins.wornName()), "adding a PNG puts it on");
			check(!mc.player.getSkinTextureLocation().equals(old.skin) && mc.player.getModelType().equals("slim"), "you are drawn with it at once, with slim arms");
			mc.openScreen(null);
			mc.player.inventory.armor[2] = new net.minecraft.item.ItemStack(net.minecraft.item.Items.IRON_CHESTPLATE);
		});
		shot("s3-after-armor");
		step(0, () -> {
			mc.getServer().getPlayerManager().get(mc.player.getName()).inventory.clear();
			mc.player.inventory.clear();
			look(1, 8);
		});
		shot("s4-after-cape");
		step(0, () -> look(0, 8));
		shot("s5-hand-slim");
		step(0, () -> {
			Skins.add(picture("Old blue", SkinArt.hoodie(0x4D8DFF, 0xFFFFFF, false, true)));
			check(mc.player.getModelType().equals("default"), "a 64x32 skin loads and gets classic arms");
			for (var bad : List.of(picture("Huge", new java.awt.image.BufferedImage(300, 200, java.awt.image.BufferedImage.TYPE_INT_ARGB)), java.nio.file.Files.writeString(java.nio.file.Path.of("test-skins/words.png"), "not a picture at all, sorry about that"))) {
				String said = null;
				try {
					Skins.add(bad);
				} catch (java.io.IOException e) {
					said = e.getMessage();
				}
				check(said != null && "Old blue".equals(Skins.wornName()), "a bad file is refused: " + said);
				Skins.notice = said;
			}
		});
		shot("s5-hand-classic");
		step(0, () -> {
			Skins.add(picture("Mint", SkinArt.hoodie(0x93F0C4, 0x5A5566, true, false)));
			Skins.add(picture("Mint", SkinArt.hoodie(0xC9ADFF, 0xFFF0F5, false, false)));
			check(Skins.names().contains("Mint 2"), "a different skin with the same name doesn't write over the first");
			Skins.wear("Orange hoodie");
			menu("Skin");
			Skins.notice = "Skins are 64x64 or 64x32. This is 300x200.";
		});
		shot("s6-page-error");
		step(0, () -> Skins.notice = "");
		shot("s6-page");
		step(0, () -> {
			// Another player, who should keep their own skin until told otherwise.
			mc.openScreen(null);
			double a = Math.toRadians(mc.player.yaw);
			old.other = new net.minecraft.client.entity.living.player.RemoteClientPlayerEntity(mc.world, new com.mojang.authlib.GameProfile(new java.util.UUID(0, 2), "Tester"));
			old.other.setPositionAndAngles(mc.player.x - Math.sin(a) * 3 - Math.cos(a), mc.player.y, mc.player.z + Math.cos(a) * 3 - Math.sin(a), mc.player.yaw + 180, 0);
			mc.world.addEntity(old.other);
			check(!old.other.getSkinTextureLocation().equals(mc.player.getSkinTextureLocation()), "others keep their own skin");
		});
		shot("s7-other-own");
		step(0, () -> {
			Skins.everyone(true);
			check(old.other.getSkinTextureLocation().equals(mc.player.getSkinTextureLocation()), "On everyone puts it on others too");
		});
		shot("s7-other-everyone");
		step(0, () -> {
			Skins.everyone(false);
			mc.world.removeEntity(old.other);
			Skins.arms("Classic");
			check(mc.player.getModelType().equals("default"), "arms can be set by hand");
			Skins.arms("Auto");
			SimpleClient.profiles.switchTo(SimpleClient.profiles.active());
			check("Orange hoodie".equals(Skins.wornName()), "it is still on after loading the profile again");
			Modules.MINI_YOU.setEnabled(true);
			look(1, 20);
		});
		step(30, () -> {});
		shot("s8-mini");
		step(0, () -> {
			Modules.MINI_YOU.reset();
			java.nio.file.Files.delete(Skins.folder().resolve("Orange hoodie.png"));
			Skins.reload();
			check(mc.player.getSkinTextureLocation().equals(old.skin) && mc.player.getModelType().equals(old.arms), "deleting the file gives you your own skin back");
			Skins.wear(null);
		});
		step(0, Skins::pick);
		step(40, () -> {
			var open = Arrays.stream(java.awt.Window.getWindows()).filter(w -> w instanceof java.awt.FileDialog && w.isShowing()).toList();
			check(open.size() == 1, "Add PNG opens one file window while the game keeps running");
			open.forEach(java.awt.Window::dispose);
		});
		step(20, () -> check(Skins.notice.isEmpty() && !field(Skins.class, "picking").getBoolean(null), "closing it without picking changes nothing"));
	}

	static int chatLines(String text) throws ReflectiveOperationException {
		int n = 0;
		for (var f : net.minecraft.client.gui.chat.ChatGui.class.getDeclaredFields()) if (f.getType() == List.class) {
			f.setAccessible(true);
			var list = (List<?>) f.get(mc.gui.getChat());
			if (!list.isEmpty() && list.getFirst() instanceof net.minecraft.client.gui.ChatMessage) n = Math.max(n, (int) list.stream().filter(m -> ((net.minecraft.client.gui.ChatMessage) m).getText().getString().contains(text)).count());
		}
		return n;
	}

	/** The mods added in 0.6. */
	private static void extras() {
		step(0, () -> {
			for (Module m : Modules.ALL) m.reset();
			undress();
			look(0, 10);
			for (int i = 0; i < 4; i++) announce("same line");
			announce("another line");
			announce("same line");
			for (int i = 0; i < 150; i++) announce("old line " + i);
		});
		step(20, () -> {
			check(chatLines("same line") == 2, "four repeats become one line, and a later one gets its own");
			check(chatLines("same line\u00a77 (x4)") == 1 || chatLines("(x4)") == 1, "the count is right");
			check(chatLines("old line") == 150, "chat keeps more than 100 lines");
			for (int i = 0; i < 3; i++) announce("gg");
		});
		step(0, () -> {
			for (String id : List.of("held", "saturation", "session", "stopwatch", "day", "biome")) one(id, true);
			var me = mc.getServer().getPlayerManager().get(mc.player.getName());
			var sword = new net.minecraft.item.ItemStack(net.minecraft.item.Items.DIAMOND_SWORD);
			sword.addEnchantment(net.minecraft.enchantment.Enchantment.SHARPNESS, 5);
			me.inventory.items[0] = sword;
			me.inventory.items[1] = new net.minecraft.item.ItemStack(net.minecraft.block.Blocks.WOOL, 64);
			me.inventory.items[5] = new net.minecraft.item.ItemStack(net.minecraft.block.Blocks.WOOL, 32);
			mc.player.inventory.selectedSlot = 1;
			Modules.HITBOXES.setEnabled(true);
			Modules.HITBOX_COLOR.set("Aqua");
			Modules.TNT_TIMER.setEnabled(true);
			var world = mc.getServer().worlds[0];
			double a = Math.toRadians(mc.player.yaw), x = mc.player.x - Math.sin(a) * 4, z = mc.player.z + Math.cos(a) * 4;
			var pig = new net.minecraft.entity.living.mob.passive.animal.PigEntity(world);
			pig.setPositionAndAngles(x, mc.player.y + 0.5, z, 0, 0);
			world.addEntity(pig);
			var tnt = new net.minecraft.entity.PrimedTntEntity(world, x + Math.cos(a) * 2, mc.player.y + 0.5, z + Math.sin(a) * 2, null);
			tnt.fuseTimer = 400;
			world.addEntity(tnt);
		});
		step(20, () -> check(Modules.HUD.stream().filter(h -> h.id.equals("held")).findFirst().orElseThrow() instanceof TextHud h && h.enabled(), "the new HUD lines are on"));
		shot("x1-hud-hitbox-tnt");
		step(0, () -> {
			mc.player.inventory.selectedSlot = 0;
			Modules.HITBOXES.reset();
			mc.world.getEntities().stream().filter(e -> e instanceof net.minecraft.entity.PrimedTntEntity).forEach(e -> mc.getServer().worlds[0].getEntity(e.getNetworkId()).remove());
		});
		step(20, () -> {});
		shot("x2-glint-normal");
		step(0, () -> Modules.GLINT.setEnabled(true));
		shot("x2-glint-pink");
		step(0, () -> {
			for (String id : List.of("held", "saturation", "session", "stopwatch", "day", "biome")) one(id, false);
			look(2, 8);
			Modules.OWN_NAME.setEnabled(true);
		});
		shot("x3-own-name");
		step(0, () -> {
			Modules.OWN_NAME.reset();
			look(0, 2);
			mc.options.viewDistance = 5;
			mc.worldRenderer.reload();
		});
		step(60, () -> {});
		shot("x4-fog");
		step(0, () -> Modules.NO_FOG.setEnabled(true));
		shot("x4-no-fog");
		step(0, () -> {
			check(org.lwjgl.opengl.GL11.glGetFloat(org.lwjgl.opengl.GL11.GL_FOG_END) == 200_000, "No Fog pushes the fog out of sight");
			mc.options.viewDistance = 12;
			Modules.NO_FOG.reset();
			mc.worldRenderer.reload();
			mc.player.setSprinting(true);
			press(mc.options.forwardKey.getKeyCode(), true);
		});
		step(12, () -> check(fov() > 1.05, "sprinting widens the view: " + fov()));
		step(0, () -> Modules.STEADY_FOV.setEnabled(true));
		step(20, () -> {
			check(Math.abs(fov() - 1) < 0.01, "Steady FOV holds it at 1: " + fov());
			press(mc.options.forwardKey.getKeyCode(), false);
			Modules.STEADY_FOV.reset();
		});
		step(0, () -> {
			net.minecraft.client.gui.BossBar.name = "Test boss";
			net.minecraft.client.gui.BossBar.health = 0.6f;
			net.minecraft.client.gui.BossBar.timer = 400;
		});
		shot("x5-boss");
		step(0, () -> Modules.BOSS_BAR.setEnabled(false));
		shot("x5-no-boss");
		step(0, () -> {
			Modules.BOSS_BAR.reset();
			Modules.BACKGROUND.setEnabled(true);
			boolean front = org.lwjgl.opengl.Display.isActive();
			check(front || mc.getMaxFramerate() == 30, "Background Saver limits a window that isn't in front (in front now: " + front + ")");
			Modules.BACKGROUND.reset();
			int kills = Combat.kills;
			var loser = new net.minecraft.client.entity.living.player.RemoteClientPlayerEntity(mc.world, new com.mojang.authlib.GameProfile(new java.util.UUID(0, 3), "Loser"));
			mc.crosshairTarget = new net.minecraft.world.HitResult(loser, mc.player.getEyePosition(1));
			Combat.onAttack(loser);
			announce("Loser was slain by " + mc.player.getName());
			old = kills;
		});
		step(20, () -> check(Combat.kills == old + 1 && Combat.streak > 0, "Session Stats counts a kill"));
	}

	private static int old;

	/** How much the game widens the view right now. */
	private static float fov() throws ReflectiveOperationException {
		// Found by its place, because names are different while the game runs.
		var f = Arrays.stream(net.minecraft.client.render.GameRenderer.class.getDeclaredFields()).filter(x -> x.getType() == float.class && !java.lang.reflect.Modifier.isStatic(x.getModifiers()) && !x.getName().contains("simpleclient")).toList().get(8);
		f.setAccessible(true);
		return f.getFloat(mc.gameRenderer);
	}

	/** Asks the real player and the real lyrics site. Only counts are written down, never what is playing. */
	private static void live() {
		step(0, () -> Modules.LYRICS.setEnabled(true));
		step(260, () -> {
			var song = lol.realcat.simpleclient.music.NowPlaying.song();
			check(song != null, "Windows reports a song");
			if (song == null) return;
			double at = lol.realcat.simpleclient.music.NowPlaying.position();
			check(at >= 0 && at <= song.length() + 1, "the position is inside the song");
			var lines = (List<?>) field(lol.realcat.simpleclient.music.Lyrics.class, "lines").get(null);
			check(true, "playing: " + lol.realcat.simpleclient.music.NowPlaying.playing() + ", timed lines found: " + lines.size());
		});
		double[] before = new double[2];
		step(0, () -> {
			before[0] = lol.realcat.simpleclient.music.NowPlaying.position();
			before[1] = System.nanoTime() / 1e9;
		});
		step(100, () -> {
			double moved = lol.realcat.simpleclient.music.NowPlaying.position() - before[0], passed = System.nanoTime() / 1e9 - before[1];
			check(!lol.realcat.simpleclient.music.NowPlaying.playing() || Math.abs(moved - passed) < 0.5, String.format(Locale.ROOT, "the position keeps time: %.2f s in %.2f s", moved, passed));
			Modules.LYRICS.setEnabled(false);
		});
		step(10, () -> check(field(lol.realcat.simpleclient.music.NowPlaying.class, "helper").get(null) == null, "turning lyrics off stops the helper"));
	}

	/** Pretends a song is playing, with made-up lyrics, and keeps the real player out. */
	static void fakeSong(double at) {
		try {
			var song = new lol.realcat.simpleclient.music.NowPlaying.Song("Simple Song", "The Test Cats", "Demo", 180);
			var player = lol.realcat.simpleclient.music.NowPlaying.class;
			field(player, "retry").set(null, Long.MAX_VALUE);
			var state = Class.forName("lol.realcat.simpleclient.music.NowPlaying$State").getDeclaredConstructors()[0];
			state.setAccessible(true);
			field(player, "state").set(null, state.newInstance(song, at, System.nanoTime(), true));
			var parse = lol.realcat.simpleclient.music.Lyrics.class.getDeclaredMethod("parse", String.class);
			parse.setAccessible(true);
			@SuppressWarnings("unchecked") var known = (java.util.Map<Object, Object>) field(lol.realcat.simpleclient.music.Lyrics.class, "KNOWN").get(null);
			known.put(song, parse.invoke(null, """
					[00:30.00]little paws on the kitchen floor
					[00:33.00]and the moon is a saucer of milk tonight, spilling over the rooftops
					[00:37.00]meow
					[00:39.00]come home, come home
					[00:43.00]
					[00:58.00]one more nap before the sun
					"""));
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	static void press(int key, boolean down) {
		net.minecraft.client.options.KeyBinding.set(key, down);
	}

	private static Object thrown() throws ReflectiveOperationException {
		return field(Class.forName("lol.realcat.simpleclient.ui.Wardrobe"), "thrown").get(field(MenuScreen.class, "wardrobe").get(mc.screen));
	}

	/** Throws you around in the menu and in the world, with a picture every few ticks. */
	private static void throwing() {
		step(0, () -> {
			for (Module m : Modules.ALL) m.reset();
			var worn = SimpleClient.profiles.cosmetics;
			worn.put(Slot.CAPE.name(), "cat_face");
			worn.put(Slot.HAT.name(), "calico_ears");
			worn.put(Slot.FACE.name(), "cat_mouth");
			worn.put(Slot.TAIL.name(), "tabby");
			mc.options.perspective = 0;
			mc.openScreen(new MenuScreen(null));
			set("page", "Wardrobe");
		});
		shot("t1-stage");
		step(0, () -> {
			int split = get("split"), right = get("px") + get("pw");
			click((split + right) / 2, get("bottom") - 130);
			var body = (lol.realcat.simpleclient.fx.Ragdoll) thrown();
			check(body != null, "clicking yourself in the wardrobe picks you up");
			if (body == null) return;
			body.vx = -13;
			body.vy = 11;
			body.letGo();
		});
		for (int i = 0; i < 6; i++) {
			int n = i;
			step(4, () -> Screenshot.take(mc.gameDir, "t2-menu-" + n + ".png", mc.width, mc.height, mc.getRenderTarget()));
		}
		step(140, () -> check(thrown() == null, "you land back on the stage"));
		shot("t3-back");
		step(0, () -> {
			mc.openScreen(null);
			mc.player.pitch = 12;
			Modules.MINI_YOU.setEnabled(true);
		});
		step(30, () -> check(mini() != null && mini().state == lol.realcat.simpleclient.fx.Ragdoll.State.STANDING, "Mini You shows up"));
		step(0, () -> {
			mc.options.perspective = 1;
			mc.player.pitch = 20;
		});
		shot("t4-mini");
		step(0, () -> {
			mc.options.perspective = 0;
			mc.player.pitch = -5;
			heldKey = Modules.MINI_YOU.key;
		});
		step(12, () -> check(mini().state == lol.realcat.simpleclient.fx.Ragdoll.State.HELD, "holding the key grabs it"));
		shot("t5-held");
		step(0, () -> {
			heldKey = 0;
			Modules.MINI_POWER.set(120.0);
		});
		for (int i = 0; i < 8; i++) {
			int n = i;
			step(4, () -> Screenshot.take(mc.gameDir, "t6-throw-" + n + ".png", mc.width, mc.height, mc.getRenderTarget()));
		}
		step(130, () -> check(mini().state == lol.realcat.simpleclient.fx.Ragdoll.State.STANDING && Math.hypot(mini().x - mc.player.x, mini().z - mc.player.z) < 4, "Mini You gets up and walks back"));
		wear(Slot.TAIL, "tabby");
		outfit("t7-calico", 1, "yarn", "calico_ears", "cat_mouth", "", "hearts", "ginger_cat");
		wear(Slot.TAIL, "kitsune");
		outfit("t7-kitsune", 1, "", "fox_ears", "cat_mouth", "", "fireflies", "red_panda");
		wear(Slot.TAIL, "dragon");
		outfit("t7-dragon", 1, "", "horns", "eyepatch", "mecha", "flames", "owl");
		wear(Slot.TAIL, "rainbow");
		outfit("t7-ribbon-front", 2, "cat_face", "ribbon_ears", "cat_mouth", "", "circle", "duckling");
		wear(Slot.TAIL, "fox");
		outfit("t7-neon-front", 2, "synthwave", "neon_ears", "star_eyes", "", "circle", "owl");
		step(0, () -> Modules.MINI_YOU.reset());
		step(3, () -> check(mini() == null, "turning Mini You off removes it"));
	}

	/** A picture every tick of one throw in the menu and one in the world, for the README. */
	private static void film() {
		step(0, () -> {
			for (Module m : Modules.ALL) m.reset();
			Modules.PET_TALK.setEnabled(false);
			mc.options.perspective = 0;
		});
		wear(Slot.TAIL, "tabby");
		outfit("f-ready", 0, "cat_face", "calico_ears", "cat_mouth", "", "", "");
		step(0, () -> {
			mc.openScreen(new MenuScreen(null));
			set("page", "Wardrobe");
		});
		step(20, () -> {
			click((get("split") + get("px") + get("pw")) / 2, get("bottom") - 130);
			var body = (lol.realcat.simpleclient.fx.Ragdoll) thrown();
			body.vx = -11;
			body.vy = 10;
			body.letGo();
		});
		for (int i = 0; i < 95; i++) frame("f1-", i);
		step(0, () -> {
			mc.openScreen(null);
			mc.player.pitch = 12;
			Modules.MINI_YOU.setEnabled(true);
		});
		step(40, () -> heldKey = Modules.MINI_YOU.key);
		step(12, () -> mc.player.pitch = -35);
		step(4, () -> {
			heldKey = 0;
			Modules.MINI_POWER.set(80.0);
		});
		step(2, () -> mc.player.pitch = 14);
		for (int i = 0; i < 100; i++) frame("f2-", i);
	}

	private static void frame(String name, int i) {
		step(1, () -> Screenshot.take(mc.gameDir, name + String.format("%03d", i) + ".png", mc.width, mc.height, mc.getRenderTarget()));
	}

	private static void wear(Slot slot, String id) {
		step(0, () -> SimpleClient.profiles.cosmetics.put(slot.name(), id));
	}

	private static lol.realcat.simpleclient.fx.Ragdoll mini() throws ReflectiveOperationException {
		return (lol.realcat.simpleclient.fx.Ragdoll) field(lol.realcat.simpleclient.fx.MiniYou.class, "body").get(null);
	}

	/** Everything that only changes how the world looks. */
	private static void visuals() {
		step(0, () -> {
			for (Module m : Modules.ALL) m.reset();
			undress();
			mc.options.perspective = 0;
			mc.player.pitch = 0;
			Modules.LYRICS.setEnabled(true);
			Modules.LYRICS_PILL.setEnabled(true);
			Modules.PET_TALK.setEnabled(false);
			fakeSong(30);
		});
		step(40, () -> {});
		shot("v1-lyrics");
		step(0, () -> fakeSong(33));
		step(45, () -> {});
		shot("v1-lyrics-long");
		step(0, () -> {
			fakeSong(39);
			mc.options.perspective = 2;
			Modules.LYRICS_PLACE.set("Above your head");
			SimpleClient.profiles.cosmetics.put(Slot.HAT.name(), "cat_ears");
			SimpleClient.profiles.cosmetics.put(Slot.CAPE.name(), "sakura");
		});
		step(35, () -> {});
		shot("v2-lyrics-head");
		step(0, () -> {
			mc.options.perspective = 0;
			Modules.LYRICS_PLACE.set("In front of you");
			fakeSong(46);
		});
		step(30, () -> {});
		shot("v3-song-title");
		step(0, () -> {
			for (Module m : List.of(Modules.LYRICS, Modules.LYRICS_PILL)) m.reset();
			heldKey = Modules.EMOTES.key;
			SimpleClient.onKey(Modules.EMOTES.key);
			check(mc.screen instanceof lol.realcat.simpleclient.ui.EmoteWheel, "the emote key opens the wheel");
		});
		shot("v4-emote-wheel");
		step(0, () -> {
			field(lol.realcat.simpleclient.ui.EmoteWheel.class, "picked").set(mc.screen, lol.realcat.simpleclient.fx.Emotes.Emote.WAVE);
			heldKey = 0;
		});
		step(3, () -> check(mc.screen == null && (lol.realcat.simpleclient.fx.Emotes.playing() == null || mc.options.perspective == 2), "letting go closes the wheel"));
		step(0, () -> {
			var wheel = lol.realcat.simpleclient.ui.EmoteWheel.class;
			field(wheel, "page").setInt(null, 1);
			heldKey = Modules.EMOTES.key;
			SimpleClient.onKey(Modules.EMOTES.key);
		});
		shot("v4-emote-wheel-2");
		step(0, () -> {
			field(lol.realcat.simpleclient.ui.EmoteWheel.class, "page").setInt(null, 0);
			heldKey = 0;
			mc.openScreen(null);
		});
		for (var e : lol.realcat.simpleclient.fx.Emotes.Emote.values()) {
			step(0, () -> lol.realcat.simpleclient.fx.Emotes.play(mc, e));
			step(e == lol.realcat.simpleclient.fx.Emotes.Emote.BACKFLIP ? 6 : 14, () -> Screenshot.take(mc.gameDir, "v5-" + e.name().toLowerCase(Locale.ROOT) + ".png", mc.width, mc.height, mc.getRenderTarget()));
		}
		step(0, () -> {
			check(lol.realcat.simpleclient.fx.Emotes.playing() != null, "an emote keeps playing");
			press(mc.options.forwardKey.getKeyCode(), true);
		});
		step(5, () -> check(lol.realcat.simpleclient.fx.Emotes.playing() == null && mc.options.perspective == 0, "walking stops the emote and turns the camera back"));
		step(0, () -> {
			mc.options.perspective = 1;
			mc.player.pitch = 25;
			Modules.TRAIL.setEnabled(true);
			Modules.TRAIL_COLOR.set("Chroma");
			Modules.JUMP_RINGS.setEnabled(true);
			mc.player.setSprinting(true);
		});
		step(20, () -> mc.player.jump());
		step(5, () -> Screenshot.take(mc.gameDir, "v6-trail-jump.png", mc.width, mc.height, mc.getRenderTarget()));
		step(11, () -> Screenshot.take(mc.gameDir, "v6-trail-land.png", mc.width, mc.height, mc.getRenderTarget()));
		step(0, () -> {
			press(mc.options.forwardKey.getKeyCode(), false);
			mc.options.perspective = 0;
			mc.player.pitch = -12;
			Modules.SHOT_TRAILS.setEnabled(true);
			// The walk ends at a random spot, and a snowball that hits a tree at once has no trail.
			for (int x = -7; x <= 7; x++) for (int y = 0; y < 8; y++) for (int z = -7; z <= 7; z++) mc.getServer().worlds[0].setBlockState(new net.minecraft.util.math.BlockPos(mc.player).add(x, y, z), net.minecraft.block.Blocks.AIR.defaultState());
			mc.getServer().getPlayerManager().get(mc.player.getName()).inventory.addItem(new net.minecraft.item.ItemStack(net.minecraft.item.Items.SNOWBALL, 16));
		});
		step(30, () -> {
			mc.player.inventory.selectedSlot = 0;
			press(mc.options.useKey.getKeyCode(), true);
		});
		step(14, () -> Screenshot.take(mc.gameDir, "v7-shots.png", mc.width, mc.height, mc.getRenderTarget()));
		step(0, () -> {
			press(mc.options.useKey.getKeyCode(), false);
			check(((java.util.Map<?, ?>) field(Class.forName("lol.realcat.simpleclient.fx.Trails"), "SHOTS").get(null)).size() > 0, "your own snowballs get trails");
			Modules.SPARKLES.setEnabled(true);
			Modules.SKY.setEnabled(true);
		});
		String[] skies = {"Galaxy", "Aurora", "Sunset", "Candy"}, kinds = {"Fireflies", "Stars", "Petals", "Bubbles"};
		for (int i = 0; i < 4; i++) {
			int k = i;
			step(0, () -> {
				Modules.SKY_KIND.set(skies[k]);
				Modules.SPARKLE_KIND.set(kinds[k]);
				mc.player.pitch = -22;
			});
			step(20, () -> {});
			shot("v8-" + skies[i].toLowerCase(Locale.ROOT));
		}
		step(0, () -> {
			mc.player.pitch = 40;
			Modules.SPARKLES.reset();
			Modules.SKY.reset();
			Modules.ITEM_PHYSICS.setEnabled(true);
			var world = mc.getServer().worlds[0];
			var me = mc.getServer().getPlayerManager().get(mc.player.getName());
			double a = Math.toRadians(mc.player.yaw);
			var items = List.of(new net.minecraft.item.ItemStack(net.minecraft.item.Items.DIAMOND_SWORD), new net.minecraft.item.ItemStack(net.minecraft.item.Items.APPLE), new net.minecraft.item.ItemStack(net.minecraft.block.Blocks.TNT), new net.minecraft.item.ItemStack(net.minecraft.item.Items.DIAMOND, 5));
			for (int i = 0; i < items.size(); i++) {
				var item = new net.minecraft.entity.ItemEntity(world, me.x - Math.sin(a) * (1.9 + i * 0.35) - Math.cos(a) * i * 0.25, me.y + 1.2, me.z + Math.cos(a) * (1.9 + i * 0.35) - Math.sin(a) * i * 0.25, items.get(i));
				item.velocityX = item.velocityZ = 0;
				item.setPickUpDelay(200);
				world.addEntity(item);
			}
			me.inventory.items[1] = new net.minecraft.item.ItemStack(net.minecraft.item.Items.DIAMOND_SWORD);
		});
		step(30, () -> mc.player.inventory.selectedSlot = 1);
		step(15, () -> {});
		shot("v9-items");
		step(0, () -> {
			mc.player.pitch = 5;
			Modules.HAND_VIEW.setEnabled(true);
			Modules.HAND_SIZE.set(60.0);
			Modules.HAND_X.set(-20.0);
			Modules.CLICK_PULSE.setEnabled(true);
			Modules.HIT_SOUND.setEnabled(true);
		});
		step(10, () -> SimpleClient.onKey(mc.options.attackKey.getKeyCode()));
		step(2, () -> Screenshot.take(mc.gameDir, "v10-hand-pulse.png", mc.width, mc.height, mc.getRenderTarget()));
		step(0, () -> {
			Modules.HAND_VIEW.reset();
			Modules.MOTION_BLUR.setEnabled(true);
			Modules.BLUR_AMOUNT.set(90.0);
		});
		for (int i = 0; i < 12; i++) step(1, () -> mc.player.yaw += 9);
		step(0, () -> Screenshot.take(mc.gameDir, "v11-blur.png", mc.width, mc.height, mc.getRenderTarget()));
		step(0, () -> {
			Modules.STRETCH.setEnabled(true);
		});
		shot("v12-stretch");
		step(0, () -> {
			for (Module m : Modules.ALL) m.reset();
			mc.options.perspective = 1;
			mc.player.pitch = 18;
			SimpleClient.profiles.cosmetics.put(Slot.PET.name(), "ginger_cat");
			SimpleClient.profiles.cosmetics.put(Slot.AURA.name(), "coins");
		});
		step(50, () -> lol.realcat.simpleclient.cosmetics.PetFollower.cheer());
		shot("v13-pet-coins");
		for (Module.Category c : List.of(Module.Category.FUN, Module.Category.VISUAL, Module.Category.PVP)) {
			step(0, () -> {
				mc.openScreen(new MenuScreen(null));
				set("page", "Mods");
				set("filter", c);
				set("picked", c == Module.Category.FUN ? Modules.LYRICS : c == Module.Category.VISUAL ? Modules.HAND_VIEW : Modules.HIT_SOUND);
			});
			shot("v14-menu-" + c.name().toLowerCase(Locale.ROOT));
		}
		step(0, () -> {
			set("filter", null);
			mc.openScreen(null);
		});
	}

	static void allVisuals(boolean on) {
		for (Module m : List.of(Modules.LYRICS, Modules.LYRICS_PILL, Modules.TRAIL, Modules.SHOT_TRAILS, Modules.JUMP_RINGS, Modules.SPARKLES, Modules.SKY, Modules.PET_TALK, Modules.ITEM_PHYSICS, Modules.HAND_VIEW, Modules.MOTION_BLUR, Modules.STRETCH, Modules.CLICK_PULSE, Modules.HIT_SOUND, Modules.MINI_YOU)) m.setEnabled(on);
		if (on) fakeSong(30 + System.nanoTime() / 1e9 % 10);
	}

	/** The most there can be on screen at once. */
	static void everything() {
		allVisuals(true);
		dressUp();
		lol.realcat.simpleclient.fx.Emotes.play(mc, lol.realcat.simpleclient.fx.Emotes.Emote.GUITAR);
	}

	static void nothing() {
		allVisuals(false);
		undress();
		lol.realcat.simpleclient.fx.Emotes.stop(mc);
		mc.options.perspective = 1;
	}

	static void one(String id, boolean on) {
		Modules.ALL.stream().filter(m -> m.id.equals(id)).forEach(m -> m.setEnabled(on));
		if (on && id.startsWith("lyrics")) fakeSong(30 + System.nanoTime() / 1e9 % 10);
	}

	/** What the game itself logged as chat, so this only passes once a message has been to the server and back. */
	private static int said(String line) throws java.io.IOException {
		int count = 0;
		for (String l : java.nio.file.Files.readAllLines(java.nio.file.Path.of("logs/latest.log"), java.nio.charset.StandardCharsets.UTF_8)) if (l.contains("[CHAT] ") && l.endsWith("<" + mc.player.getName() + "> " + line)) count++;
		return count;
	}

	static void announce(String line) {
		mc.getServer().getPlayerManager().sendSystemMessage(new net.minecraft.text.LiteralText(line));
	}

	private static void chat() {
		step(0, () -> {
			mc.openScreen(null);
			mc.options.perspective = 0;
			Modules.KILL_SAY.setEnabled(true);
			Modules.KILL_MOBS.set(true);
			Modules.KILL_LINES.set("rip {victim} :3");
			Modules.KILL_DELAY.set(0.5);
			Modules.GG_DELAY.set(0.5);
			for (Module m : List.of(Modules.HIT_MARKER, Modules.HIT_PARTICLES, Modules.HIT_COLOR, Modules.CHAT_TIME, Modules.BLOCK_OUTLINE)) m.setEnabled(true);
			Modules.HURT_TINT.set("Aqua");
			Modules.OUTLINE_COLOR.set("Peach");
			var world = mc.getServer().worlds[0];
			for (int i = 0; i < 2; i++) {
				var pig = new net.minecraft.entity.living.mob.passive.animal.PigEntity(world);
				double a = Math.toRadians(mc.player.yaw);
				pig.setPositionAndAngles(mc.player.x - Math.sin(a) * 2.5 + i * 0.9, mc.player.y + 0.5, mc.player.z + Math.cos(a) * 2.5, 0, 0);
				pig.setHealth(i == 0 ? 1 : 10);
				world.addEntity(pig);
			}
		});
		step(15, () -> {
			var pigs = mc.world.getEntities().stream().filter(e -> e instanceof net.minecraft.entity.living.mob.passive.animal.PigEntity && e.distanceTo(mc.player) < 6)
					.sorted(java.util.Comparator.comparingInt(e -> e.getNetworkId())).toList();
			check(pigs.size() >= 2, "the test pigs arrive");
			for (var pig : List.of(pigs.get(pigs.size() - 1), pigs.get(pigs.size() - 2))) {
				mc.crosshairTarget = new net.minecraft.world.HitResult(pig, mc.player.getEyePosition(1));
				mc.interactionManager.attackEntity(mc.player, pig);
			}
		});
		step(2, () -> Screenshot.take(mc.gameDir, "17-hit.png", mc.width, mc.height, mc.getRenderTarget()));
		step(4, () -> Screenshot.take(mc.gameDir, "18-kill.png", mc.width, mc.height, mc.getRenderTarget()));
		step(40, () -> check(said("rip Pig :3") == 1, "Kill Say answers a real kill, once"));
		step(0, () -> {
			var victim = new net.minecraft.client.entity.living.player.RemoteClientPlayerEntity(mc.world, new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "Tester"));
			victim.setPositionAndAngles(mc.player.x, mc.player.y, mc.player.z + 4, 0, 0);
			Combat.onAttack(victim);
			announce("\u00a7cTester \u00a77was knocked into the void by \u00a7a" + mc.player.getName() + "\u00a77. \u00a7b\u00a7lFINAL KILL!");
		});
		step(80, () -> check(said("rip Tester :3") == 1, "Kill Say reads the server's kill message"));
		step(0, () -> {
			Combat.onAttack(new net.minecraft.client.entity.living.player.RemoteClientPlayerEntity(mc.world, new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "Stolen")));
			announce("Stolen was slain by Somebody");
			announce("<Fake> Winner: nobody, game over");
		});
		step(80, () -> {
			check(said("rip Stolen :3") == 0, "no message when someone else gets the kill");
			check(said("gg") == 0, "a player can't trigger Auto GG");
			mc.getServer().getPlayerManager().sendPacket(new net.minecraft.network.packet.s2c.play.TitlesS2CPacket(net.minecraft.network.packet.s2c.play.TitlesS2CPacket.Type.TITLE, new net.minecraft.text.LiteralText("\u00a76\u00a7lVICTORY!")));
			announce("                Winner: \u00a7aTester");
		});
		step(90, () -> check(said("gg") == 1, "Auto GG answers the end of a game, once"));
		shot("19-chat");
		step(0, () -> {
			Modules.TIME_CHANGER.setEnabled(true);
			float evening = mc.world.getTimeOfDay(1);
			long real = mc.getServer().worlds[0].getTimeOfDay();
			check(evening > 0.2 && evening < 0.3 && real % 24000 < 12000, "Time Changer shows evening while the server stays at day");
			mc.world.setRain(1);
			check(mc.world.getRain(1) == 1, "rain shows normally");
			Modules.CLEAR_WEATHER.setEnabled(true);
			check(mc.world.getRain(1) == 0, "Clear Weather hides rain");
			mc.world.setRain(0);
			for (String id : List.of("speed", "direction", "playtime", "memory", "healing", "coords", "clock")) Modules.ALL.stream().filter(m -> m.id.equals(id)).forEach(m -> m.setEnabled(true));
			mc.player.pitch = 35;
		});
		step(20, () -> {});
		shot("20-evening");
		step(0, () -> {
			for (Module m : Modules.ALL) m.reset();
			mc.player.pitch = 8;
		});
	}

	private static void outfit(String name, int view, String cape, String hat, String face, String wings, String aura, String pet) {
		step(0, () -> {
			var worn = SimpleClient.profiles.cosmetics;
			worn.put(Slot.CAPE.name(), cape);
			worn.put(Slot.HAT.name(), hat);
			worn.put(Slot.FACE.name(), face);
			worn.put(Slot.AURA.name(), aura);
			if (wings != null) worn.put(Slot.WINGS.name(), wings);
			worn.put(Slot.PET.name(), pet);
			mc.options.perspective = view;
		});
		step(25, () -> {});
		shot(name);
	}

	static void set(String field, Object value) throws ReflectiveOperationException {
		field(MenuScreen.class, field).set(null, value);
	}

	private static int get(String field) throws ReflectiveOperationException {
		return field(MenuScreen.class, field).getInt(mc.screen);
	}

	static java.lang.reflect.Field field(Class<?> in, String name) throws ReflectiveOperationException {
		var f = in.getDeclaredField(name);
		f.setAccessible(true);
		return f;
	}

	private static void click(int x, int y) throws ReflectiveOperationException {
		// Looked up by shape: method names are different in the installed client.
		var m = Arrays.stream(MenuScreen.class.getDeclaredMethods())
				.filter(c -> Arrays.equals(c.getParameterTypes(), new Class<?>[] {int.class, int.class, int.class})).findFirst().orElseThrow();
		m.setAccessible(true);
		m.invoke(mc.screen, x, y, 0);
	}

	static void dressUp() {
		for (Slot s : Slot.values()) SimpleClient.profiles.cosmetics.put(s.name(), Cosmetics.in(s).getFirst().id());
	}

	static void undress() {
		for (Slot s : Slot.values()) SimpleClient.profiles.cosmetics.remove(s.name());
	}

	static void menu(String tab) {
		try {
			mc.openScreen(new MenuScreen(null));
			set("page", tab);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	static void boost() {
		step(0, () -> Modules.BOOST.setEnabled(true));
		step(60, () -> {});
	}

	static void unboost() {
		step(0, () -> Modules.BOOST.setEnabled(false));
	}
}
