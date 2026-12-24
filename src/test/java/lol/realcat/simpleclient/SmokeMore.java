package lol.realcat.simpleclient;

import static lol.realcat.simpleclient.Bench.*;
import static lol.realcat.simpleclient.Smoke.*;

import java.util.List;
import java.util.Set;
import lol.realcat.simpleclient.cosmetics.Cosmetics.Slot;
import lol.realcat.simpleclient.fx.Emotes;
import lol.realcat.simpleclient.fx.Party;
import lol.realcat.simpleclient.ui.MenuScreen;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screen.menu.multiplayer.DisconnectedScreen;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.LiteralText;

/** The features of 0.8.0. */
final class SmokeMore {
	private static final Minecraft mc = Minecraft.getInstance();
	static final List<String> LINES = List.of("arrows", "blocks", "pearls", "resources", "bow", "food", "movement", "low_fps", "tps", "players", "looking_at", "xp", "distance", "angles", "nether", "light", "weather", "date", "packs", "bests", "countdown", "custom_text",
			"inventory", "compass", "fps_graph", "mouse_strokes");
	private static double before;

	private static net.minecraft.server.entity.living.player.ServerPlayerEntity me() {
		return mc.getServer().getPlayerManager().get(mc.player.getName());
	}

	private static void give(int slot, Item item, int size) {
		me().inventory.items[slot] = new ItemStack(item, size);
	}

	private static HudModule hud(String id) {
		return Modules.HUD.stream().filter(h -> h.id.equals(id)).findFirst().orElseThrow();
	}

	@SuppressWarnings("unchecked")
	private static List<String> lines(String id) throws ReflectiveOperationException {
		return (List<String>) field(TextHud.class, "lines").get(hud(id));
	}

	private static void now(String name) {
		Screenshot.take(mc.gameDir, name + ".png", mc.width, mc.height, mc.getRenderTarget());
	}

	private static void put(double ahead, double side, ItemStack stack) {
		double a = Math.toRadians(mc.player.yaw);
		var item = new ItemEntity(mc.getServer().worlds[0], mc.player.x - Math.sin(a) * ahead + Math.cos(a) * side, mc.player.y + 0.6, mc.player.z + Math.cos(a) * ahead + Math.sin(a) * side, stack);
		item.velocityX = item.velocityZ = 0;
		item.setPickUpDelay(400);
		mc.getServer().worlds[0].addEntity(item);
	}

	/** Everything new that draws or runs all the time, all at once. */
	static void all(boolean on) {
		if (!on) {
			for (Module m : Modules.ALL) m.reset();
			return;
		}
		for (String id : LINES) one(id, true);
		for (Module m : List.of(Modules.MOOD, Modules.BARS, Modules.FOOTPRINTS, Modules.LIGHT_HAT, Modules.CHUNK_BORDERS, Modules.ITEM_LABELS, Modules.NICK_HIDER, Modules.FRIENDS, Modules.CLEAN_NAMES, Modules.CHAT_BACK, Modules.SMOOTH_HOTBAR,
				Modules.HIDE_WORDS, Modules.HIGHLIGHT, Modules.BREAKS, Modules.PET_NAME, Modules.STEADY_CAMERA)) m.setEnabled(true);
	}

	/** Three places around you, for the cost of drawing them. */
	static void places() {
		for (var p : List.copyOf(Waypoints.here())) Waypoints.remove(p);
		for (int i = 0; i < 3; i++) mark("Place " + i, 25, i * 14 - 14);
	}

	/** Saves a place that far in front of you and to your right. */
	private static void mark(String name, double ahead, double right) {
		double a = Math.toRadians(mc.player.yaw), x = mc.player.x, z = mc.player.z;
		mc.player.x += -Math.sin(a) * ahead - Math.cos(a) * right;
		mc.player.z += Math.cos(a) * ahead - Math.sin(a) * right;
		Waypoints.add(name);
		mc.player.x = x;
		mc.player.z = z;
	}

	static void steps() {
		step(0, () -> {
			for (var p : List.copyOf(Waypoints.here())) Waypoints.remove(p);
			for (Module m : Modules.ALL) m.reset();
			undress();
			look(0, 40);
			give(0, Items.BOW, 1);
			give(1, Items.COOKED_BEEF, 20);
			me().inventory.items[2] = new ItemStack(Blocks.WOOL, 64);
			give(3, Items.DIAMOND_SWORD, 1);
			give(9, Items.ARROW, 64);
			give(10, Items.ARROW, 30);
			give(12, Items.ENDER_PEARL, 16);
			give(13, Items.IRON_INGOT, 48);
			give(14, Items.GOLD_INGOT, 12);
			give(15, Items.DIAMOND, 1);
			me().inventory.items[20] = new ItemStack(Blocks.WOOL, 32);
			mc.player.inventory.selectedSlot = 0;
			for (String id : LINES) one(id, true);
		});
		step(90, () -> {
			check(lines("arrows").equals(List.of("94 arrows")), "Arrow Counter: " + lines("arrows"));
			check(lines("pearls").equals(List.of("16 pearls")), "Pearl Counter: " + lines("pearls"));
			check(lines("resources").equals(List.of("48 iron", "12 gold", "1 diamond")), "Resource Counter: " + lines("resources"));
			// Packs, movement, food and blocks have nothing to say right now.
			Set<String> quiet = Set.of("bow", "packs", "movement", "food", "blocks");
			for (String id : LINES) if (hud(id) instanceof TextHud && !quiet.contains(id)) check(!lines(id).isEmpty(), id + " says something: " + lines(id));
			double tps = Double.parseDouble(lines("tps").getFirst().split(" ")[0]);
			check(tps > 15 && tps <= 20, "Server Speed is near 20: " + tps);
			mc.player.inventory.selectedSlot = 1;
			Smoke.press(mc.options.sneakKey.getKeyCode(), true);
		});
		step(10, () -> {
			check(lines("food").equals(List.of("+8 food, +12.8 saturation")), "Food Info: " + lines("food"));
			check(lines("movement").equals(List.of("Sneaking")), "Movement Status: " + lines("movement"));
			mc.player.inventory.selectedSlot = 2;
			Smoke.press(mc.options.sneakKey.getKeyCode(), false);
		});
		step(4, () -> {
			mc.player.inventory.selectedSlot = 0;
			Smoke.press(mc.options.useKey.getKeyCode(), true);
			mc.interactionManager.useItem(mc.player, mc.world, mc.player.getItemInHand());
		});
		step(30, () -> {
			check(lines("bow").equals(List.of("100%")), "Bow Charge: " + lines("bow"));
			Smoke.press(mc.options.useKey.getKeyCode(), false);
			mc.player.inventory.selectedSlot = 2;
		});
		step(4, () -> check(lines("blocks").equals(List.of("96 blocks")), "Block Counter: " + lines("blocks")));
		shot("m01-hud");

		step(0, () -> {
			for (String id : LINES) one(id, false);
			one("compass", true);
			mc.player.pitch = 4;
			int had = Waypoints.here().size();
			SimpleClient.onKey(Modules.WAYPOINTS.key);
			check(Waypoints.here().size() == had + 1 && Toasts.text().endsWith("saved"), "the Waypoints key saves a place: " + Toasts.text());
			mc.player.x += 7;
			Waypoints.add("Base");
			mc.player.x -= 7;
			check(java.nio.file.Files.readString(SimpleClient.folder.resolve("waypoints.json")).contains("Base"), "waypoints are saved right away");
			var file = SimpleClient.folder.resolve("waypoints.json");
			var points = List.copyOf(Waypoints.here());
			Waypoints.load(file);
			check(Waypoints.here().equals(points), "and come back the same");
			// A few steps away on solid ground, looking back at it.
			var from = new net.minecraft.util.math.BlockPos(mc.player);
			for (int i = 0; i < 64; i++) {
				double a = i * Math.PI / 8;
				var to = mc.world.getHeight(from.add((int) (Math.cos(a) * (8 + i / 8)), 0, (int) (Math.sin(a) * (8 + i / 8))));
				if (Math.abs(to.getY() - from.getY()) > 2 || !mc.world.getBlockState(to.down()).getBlock().getMaterial().blocksMovement() || mc.world.getBlockState(to).getBlock().getMaterial().isLiquid()) continue;
				me().networkHandler.teleport(to.getX() + 0.5, to.getY() + 0.2, to.getZ() + 0.5, (float) Math.toDegrees(Math.atan2(-(from.getX() - to.getX()), from.getZ() - to.getZ())), 0);
				break;
			}
		});
		step(40, () -> {
			mark("Village", 60, -34);
			mark("Mine", 26, 9);
			mark("Home", 90, 44);
		});
		shot("m02-waypoints");
		step(0, () -> menu("Waypoints"));
		shot("m03-waypoint-page");
		step(0, () -> {
			menu("Mods");
			set("filter", Module.Category.TOOLS);
		});
		shot("m04-tools");
		step(0, () -> {
			set("filter", null);
			mc.openScreen(null);
			Modules.CHUNK_BORDERS.setEnabled(true);
		});
		shot("m05-chunk");

		step(0, () -> {
			Modules.CHUNK_BORDERS.reset();
			// Out of the way of the other pictures.
			for (var p : List.copyOf(Waypoints.here())) Waypoints.remove(p);
			one("compass", false);
			Modules.FULLBRIGHT.key = org.lwjgl.input.Keyboard.KEY_J;
			SimpleClient.onKey(org.lwjgl.input.Keyboard.KEY_J);
			check(Toasts.text().equals("Fullbright off"), "Key Notes says what a key did: " + Toasts.text());
			Modules.FULLBRIGHT.reset();
			Modules.HIDE_WORDS.setEnabled(true);
			Modules.HIDE_LIST.set("free ranks");
			Modules.HIGHLIGHT.setEnabled(true);
			announce("Get FREE RANKS now");
			announce("anyone for a duel?");
			announce("a plain and very long line of chat that has to be spread over more than one row, because it just goes on and on and on until it ends");
		});
		step(12, () -> {
			check(chatLines("FREE RANKS") == 0, "Chat Filter hides a line");
			check(chatLines("\u00a7ranyone for a duel?") == 1, "Highlight Words marks a line");
			mc.openScreen(new net.minecraft.client.gui.screen.game.ChatScreen());
		});
		step(4, () -> {
			int k = new net.minecraft.client.render.Window(mc).getScale();
			ChatTools.pointed = null;
			mc.gui.getChat().getMessageAt(12 * k, 31 * k);
			check(ChatTools.pointed != null, "Copy Chat finds the line under the mouse");
			var all = ((lol.realcat.simpleclient.mixin.ChatGuiAccess) mc.gui.getChat()).simpleclient$messages();
			String copied = ChatTools.pointed == null ? "" : ChatTools.whole(ChatTools.pointed, all);
			check(copied.startsWith("a plain and very") && copied.endsWith("until it ends"), "and takes the whole message: " + copied);
			mc.screen.sendChatMessage(":shrug: hi :nope:");
			mc.openScreen(null);
		});
		step(20, () -> {
			check(chatLines("\u30c4") == 1 && chatLines("hi :nope:") == 1, "Chat Faces swaps what it knows");
			Modules.NICK_HIDER.setEnabled(true);
			check(mc.textRenderer.getWidth(mc.player.getName()) == mc.textRenderer.getWidth("You"), "Nick Hider swaps your name");
			Modules.FRIEND_LIST.set("bob, " + mc.player.getName().toUpperCase(java.util.Locale.ROOT));
			var info = mc.getNetworkHandler().getOnlinePlayer(mc.player.getUuid());
			check(mc.gui.getPlayerTabOverlay().getDisplayName(info).contains("\u2605"), "Friends get a star in the player list");
			Modules.SMOOTH_CHAT.setEnabled(false);
			Modules.CHAT_BACK.setEnabled(true);
			Modules.OWN_NAME.setEnabled(true);
			look(2, 10);
		});
		shot("m06-chat-nick-friend");

		step(0, () -> {
			for (Module m : Modules.ALL) m.reset();
			SimpleClient.profiles.cosmetics.put(Slot.PET.name(), "calico_cat");
			look(0, 25);
			me().setHealth(3);
			put(2.6, -0.8, new ItemStack(Items.DIAMOND, 5));
			put(2.6, 0.9, new ItemStack(Items.GOLDEN_APPLE, 1, 1));
			Modules.ITEM_LABELS.setEnabled(true);
		});
		step(30, () -> check(mc.player.getHealth() == 3, "the test player is hurt: " + mc.player.getHealth()));
		shot("m07-low-health-labels");
		step(0, () -> {
			check(field(Class.forName("lol.realcat.simpleclient.fx.Places"), "labels").getInt(null) == 2, "two dropped items get their names");
			me().setHealth(20);
			Modules.ITEM_LABELS.reset();
			Modules.MOOD.setEnabled(true);
			Modules.BARS.setEnabled(true);
			mc.player.pitch = 2;
		});
		shot("m08-mood-bars");
		for (String mood : List.of("Cool", "Rose", "Dusk", "Bright")) {
			step(0, () -> Modules.MOOD_KIND.set(mood));
			step(5, () -> now("m08-" + mood.toLowerCase()));
		}

		step(0, () -> {
			Modules.MOOD.reset();
			Modules.BARS.reset();
			Modules.HIT_WORDS.setEnabled(true);
			Modules.PET_NAME.setEnabled(true);
			var pig = new net.minecraft.entity.living.mob.passive.animal.PigEntity(mc.world);
			double a = Math.toRadians(mc.player.yaw);
			pig.setPositionAndAngles(mc.player.x - Math.sin(a) * 3, mc.player.y, mc.player.z + Math.cos(a) * 3, 0, 0);
			mc.crosshairTarget = new net.minecraft.world.HitResult(pig, new net.minecraft.util.math.Vec3d(pig.x, pig.y + 1.2, pig.z));
			Combat.onAttack(pig);
			Party.confetti(pig.x + 1, pig.y + 0.5, pig.z + 1);
			Party.firework(pig.x - 3, pig.y + 3, pig.z + 4);
		});
		step(5, () -> now("m09-party"));
		step(60, () -> {
			check(((List<?>) field(Party.class, "WORDS").get(null)).isEmpty() && ((List<?>) field(Party.class, "BITS").get(null)).isEmpty(), "confetti and words go away again");
			announce("Winner: Tester");
		});
		step(20, () -> check(!((List<?>) field(Party.class, "BITS").get(null)).isEmpty(), "fireworks when a game ends"));

		step(0, () -> {
			for (Module m : Modules.ALL) m.reset();
			me().inventory.armor[2] = new ItemStack(Items.IRON_CHESTPLATE);
			Modules.FOOTPRINTS.setEnabled(true);
			Modules.LIGHT_HAT.setEnabled(true);
			look(1, 35);
			Smoke.press(mc.options.forwardKey.getKeyCode(), true);
		});
		step(30, () -> Smoke.press(mc.options.forwardKey.getKeyCode(), false));
		shot("m10-footprints-hat");
		step(0, () -> {
			Modules.HIDE_ARMOR.setEnabled(true);
			Modules.YOUR_SIZE.setEnabled(true);
			Modules.BODY_SIZE.set(150.0);
			look(2, 10);
		});
		shot("m11-giant");
		step(0, () -> {
			Modules.LIGHT_HAT.reset();
			Modules.BODY_SIZE.set(60.0);
			Modules.UPSIDE_DOWN.set(true);
		});
		shot("m12-upside-down");
		step(0, () -> {
			for (Module m : Modules.ALL) m.reset();
			look(2, 12);
		});
		for (var e : List.of(Emotes.Emote.SALUTE, Emotes.Emote.SHRUG, Emotes.Emote.FACEPALM, Emotes.Emote.ZOMBIE, Emotes.Emote.PUSH_UPS, Emotes.Emote.MEDITATE, Emotes.Emote.RUNNING_MAN, Emotes.Emote.BOW)) {
			step(0, () -> Emotes.play(mc, e));
			step(16, () -> now("m13-" + e.name().toLowerCase()));
		}
		step(0, () -> Emotes.stop(mc));
		for (String hat : List.of("pumpkin", "cone", "cupcake", "graduate", "antennae")) {
			step(0, () -> {
				look(2, 6);
				SimpleClient.profiles.cosmetics.put(Slot.HAT.name(), hat);
			});
			step(8, () -> now("m14-" + hat));
		}
		step(0, () -> {
			undress();
			mc.options.perspective = 1;
			Modules.SKIP_FRONT.setEnabled(true);
		});
		step(2, () -> mc.options.perspective = 2);
		step(2, () -> {
			check(mc.options.perspective == 0, "Skip Front View goes back to first person");
			Modules.SKIP_FRONT.reset();
			Modules.CROSSHAIR.setEnabled(true);
			Modules.CROSS_SIZE.set(6.0);
			Modules.CROSS_SHAPE.set("Circle");
			Smoke.heldKey = Modules.ZOOM.key;
		});
		step(12, () -> {
			before = View.zoom();
			check(View.scroll(120) && View.scroll(120), "the wheel zooms while the key is held");
		});
		step(12, () -> {
			check(View.zoom() > before * 1.4, "and goes further in: " + before + " to " + View.zoom());
			Smoke.heldKey = 0;
			now("m15-circle");
		});
		step(12, () -> {
			check(View.zoom() == 1 && !View.scroll(120), "the wheel is yours again afterwards");
			Modules.CROSS_SHAPE.set("Square");
			Modules.HIDE_THINGS.setEnabled(true);
			var frame = new net.minecraft.entity.decoration.ItemFrameEntity(mc.world);
			check(!mc.getEntityRenderDispatcher().shouldRender(frame, new Everything(), 0, 0, 0), "Hide Things hides item frames");
			Modules.HIDE_THINGS.reset();
			check(mc.world != null, "still in a world");
		});
		step(6, () -> now("m16-square"));
		step(0, () -> {
			Modules.CROSSHAIR.reset();
			Desktop.clipboard = new java.awt.datatransfer.Clipboard("test");
			Modules.COPY_SHOT.setEnabled(true);
			now("m17-copied");
		});
		step(20, () -> {
			var picture = (java.awt.Image) Desktop.clipboard.getData(java.awt.datatransfer.DataFlavor.imageFlavor);
			check(picture.getWidth(null) == mc.width, "Copy Screenshots puts the picture on the clipboard");
			Modules.COPY_SHOT.reset();
			mc.openScreen(new net.minecraft.client.gui.screen.game.inventory.SurvivalInventoryScreen(mc.player));
			Modules.CLEAR_INVENTORY.setEnabled(true);
			var tip = new ItemStack(Items.DIAMOND_SWORD).getTooltip(mc.player, false);
			check(tip.stream().anyMatch(l -> l.contains("1561 of 1561")), "Item Details adds durability: " + tip);
		});
		shot("m18-inventory");
		step(0, () -> {
			Modules.CLEAR_INVENTORY.reset();
			var worn = new ItemStack(Items.IRON_SWORD);
			worn.setDamage(245);
			me().inventory.items[3] = worn;
			mc.openScreen(null);
			mc.player.inventory.selectedSlot = 3;
		});
		step(20, () -> check(Toasts.text().contains("about to break"), "Durability Warning speaks up: " + Toasts.text()));
		step(0, () -> {
			me().inventory.items[3] = null;
			var board = mc.world.getScoreboard();
			var side = board.createObjective("test", net.minecraft.scoreboard.criterion.ScoreboardCriterion.DUMMY);
			side.setDisplayName("\u00a7e\u00a7lSIMPLE WARS");
			for (int i = 1; i < 8; i++) board.getScore("Line number " + i, side).set(i);
			board.setDisplayObjective(1, side);
			Modules.SCORE_SIZE.set(75.0);
			Modules.SCORE_BACK.set(false);
		});
		shot("m19-scoreboard");
		step(0, () -> {
			for (Module m : Modules.ALL) m.reset();
			SimpleClient.lastServer = new ServerListEntry("Test", "localhost:1", false);
			mc.openScreen(new DisconnectedScreen(null, "disconnect.lost", new LiteralText("Test")));
			check(buttons() == 2, "the Reconnect button is there");
		});
		shot("m20-reconnect");
		step(0, () -> {
			mc.openScreen(null);
			SimpleClient.lastServer = null;
			int points = Waypoints.here().size();
			me().takeDamage(net.minecraft.entity.damage.DamageSource.OUT_OF_WORLD, 1000);
			before = points;
		});
		step(30, () -> check(Waypoints.here().size() == before + 1 && Waypoints.here().getLast().name().equals(Waypoints.DEATH), "dying leaves a waypoint"));
	}

	private static final class Everything implements net.minecraft.client.render.Culler {
		@Override
		public boolean isVisible(net.minecraft.util.math.Box box) {
			return true;
		}

		@Override
		public void prepare(double x, double y, double z) {}
	}

	private static int buttons() {
		// Names differ while the game runs, so it's found by what it holds.
		return java.util.Arrays.stream(net.minecraft.client.gui.screen.Screen.class.getDeclaredFields()).filter(f -> f.getType() == List.class).mapToInt(f -> {
			try {
				f.setAccessible(true);
				return (int) ((List<?>) f.get(mc.screen)).stream().filter(b -> b instanceof net.minecraft.client.gui.widget.ButtonWidget).count();
			} catch (IllegalAccessException e) {
				throw new IllegalStateException(e);
			}
		}).sum();
	}
}
