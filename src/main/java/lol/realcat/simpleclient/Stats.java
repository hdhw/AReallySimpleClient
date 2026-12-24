package lol.realcat.simpleclient;

import java.util.Arrays;
import java.util.Locale;
import net.minecraft.client.Minecraft;

/** Numbers for the HUD that have to be collected over time. */
public final class Stats {
	private static final int FRAMES = 4096;
	private static final float[] TIMES = new float[FRAMES];
	private static final double[] SECONDS = new double[8];
	private static int frames, packets;
	private static long lastFrame, lastPacket;
	static double walked;
	static int bestCps, bestCombo;
	static double bestReach;

	private Stats() {}

	/** Once per frame. */
	public static void frame() {
		long now = System.nanoTime();
		if (lastFrame != 0) TIMES[frames++ & FRAMES - 1] = (now - lastFrame) / 1e6f;
		lastFrame = now;
	}

	/** How long a recent frame took, in milliseconds. 0 is the newest. */
	static float frameTime(int back) {
		return back >= frames ? 0 : TIMES[frames - 1 - back & FRAMES - 1];
	}

	/** The average of the slowest 1% of the last frames, as FPS. */
	static int low() {
		return low(Arrays.copyOf(TIMES, Math.min(frames, FRAMES)));
	}

	static int low(float[] times) {
		if (times.length == 0) return 0;
		Arrays.sort(times);
		int worst = Math.max(1, times.length / 100);
		double sum = 0;
		for (int i = times.length - worst; i < times.length; i++) sum += times[i];
		return (int) Math.round(1000 * worst / Math.max(sum, 0.001));
	}

	/** The server sends the time every 20 ticks, so the gaps show how fast it really runs. */
	public static void timePacket() {
		time(System.nanoTime());
	}

	static void time(long now) {
		double gap = (now - lastPacket) / 1e9;
		// Joining a world sends a few at once, and a long break means it's another server.
		if (gap > 15) packets = 0;
		else if (gap > 0.3) SECONDS[packets++ % SECONDS.length] = gap;
		else return;
		lastPacket = now;
	}

	/** Ticks per second, or -1 while there is nothing to go by. */
	static double tps(long now) {
		int n = Math.min(packets, SECONDS.length);
		if (n < 2) return -1;
		double sum = 0, waiting = (now - lastPacket) / 1e9;
		for (int i = 0; i < n; i++) sum += SECONDS[i];
		// A server that hangs sends nothing at all, and that has to show as well.
		if (waiting > 2) {
			sum += waiting;
			n++;
		}
		return Math.min(20, 20 * n / sum);
	}

	static void tick(Minecraft mc) {
		double step = Math.hypot(mc.player.x - mc.player.prevX, mc.player.z - mc.player.prevZ);
		if (step < 10) walked += step;
		bestCps = Math.max(bestCps, Modules.LEFT.cps(System.currentTimeMillis()));
	}

	static String distance(double blocks) {
		return blocks < 1000 ? (int) blocks + " m" : String.format(Locale.ROOT, "%.1f km", blocks / 1000);
	}
}
