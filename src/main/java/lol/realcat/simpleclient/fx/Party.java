package lol.realcat.simpleclient.fx;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import lol.realcat.simpleclient.Colors;
import lol.realcat.simpleclient.Modules;
import lol.realcat.simpleclient.ui.Type;
import lol.realcat.simpleclient.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.world.World;

/** Confetti, fireworks and comic book words. */
public final class Party {
	private static final int MOST = 900;
	private static final int[] CONFETTI = {0xFF5A5F, 0xFFC94D, 0x6BE58A, 0x5CE1E6, 0x6C9BFF, 0xFF8AC4};
	private static final String[] COMIC = {"POW!", "BAM!", "WHAM!", "BONK!", "ZAP!", "SMACK!"}, CAT = {"SCRATCH!", "HISS!", "MEOW!", "BAP!", "POUNCE!", "NOM!"};

	private static final class Bit {
		double x, y, z, vx, vy, vz, size, fall;
		int rgb, age, life;
	}

	private record Word(String text, double x, double y, double z, int rgb, double tilt, long born) {}

	private static final List<Bit> BITS = new ArrayList<>();
	private static final List<Word> WORDS = new ArrayList<>();
	private static final long WORD_MS = 700;
	private static World world;
	private static int show;

	private Party() {}

	static boolean busy() {
		return !BITS.isEmpty() || !WORDS.isEmpty();
	}

	private static double random(double from, double to) {
		return ThreadLocalRandom.current().nextDouble(from, to);
	}

	private static void bit(double x, double y, double z, double vx, double vy, double vz, int rgb, double size, double fall, int life) {
		if (BITS.size() >= MOST) return;
		Bit b = new Bit();
		b.x = x;
		b.y = y;
		b.z = z;
		b.vx = vx;
		b.vy = vy;
		b.vz = vz;
		b.rgb = rgb;
		b.size = size;
		b.fall = fall;
		b.life = life + (int) random(0, life / 2.0);
		BITS.add(b);
	}

	/** Paper that shoots up and flutters down. */
	public static void confetti(double x, double y, double z) {
		for (int i = 0; i < 90; i++) bit(x, y, z, random(-0.22, 0.22), random(0.15, 0.55), random(-0.22, 0.22), CONFETTI[i % CONFETTI.length], random(0.035, 0.06), 0.03, 30);
	}

	/** A ball of sparks. */
	public static void firework(double x, double y, double z) {
		int a = CONFETTI[(int) random(0, CONFETTI.length)], b = CONFETTI[(int) random(0, CONFETTI.length)];
		for (int i = 0; i < 140; i++) {
			// Evenly spread over a sphere.
			double up = 1 - 2 * (i + 0.5) / 140, around = i * 2.39996, flat = Math.sqrt(1 - up * up), speed = i % 3 == 0 ? 0.28 : 0.45;
			bit(x, y, z, Math.cos(around) * flat * speed, up * speed, Math.sin(around) * flat * speed, i % 3 == 0 ? a : b, 0.07, 0.012, 22);
		}
	}

	/** Fireworks around you for a few seconds. */
	public static void win() {
		show = 100;
	}

	public static void hit(double x, double y, double z) {
		String[] words = Modules.WORD_KIND.get().equals("Cat") ? CAT : COMIC;
		if (WORDS.size() > 7) WORDS.removeFirst();
		WORDS.add(new Word(words[(int) random(0, words.length)], x + random(-0.3, 0.3), y + random(0, 0.4), z + random(-0.3, 0.3), CONFETTI[(int) random(0, 3)], random(-14, 14), System.currentTimeMillis()));
	}

	static void tick(Minecraft mc) {
		if (world != mc.world) {
			world = mc.world;
			BITS.clear();
			WORDS.clear();
			show = 0;
		}
		for (Bit b : BITS) {
			b.age++;
			b.x += b.vx;
			b.y += b.vy;
			b.z += b.vz;
			b.vx *= 0.9;
			b.vy = b.vy * 0.9 - b.fall;
			b.vz *= 0.9;
		}
		BITS.removeIf(b -> b.age >= b.life);
		WORDS.removeIf(w -> System.currentTimeMillis() - w.born > WORD_MS);
		if (show > 0 && show-- % 12 == 0) {
			double a = random(0, Math.PI * 2), away = random(7, 13);
			firework(mc.player.x + Math.cos(a) * away, mc.player.y + random(6, 11), mc.player.z + Math.sin(a) * away);
			mc.player.playSound("fireworks.blast", 0.5f, (float) random(0.8, 1.2));
		}
	}

	static void render(float t) {
		if (!BITS.isEmpty()) {
			double yaw = Math.toRadians(WorldFx.yaw), pitch = Math.toRadians(WorldFx.pitch);
			double rx = Math.cos(yaw), rz = Math.sin(yaw), ux = -Math.sin(yaw) * Math.sin(pitch), uy = Math.cos(pitch), uz = Math.cos(yaw) * Math.sin(pitch);
			var out = WorldFx.begin();
			for (Bit b : BITS) {
				double x = b.x + b.vx * t - WorldFx.camX, y = b.y + b.vy * t - WorldFx.camY, z = b.z + b.vz * t - WorldFx.camZ;
				double alpha = Math.min(1, (b.life - b.age - t) / 10.0), s = b.size, h = b.fall > 0.02 ? s * (0.35 + 0.65 * Math.abs(Math.sin((b.age + t) * 0.5 + b.life))) : s;
				WorldFx.vertex(out, x - rx * s - ux * h, y - uy * h, z - rz * s - uz * h, b.rgb, alpha);
				WorldFx.vertex(out, x + rx * s - ux * h, y - uy * h, z + rz * s - uz * h, b.rgb, alpha);
				WorldFx.vertex(out, x + rx * s + ux * h, y + uy * h, z + rz * s + uz * h, b.rgb, alpha);
				WorldFx.vertex(out, x - rx * s + ux * h, y + uy * h, z - rz * s + uz * h, b.rgb, alpha);
			}
			WorldFx.end();
		}
		for (Word w : WORDS) {
			double p = (System.currentTimeMillis() - w.born) / (double) WORD_MS;
			if (p >= 1) continue;
			double pop = p < 0.15 ? p / 0.15 * 1.25 : 1 + 0.25 * Math.max(0, 1 - (p - 0.15) * 6);
			GlStateManager.pushMatrix();
			WorldFx.billboard(w.x, w.y + p * 0.4, w.z, 0.03 * pop);
			GlStateManager.rotatef((float) w.tilt, 0, 0, 1);
			int alpha = (int) (255 * Math.min(1, (1 - p) * 3)) << 24;
			double half = Type.TITLE.width(w.text) / 2;
			for (int[] o : new int[][] {{-1, 0}, {1, 0}, {0, -1}, {0, 1}}) Type.TITLE.draw(w.text, -half + o[0], o[1], alpha | 0x1A1524);
			Type.TITLE.draw(w.text, -half, 0, alpha | w.rgb);
			GlStateManager.popMatrix();
		}
	}
}
