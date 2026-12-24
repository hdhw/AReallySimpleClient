package lol.realcat.simpleclient.fx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.LivingEntity;

/** A floppy you that can be picked up and thrown. Only a picture: it isn't in the world, and no server hears about it. Up is up, and distances are in blocks. */
public final class Ragdoll {
	/** What it bumps into. Returns how far it can really go along x (0), y (1) or z (2). */
	public interface Room {
		double move(int axis, double by);
	}

	public enum State { STANDING, HELD, FLYING, RISING }

	/** Half as wide as the block that does the bumping, for a body of size 1. */
	public static final double HALF = 0.3;
	private static final double GRAVITY = 24, FASTEST = 32;
	/** The body being drawn right now, so the model knows whether to flop. */
	private static Ragdoll drawn;
	private static boolean posing;

	public final double size;
	public State state = State.STANDING;
	public double x, y, z, vx, vy, vz, yaw, walk, stride;
	/** Seconds of seeing stars. */
	public double dizzy;
	public boolean ground;
	private double pitch, roll, spinPitch, spinRoll, limp, still, beat, hardest;
	/** Right arm, left arm, right leg, left leg and head, each swinging forwards and sideways. */
	private final double[] angle = new double[10], swing = new double[10];

	public Ragdoll(double size) {
		this.size = size;
	}

	public void grab() {
		state = State.HELD;
		dizzy = still = 0;
	}

	/** Pulls it towards a spot. Its speed comes from this, so letting go in the middle of a swing throws it. */
	public void pull(double tx, double ty, double tz) {
		vx = (tx - x) * 16;
		vy = (ty - y) * 16;
		vz = (tz - z) * 16;
	}

	public void letGo() {
		state = State.FLYING;
		double fast = Math.sqrt(vx * vx + vy * vy + vz * vz);
		if (fast > FASTEST) {
			vx *= FASTEST / fast;
			vy *= FASTEST / fast;
			vz *= FASTEST / fast;
		}
		spinPitch += forwards() * 40;
		spinRoll -= sideways() * 40;
	}

	/** The hardest bump since the last call, in blocks per second. */
	public double bump() {
		double h = hardest;
		hardest = 0;
		return h;
	}

	private double forwards() {
		return -Math.sin(Math.toRadians(yaw)) * vx + Math.cos(Math.toRadians(yaw)) * vz;
	}

	private double sideways() {
		return Math.cos(Math.toRadians(yaw)) * vx + Math.sin(Math.toRadians(yaw)) * vz;
	}

	/** Moves on by {@code seconds}. Small steps, so it behaves the same at 60 and 1000 FPS. */
	public void step(double seconds, Room room) {
		double left = Math.min(seconds, 0.1);
		int n = Math.max(1, (int) Math.ceil(left / 0.008));
		for (int i = 0; i < n; i++) once(left / n, room);
	}

	private void once(double dt, Room room) {
		if (state != State.HELD) vy -= GRAVITY * dt;
		double down = vy;
		x += bounce(0, vx * dt, room);
		z += bounce(2, vz * dt, room);
		y += bounce(1, vy * dt, room);
		boolean landed = down < 0 && vy >= 0;
		if (landed && state == State.FLYING) {
			// Rolling along the floor turns speed into spin, and rubs it off.
			double grip = 0.45, turn = 57.3 / (0.9 * size);
			spinPitch += (forwards() * turn - spinPitch) * grip;
			spinRoll += (-sideways() * turn - spinRoll) * grip;
			vx *= 0.86;
			vz *= 0.86;
		}
		ground = landed;
		switch (state) {
			case HELD -> {
				// Hangs from your hand and swings behind the way it's going.
				spinPitch += ((Math.clamp(-forwards() * 7, -80, 80) - wrap(pitch)) * 90 - spinPitch * 7) * dt;
				spinRoll += ((Math.clamp(sideways() * 7, -80, 80) - wrap(roll)) * 90 - spinRoll * 7) * dt;
			}
			case FLYING -> {
				double speed = Math.sqrt(vx * vx + vy * vy + vz * vz);
				if (landed && speed < 1.2) {
					spinPitch += ((lying(pitch) - pitch) * 60 - spinPitch * 14) * dt;
					spinRoll += ((Math.round(roll / 180) * 180 - roll) * 60 - spinRoll * 14) * dt;
					vx *= Math.exp(-8 * dt);
					vz *= Math.exp(-8 * dt);
					still += dt;
				} else still = 0;
				if (still > 0.7) dizzy -= dt;
				if (still > 0.7 && dizzy <= 0) {
					state = State.RISING;
					still = 0;
				}
			}
			case RISING -> {
				spinPitch = -wrap(pitch) * 9;
				spinRoll = -wrap(roll) * 9;
				vx = vz = 0;
				still += dt;
				if (still > 0.5) {
					state = State.STANDING;
					pitch = roll = spinPitch = spinRoll = 0;
				}
			}
			default -> {}
		}
		pitch += spinPitch * dt;
		roll += spinRoll * dt;
		limp += ((state == State.HELD || state == State.FLYING ? 1 : 0) - limp) * Math.min(1, dt * 12);
		flop(dt);
	}

	private double bounce(int axis, double by, Room room) {
		double got = room.move(axis, by), v = axis == 0 ? vx : axis == 1 ? vy : vz;
		if (Math.abs(got - by) < 1e-9) return got;
		double hit = Math.abs(v), back = state == State.FLYING && hit > 2 ? -v * 0.55 : 0;
		if (axis == 0) vx = back;
		else if (axis == 1) vy = back;
		else vz = back;
		if (state != State.FLYING || hit < 2) return got;
		hardest = Math.max(hardest, hit);
		if (hit > 11) dizzy = 2.2;
		for (int i = 0; i < 10; i++) swing[i] += Math.sin(i * 2.4 + beat) * hit * 0.9;
		return got;
	}

	private void flop(double dt) {
		double speed = Math.sqrt(vx * vx + vy * vy + vz * vz), wild = state == State.HELD || state == State.FLYING ? Math.min(1, speed / 9 + (Math.abs(spinPitch) + Math.abs(spinRoll)) / 700) : 0;
		beat += dt * (3 + wild * 13);
		// Falling throws the arms up.
		double arms = Math.clamp(0.2 - vy * 0.16 + wild * 0.8, 0.12, 2.5);
		for (int i = 0; i < 5; i++) {
			int side = i % 2 == 0 ? 1 : -1;
			double forward = Math.sin(beat + i * 1.7) * wild * (i < 2 ? 1 : i < 4 ? 0.8 : 0.25);
			double out = i < 2 ? side * arms : i < 4 ? side * (0.08 + wild * 0.45) : dizzy > 0 ? Math.sin(beat * 2) * 0.3 : 0;
			spring(i * 2, forward, dt);
			spring(i * 2 + 1, out, dt);
		}
	}

	private void spring(int i, double to, double dt) {
		swing[i] += ((to - angle[i]) * 170 - swing[i] * 10) * dt;
		angle[i] += swing[i] * dt;
	}

	private static double wrap(double degrees) {
		return degrees - Math.round(degrees / 360) * 360;
	}

	/** The nearest way of lying flat: on the belly or on the back. */
	private static double lying(double pitch) {
		return Math.round((pitch - 90) / 180) * 180 + 90;
	}

	/** Draws you as this body, with its middle block at 0. Expects blocks as units and up as up. */
	public void draw(LivingEntity you, float tickDelta) {
		double upright = Math.abs(Math.cos(Math.toRadians(pitch)) * Math.cos(Math.toRadians(roll)));
		GlStateManager.pushMatrix();
		GlStateManager.translated(0, (0.17 + 0.73 * upright - HALF) * size, 0);
		GlStateManager.scaled(size, size, size);
		GlStateManager.rotatef((float) -yaw, 0, 1, 0);
		GlStateManager.rotatef((float) pitch, 1, 0, 0);
		GlStateManager.rotatef((float) roll, 0, 0, 1);
		GlStateManager.translatef(0, -0.9f, 0);
		float steps = you.walkAnimationProgress, pace = you.walkAnimationSpeed, lastPace = you.lastWalkAnimationSpeed;
		you.walkAnimationProgress = (float) walk;
		you.walkAnimationSpeed = you.lastWalkAnimationSpeed = (float) stride;
		drawn = this;
		try {
			facing(you, 0, tickDelta);
		} finally {
			drawn = null;
			you.walkAnimationProgress = steps;
			you.walkAnimationSpeed = pace;
			you.lastWalkAnimationSpeed = lastPace;
			GlStateManager.popMatrix();
		}
	}

	/** Draws someone at 0, looking straight ahead in a chosen direction. */
	public static void facing(LivingEntity e, float turn, float tickDelta) {
		float body = e.bodyYaw, lastBody = e.lastBodyYaw, yaw = e.yaw, pitch = e.pitch, lastPitch = e.lastPitch, head = e.headYaw, lastHead = e.lastHeadYaw;
		e.bodyYaw = e.lastBodyYaw = e.yaw = e.headYaw = e.lastHeadYaw = turn;
		e.pitch = e.lastPitch = 0;
		var dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
		dispatcher.setRenderShadow(false);
		posing = true;
		dispatcher.render(e, 0, 0, 0, 0, tickDelta);
		posing = false;
		dispatcher.setRenderShadow(true);
		e.bodyYaw = body;
		e.lastBodyYaw = lastBody;
		e.yaw = yaw;
		e.pitch = pitch;
		e.lastPitch = lastPitch;
		e.headYaw = head;
		e.lastHeadYaw = lastHead;
	}

	/** Whether you are being drawn as a model, in a menu or as Mini You, instead of where you stand. */
	public static boolean posing() {
		return posing;
	}

	/** Whether the player being drawn sees stars. */
	public static boolean seesStars() {
		return drawn != null && drawn.dizzy > 0;
	}

	/** Says whether the player being drawn is limp, and so shouldn't do emotes. */
	static boolean flops() {
		return drawn != null && drawn.limp > 0.02;
	}

	static void pose(HumanoidModel m) {
		var parts = new net.minecraft.client.render.model.ModelPart[] {m.rightArm, m.leftArm, m.rightLeg, m.leftLeg, m.head};
		float in = (float) drawn.limp;
		for (int i = 0; i < 5; i++) {
			parts[i].rotationX += ((float) drawn.angle[i * 2] - parts[i].rotationX) * in;
			parts[i].rotationY *= 1 - in;
			parts[i].rotationZ += ((float) drawn.angle[i * 2 + 1] - parts[i].rotationZ) * in;
		}
		m.hat.rotationX = m.head.rotationX;
		m.hat.rotationY = m.head.rotationY;
		m.hat.rotationZ = m.head.rotationZ;
	}
}
