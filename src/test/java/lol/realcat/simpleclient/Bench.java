package lol.realcat.simpleclient;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.gen.WorldGeneratorType;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL33;

/**
 * Runs timed steps inside the real game and measures frame times.
 * `gradlew runSmoke -Pbench=client` and `-Pbench=boost` (max FPS mode) and `-Pbench=vanilla` measure the same world, spot and view.
 * Uses no client classes directly, so it also loads in vanilla.
 */
public final class Bench {
	/** "client", "boost", "vanilla", or null for the full feature test. */
	private static final String MODE = System.getProperty("simpleclient.bench");

	interface Action {
		void run() throws Exception;
	}

	private record Step(int ticks, Action action) {}

	private static final List<Step> STEPS = new ArrayList<>();
	private static final StringBuilder REPORT = new StringBuilder();
	private static final Minecraft mc = Minecraft.getInstance();
	private static int index, waited;
	private static long[] frames = new long[400_000];
	private static int count = -1;
	private static long last, swapStart, swapTime;
	private static final long[] work = new long[400_000], gpu = new long[400_000];
	/** Pairs of graphics card timestamps, read back 16 frames later so asking never makes the game wait. */
	private static int[] queries;
	private static int gpuFrame, gpuCount;

	static void step(int wait, Action action) {
		STEPS.add(new Step(wait, action));
	}

	static void shot(String name) {
		step(12, () -> Screenshot.take(mc.gameDir, name + ".png", mc.width, mc.height, mc.getRenderTarget()));
	}

	static void check(boolean ok, String what) {
		REPORT.append(ok ? "PASS " : "FAIL ").append(what).append('\n');
	}

	static {
		if (MODE == null) Smoke.steps();
		else compare();
		step(5, () -> {
			Files.writeString(Path.of("smoke-report.txt"), REPORT);
			mc.stop();
		});
	}

	private static void compare() {
		step(20, () -> {
			REPORT.append(MODE).append(" on ").append(GL11.glGetString(GL11.GL_RENDERER)).append('\n');
			mc.startGame("bench", "bench", new WorldSettings(1234, WorldSettings.GameMode.SURVIVAL, false, false, WorldGeneratorType.DEFAULT));
		});
		step(200, () -> {
			mc.openScreen(null);
			mc.getServer().worlds[0].setTimeOfDay(1000);
			// Players spawn at a random nearby block, so stand on the same one every time.
			var spot = mc.world.getHeight(mc.world.getSpawnPoint());
			mc.player.setPositionAndAngles(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0, 8);
		});
		if (MODE.equals("boost")) Smoke.boost();
		step(20, Bench::awaitChunks);
		// Argentum only rechecks what is visible when the view changes, one layer at a time, so look around like a player would.
		for (int i = 0; i < 30; i++) {
			float look = i % 2;
			step(4, () -> mc.player.yaw = look);
		}
		step(4, () -> mc.player.yaw = 0);
		step(40, () -> REPORT.append("drawn ").append(mc.worldRenderer.getChunkDebugInfo()).append('\n'));
		if (Boolean.getBoolean("simpleclient.newcost")) {
			step(0, SmokeMore::places);
			cost("all of 0.8.0 at once", 16, () -> SmokeMore.all(true), () -> SmokeMore.all(false));
			cost("all the new HUD parts", 8, () -> SmokeMore.LINES.forEach(id -> Smoke.one(id, true)), () -> SmokeMore.all(false));
			for (String id : List.of("inventory", "compass", "fps_graph", "resources", "custom_text", "waypoints", "nick_hider", "mood")) cost(id, 6, () -> Smoke.one(id, true), () -> Smoke.one(id, false));
			return;
		}
		if (Boolean.getBoolean("simpleclient.fxcost")) {
			cost("every visual at once", 12, () -> Smoke.allVisuals(true), () -> Smoke.allVisuals(false));
			step(0, () -> {
				Smoke.dressUp();
				mc.options.perspective = 1;
			});
			cost("Mini You in one of each cosmetic", 8, () -> Smoke.one("mini_you", true), () -> Smoke.one("mini_you", false));
			cost("every visual, one of each cosmetic, Mini You and an emote", 12, Smoke::everything, Smoke::nothing);
			step(0, () -> {
				Smoke.undress();
				mc.options.perspective = 0;
			});
			for (String id : List.of("lyrics", "lyrics_pill", "sparkles", "sky", "motion_blur")) cost(id, 6, () -> Smoke.one(id, true), () -> Smoke.one(id, false));
			return;
		}
		if (Boolean.getBoolean("simpleclient.cost")) {
			cost("the HUD menu", 12, () -> Smoke.menu("Mods"), () -> mc.openScreen(null));
			cost("the skin menu", 12, () -> Smoke.menu("Skin"), () -> mc.openScreen(null));
			cost("the cosmetics menu", 12, () -> Smoke.menu("Wardrobe"), () -> mc.openScreen(null));
			step(0, () -> {
				mc.openScreen(null);
				mc.options.perspective = 1;
			});
			cost("wearing one of each", 16, Smoke::dressUp, Smoke::undress);
			return;
		}
		bench("looking ahead");
		shot("bench-" + MODE);
		step(0, () -> mc.player.pitch = -90);
		bench("looking at the sky");
		step(0, () -> {
			mc.player.pitch = 8;
			mc.options.perspective = 1;
			if (!MODE.equals("vanilla")) Smoke.dressUp();
		});
		bench("third person" + (MODE.equals("vanilla") ? "" : ", wearing one of everything"));
		shot("bench-worn-" + MODE);
		step(0, () -> {
			mc.options.perspective = 0;
			for (int i = 0; i < 40; i++) {
				var mob = new net.minecraft.entity.living.mob.monster.ZombieEntity(mc.world);
				double x = mc.player.x + i % 8 * 1.5 - 5, z = mc.player.z + 5 + i / 8 * 1.5;
				mob.setPositionAndAngles(x, mc.player.y, z, 180, 0);
				mc.world.addEntity(mob);
			}
		});
		bench("crowd of 40");
		shot("bench-crowd-" + MODE);
		if (MODE.equals("boost")) Smoke.unboost();
	}

	/** Switches something on and off every second within one run, so heat and other programs hit both sides equally. */
	private static void cost(String name, int swaps, Runnable on, Runnable off) {
		List<Long> with = new ArrayList<>(), without = new ArrayList<>(), slow = new ArrayList<>(), fast = new ArrayList<>();
		for (int i = 0; i < swaps; i++) {
			boolean lit = i % 2 == 0;
			step(0, () -> (lit ? on : off).run());
			step(8, () -> count = 0);
			step(14, () -> {
				for (int f = 0; f < count; f++) {
					(lit ? with : without).add(work[f]);
					(lit ? slow : fast).add(frames[f]);
				}
				count = -1;
			});
		}
		step(0, () -> REPORT.append(String.format(Locale.ROOT, "FPS cost of %s: %.0f FPS with, %.0f without. Work per frame %.3f ms with, %.3f ms without%n",
				name, 1e9 / median(slow), 1e9 / median(fast), median(with) / 1e6, median(without) / 1e6)));
	}

	private static double median(List<Long> values) {
		values.sort(null);
		return values.get(values.size() / 2);
	}

	private static int tries;

	/** Repeats until every chunk in range (bar the outermost ring, which may be off by one) has arrived, so no run gets an easier view. Gives up after 25 seconds and says so. */
	private static void awaitChunks() {
		int r = mc.options.viewDistance - 1, loaded = 0, want = (2 * r + 1) * (2 * r + 1);
		int cx = (int) Math.floor(mc.player.x) >> 4, cz = (int) Math.floor(mc.player.z) >> 4;
		for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) if (!mc.world.getChunkAt(cx + x, cz + z).isEmpty()) loaded++;
		if (loaded < want && tries++ < 25) index--;
		else REPORT.append(String.format("chunks loaded: %d of %d after %d s%n", loaded, want, tries));
	}

	private static void bench(String name) {
		step(60, () -> {
			count = gpuCount = 0;
		});
		step(110, () -> {
			int n = count;
			count = -1;
			long[] t = Arrays.copyOf(frames, n);
			Arrays.sort(t);
			double total = Arrays.stream(t).sum() / 1e9;
			long slowest = 0;
			int one = Math.max(1, n / 100);
			for (int i = n - one; i < n; i++) slowest += t[i];
			REPORT.append(String.format(Locale.ROOT, "FPS %s: average %.0f, 1%% low %.0f, median %.0f (%d frames, %s)%n", name, n / total, one / (slowest / 1e9), 1e9 / t[n / 2], n, mc.worldRenderer.getChunkDebugInfo()));
			long[] w = Arrays.copyOf(work, n);
			Arrays.sort(w);
			REPORT.append(String.format(Locale.ROOT, "    game's own work per frame: median %.2f ms, so at most %.0f FPS with a graphics card that keeps up%n", w[n / 2] / 1e6, 1e9 / w[n / 2]));
			long[] g = Arrays.copyOf(gpu, gpuCount);
			Arrays.sort(g);
			if (g.length > 0) REPORT.append(String.format(Locale.ROOT, "    graphics card's work per frame: median %.2f ms%n", g[g.length / 2] / 1e6));
		});
	}

	public static void tick(Minecraft ignored) {
		// Clicking on another window must not pause the test.
		ignored.options.pauseOnUnfocus = false;
		if (index >= STEPS.size() || waited++ < STEPS.get(index).ticks) return;
		waited = 0;
		try {
			STEPS.get(index++).action.run();
		} catch (Exception e) {
			e.printStackTrace();
			check(false, "step " + index + ": " + e);
		}
	}

	public static void frame() {
		long now = System.nanoTime();
		if (count >= 0 && count < frames.length) {
			work[count] = now - last - swapTime;
			frames[count++] = now - last;
		}
		last = now;
		swapTime = 0;
		if (queries == null) {
			queries = new int[32];
			for (int i = 0; i < 32; i++) queries[i] = GL15.glGenQueries();
		}
		int slot = gpuFrame % 16 * 2;
		if (gpuFrame >= 16) {
			long spent = GL33.glGetQueryObjecti64(queries[slot + 1], GL15.GL_QUERY_RESULT) - GL33.glGetQueryObjecti64(queries[slot], GL15.GL_QUERY_RESULT);
			if (count >= 0 && gpuCount < gpu.length) gpu[gpuCount++] = spent;
		}
		GL33.glQueryCounter(queries[slot], GL33.GL_TIMESTAMP);
	}

	/** Handing the frame over is where the game waits for the graphics card, so it is timed apart from the game's own work. */
	public static void swap(boolean start) {
		if (start) {
			if (queries != null) GL33.glQueryCounter(queries[gpuFrame++ % 16 * 2 + 1], GL33.GL_TIMESTAMP);
			swapStart = System.nanoTime();
		}
		else swapTime += System.nanoTime() - swapStart;
	}
}
