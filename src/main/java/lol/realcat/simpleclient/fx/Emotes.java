package lol.realcat.simpleclient.fx;

import lol.realcat.simpleclient.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;

/** Moves for your own player model. Only you see them: the server and other players see you standing. */
public final class Emotes {
	public enum Emote {
		WAVE("Wave"), CLAP("Clap"), DAB("Dab"), FLOSS("Floss"), DISCO("Disco"), BACKFLIP("Backflip"), SIT("Sit"), T_POSE("T-Pose"),
		PAWS("Paws Up"), JACKS("Star Jumps"), HEADBANG("Headbang"), GUITAR("Air Guitar"), ROBOT("Robot"), KICKS("Squat Kicks"), CARTWHEEL("Cartwheel"), SLEEP("Nap"),
		SALUTE("Salute"), SHRUG("Shrug"), FACEPALM("Facepalm"), ZOMBIE("Zombie"), PUSH_UPS("Push-ups"), MEDITATE("Meditate"), RUNNING_MAN("Running Man"), BOW("Take a Bow");

		public final String label;

		Emote(String label) {
			this.label = label;
		}
	}

	private static final double FLIP = 1.5;
	private static Emote playing;
	/** Shown in the emote wheel instead of the one that is playing. */
	public static Emote preview;
	private static long since;
	private static int before = -1, still;

	private Emotes() {}

	public static void play(Minecraft mc, Emote e) {
		if (before < 0 && Modules.EMOTE_CAMERA.get() && mc.options.perspective == 0) {
			before = 0;
			mc.options.perspective = 2;
		}
		playing = e;
		since = System.nanoTime();
	}

	public static Emote playing() {
		return playing;
	}

	public static void stop(Minecraft mc) {
		playing = null;
		still = 0;
		if (before >= 0) mc.options.perspective = before;
		before = -1;
	}

	static void tick(Minecraft mc) {
		var me = mc.player;
		boolean busy = Math.hypot(me.x - me.prevX, me.z - me.prevZ) > 0.02 || !me.onGround || me.isSneaking() || me.armSwinging || me.damagedTimer > 0 || me.isUsingItem() || me.vehicle != null;
		still = busy ? 0 : still + 1;
		if (playing != null && (busy || !Modules.EMOTES.enabled())) stop(mc);
		if (playing == null && Modules.EMOTES.enabled() && Modules.EMOTE_IDLE.get() && mc.options.perspective != 0 && mc.screen == null && still > 200)
			play(mc, Emote.values()[(int) (Math.random() * Emote.values().length)]);
	}

	private static Emote current(Entity e) {
		return e != Minecraft.getInstance().player ? null : preview != null ? preview : playing;
	}

	private static double seconds() {
		return preview != null ? System.nanoTime() / 1_000_000 % 100_000_000 / 1000.0 : (System.nanoTime() - since) / 1e9;
	}

	/** Called after the game has posed a model. Armor uses its own copies of the model, so it comes along. */
	public static void pose(HumanoidModel m, Entity who) {
		if (who != Minecraft.getInstance().player) return;
		// The game never resets these itself.
		m.rightLeg.rotationZ = m.leftLeg.rotationZ = m.body.rotationZ = m.head.rotationZ = m.hat.rotationZ = 0;
		if (Ragdoll.flops()) {
			Ragdoll.pose(m);
			return;
		}
		Emote e = current(who);
		if (e == null) return;
		double t = seconds();
		float in = preview != null ? 1 : (float) Math.min(1, t * 5);
		switch (e) {
			case WAVE -> {
				arm(m, true, -0.15, 0, 2.55 + Math.sin(t * 9) * 0.35, in);
				m.head.rotationZ = (float) Math.sin(t * 2) * 0.08f * in;
			}
			case CLAP -> {
				double c = Math.abs(Math.sin(t * 8)) * 0.42;
				arm(m, true, -1.35, -0.62 + c, 0, in);
				arm(m, false, -1.35, 0.62 - c, 0, in);
			}
			case DAB -> {
				arm(m, true, -1.75, -0.95, 0, in);
				arm(m, false, -0.35, 0, -1.95, in);
				m.head.rotationX = 0.65f * in;
				m.head.rotationY = 0.55f * in;
			}
			case FLOSS -> {
				double s = Math.sin(t * 9.5), front = Math.sin(t * 4.75) > 0 ? -0.55 : 0.5;
				arm(m, true, front, 0, s * 0.75, in);
				arm(m, false, front, 0, s * 0.75, in);
				m.body.rotationZ = (float) (-s * 0.12) * in;
				m.rightLeg.rotationZ = m.leftLeg.rotationZ = (float) (s * 0.14) * in;
			}
			case DISCO -> {
				boolean up = Math.sin(t * 5) > 0;
				double s = Math.abs(Math.sin(t * 5));
				arm(m, true, up ? -0.2 : -0.7, 0, up ? 2.5 * s : -0.5 * s, in);
				arm(m, false, -0.35, 0.3, -0.35, in);
				m.body.rotationZ = (float) Math.sin(t * 5) * 0.08f * in;
				m.leftLeg.rotationX = (float) (-0.25 * s) * in;
				m.head.rotationX = (float) Math.sin(t * 10) * 0.12f * in;
			}
			case BACKFLIP -> {
				double s = Math.sin(Math.min(1, t % FLIP / 0.75) * Math.PI);
				arm(m, true, -2.6 * s, 0, 0.1, in);
				arm(m, false, -2.6 * s, 0, -0.1, in);
				m.rightLeg.rotationX = m.leftLeg.rotationX = (float) (-1.1 * s);
			}
			case SIT -> {
				m.rightLeg.rotationX = m.leftLeg.rotationX = -1.5f * in;
				m.rightLeg.rotationY = 0.22f * in;
				m.leftLeg.rotationY = -0.22f * in;
				arm(m, true, 0.55, 0, 0.25, in);
				arm(m, false, 0.55, 0, -0.25, in);
			}
			case T_POSE -> {
				arm(m, true, 0, 0, Math.PI / 2, in);
				arm(m, false, 0, 0, -Math.PI / 2, in);
				m.head.rotationX = m.head.rotationY = 0;
			}
			case PAWS -> {
				double bat = Math.sin(t * 6) * 0.35;
				arm(m, true, -2 + bat, -0.25, 0.15, in);
				arm(m, false, -2 - bat, 0.25, -0.15, in);
				m.head.rotationZ = (float) Math.sin(t * 3) * 0.18f * in;
			}
			case JACKS -> {
				double s = 0.5 - 0.5 * Math.cos(t * 7);
				arm(m, true, 0, 0, 0.15 + s * 2.6, in);
				arm(m, false, 0, 0, -0.15 - s * 2.6, in);
				m.rightLeg.rotationZ = (float) (s * 0.5) * in;
				m.leftLeg.rotationZ = (float) (-s * 0.5) * in;
			}
			case HEADBANG -> {
				arm(m, true, -0.3, 0, 2.5 + Math.sin(t * 11) * 0.15, in);
				arm(m, false, -0.3, 0, -0.35, in);
				m.head.rotationX = (float) (0.25 + Math.sin(t * 11) * 0.6) * in;
				m.leftLeg.rotationX = (float) (-0.15 - 0.15 * Math.sin(t * 11)) * in;
			}
			case GUITAR -> {
				arm(m, true, -0.75 + Math.sin(t * 16) * 0.22, -0.55, 0, in);
				arm(m, false, -1.25, 0.15 + Math.sin(t * 3) * 0.2, -0.75, in);
				m.head.rotationX = (float) (0.2 + Math.sin(t * 8) * 0.22) * in;
				m.rightLeg.rotationZ = 0.25f * in;
				m.leftLeg.rotationZ = -0.25f * in;
			}
			case ROBOT -> {
				// Jumps between a few stiff poses.
				int step = (int) (t * 2.4) % 4;
				double snap = Math.min(1, t * 2.4 % 1 * 5), from = new double[] {0, -1.55, -1.55, 0}[step], to = new double[] {-1.55, -1.55, 0, 0}[step], now = from + (to - from) * snap;
				arm(m, true, now, 0, 0, in);
				arm(m, false, -1.55 - now, 0, 0, in);
				m.head.rotationY = (step < 2 ? 0.6f : -0.6f) * in;
			}
			case KICKS -> {
				boolean right = Math.sin(t * 8) > 0;
				double s = Math.abs(Math.sin(t * 8));
				arm(m, true, -1.4, -0.7, 0, in);
				arm(m, false, -1.4, 0.7, 0, in);
				m.rightLeg.rotationX = (float) (right ? -1.45 * s : 0.9) * in;
				m.leftLeg.rotationX = (float) (right ? 0.9 : -1.45 * s) * in;
			}
			case CARTWHEEL -> {
				arm(m, true, 0, 0, 2.7, in);
				arm(m, false, 0, 0, -2.7, in);
				m.rightLeg.rotationZ = 0.45f * in;
				m.leftLeg.rotationZ = -0.45f * in;
				m.head.rotationX = m.head.rotationY = 0;
			}
			case SLEEP -> {
				arm(m, true, -0.1, 0, 2.6, in);
				arm(m, false, -0.35 - Math.sin(t * 1.6) * 0.06, 0.4, 0, in);
				m.leftLeg.rotationZ = -0.25f * in;
				m.head.rotationX = 0;
				m.head.rotationY = 0.35f * in;
			}
			case SALUTE -> {
				arm(m, true, -2.1, -0.65, 0.35, in);
				arm(m, false, 0, 0, 0, in);
				m.head.rotationX = -0.08f * in;
				m.head.rotationY = 0;
			}
			case SHRUG -> {
				double s = Math.pow(Math.max(0, Math.sin(t * 2.6)), 0.5);
				arm(m, true, -0.75 * s, 0.35, 0.55 * s, in);
				arm(m, false, -0.75 * s, -0.35, -0.55 * s, in);
				m.head.rotationZ = (float) (0.22 * s) * in;
			}
			case FACEPALM -> {
				arm(m, true, -2.05, -0.55, 0, in);
				arm(m, false, -0.1, 0, -0.1, in);
				m.head.rotationX = 0.42f * in;
				m.head.rotationY = (float) Math.sin(t * 5) * 0.16f * in;
			}
			case ZOMBIE -> {
				double s = Math.sin(t * 2.4);
				arm(m, true, -1.5 + s * 0.12, 0.08, 0, in);
				arm(m, false, -1.5 - s * 0.12, -0.08, 0, in);
				m.head.rotationZ = (float) (0.3 + 0.12 * s) * in;
				m.rightLeg.rotationX = (float) (0.35 * s) * in;
				m.leftLeg.rotationX = (float) (-0.35 * s) * in;
			}
			case PUSH_UPS -> {
				double down = 0.5 - 0.5 * Math.cos(t * 4);
				arm(m, true, -1.55 + down * 0.5, 0, 0.15 + down * 0.6, in);
				arm(m, false, -1.55 + down * 0.5, 0, -0.15 - down * 0.6, in);
				m.rightLeg.rotationX = m.leftLeg.rotationX = 0;
				m.head.rotationX = -0.5f * in;
				m.head.rotationY = 0;
			}
			case MEDITATE -> {
				m.rightLeg.rotationX = m.leftLeg.rotationX = -1.45f * in;
				m.rightLeg.rotationY = -0.5f * in;
				m.leftLeg.rotationY = 0.5f * in;
				arm(m, true, -0.75, 0.1, 0.45, in);
				arm(m, false, -0.75, -0.1, -0.45, in);
				m.head.rotationX = 0.12f * in;
				m.head.rotationY = 0;
			}
			case RUNNING_MAN -> {
				double s = Math.sin(t * 8), up = Math.max(0, s), other = Math.max(0, -s);
				m.rightLeg.rotationX = (float) (-1.25 * up + 0.45 * other) * in;
				m.leftLeg.rotationX = (float) (-1.25 * other + 0.45 * up) * in;
				arm(m, true, -1.1 - 0.5 * s, -0.15, 0, in);
				arm(m, false, -1.1 - 0.5 * s, 0.15, 0, in);
				m.head.rotationX = (float) (0.1 * Math.abs(s)) * in;
			}
			case BOW -> {
				double s = Math.pow(Math.max(0, Math.sin(t * 1.8)), 0.6);
				arm(m, true, -0.9 * s, -0.75 * s, 0, in);
				arm(m, false, 0.5 * s, 0, -0.35 * s, in);
				m.head.rotationX = (float) (0.35 * s) * in;
				m.head.rotationY = 0;
				// The model leans from the feet, so the legs turn back to stay straight.
				m.rightLeg.rotationX = m.leftLeg.rotationX = (float) (-0.62 * s) * in;
			}
		}
		// The second skin layer follows the head.
		m.hat.rotationX = m.head.rotationX;
		m.hat.rotationY = m.head.rotationY;
		m.hat.rotationZ = m.head.rotationZ;
	}

	private static void arm(HumanoidModel m, boolean right, double x, double y, double z, float in) {
		var arm = right ? m.rightArm : m.leftArm;
		arm.rotationX += ((float) x - arm.rotationX) * in;
		arm.rotationY += ((float) y - arm.rotationY) * in;
		arm.rotationZ += ((float) z - arm.rotationZ) * in;
	}

	/** Moves the whole player, with the feet at 0 and up being up. */
	public static void place(Entity who) {
		Emote e = Ragdoll.flops() ? null : current(who);
		if (e == null) return;
		double t = seconds();
		switch (e) {
			case SIT -> GlStateManager.translated(0, -0.6 * Math.min(1, t * 5), 0);
			case BACKFLIP -> {
				double p = Math.min(1, t % FLIP / 0.75);
				GlStateManager.translated(0, Math.sin(p * Math.PI) * 0.9 + 0.95, 0);
				GlStateManager.rotatef((float) (p * p * (3 - 2 * p) * 360), 1, 0, 0);
				GlStateManager.translated(0, -0.95, 0);
			}
			case T_POSE -> GlStateManager.rotatef((float) (t * 90 % 360), 0, 1, 0);
			case JACKS -> GlStateManager.translated(0, Math.abs(Math.sin(t * 7)) * 0.12, 0);
			case PAWS -> GlStateManager.translated(0, Math.abs(Math.sin(t * 6)) * 0.06, 0);
			case KICKS -> GlStateManager.translated(0, (-0.38 + Math.abs(Math.sin(t * 8)) * 0.08) * Math.min(1, t * 5), 0);
			case CARTWHEEL -> {
				double p = Math.min(1, t % 1.5 / 1.1);
				GlStateManager.translated(0, 0.95, 0);
				GlStateManager.rotatef((float) (p * p * (3 - 2 * p) * 360), 0, 0, 1);
				GlStateManager.translated(0, -0.95, 0);
			}
			case SLEEP -> {
				double p = Math.min(1, t * 3);
				GlStateManager.translated(0, (0.14 + WorldFx.snow(who.world, who.x, who.y, who.z)) * p, -0.9 * p);
				GlStateManager.rotatef((float) (90 * p), 1, 0, 0);
			}
			case MEDITATE -> GlStateManager.translated(0, (-0.55 + 0.75 + Math.sin(t * 1.6) * 0.07) * Math.min(1, t * 2), 0);
			case RUNNING_MAN -> GlStateManager.translated(0, Math.abs(Math.sin(t * 8)) * 0.09, 0);
			case PUSH_UPS -> {
				double p = Math.min(1, t * 3), down = 0.5 - 0.5 * Math.cos(t * 4);
				GlStateManager.translated(0, (0.62 - down * 0.32) * p + WorldFx.snow(who.world, who.x, who.y, who.z) * p, 0.9 * p);
				GlStateManager.rotatef((float) (-84 * p), 1, 0, 0);
			}
			case BOW -> {
				double s = Math.pow(Math.max(0, Math.sin(t * 1.8)), 0.6) * Math.min(1, t * 5);
				GlStateManager.translated(0, 0.72, 0);
				GlStateManager.rotatef((float) (-36 * s), 1, 0, 0);
				GlStateManager.translated(0, -0.72, 0);
			}
			case DISCO, FLOSS -> GlStateManager.translated(0, Math.abs(Math.sin(t * 9.5)) * 0.04, 0);
			default -> {}
		}
	}
}
