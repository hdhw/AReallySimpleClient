package lol.realcat.simpleclient.fx;

import lol.realcat.simpleclient.Modules;
import lol.realcat.simpleclient.SimpleClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** A small you that runs after you. Hold its key to pick it up, swing the camera and let go to throw it. */
public final class MiniYou {
	private static final double SIZE = 0.42;
	private static Ragdoll body;
	private static World world;
	private static long last;
	private static boolean walking;

	private MiniYou() {}

	/** Moves and draws it. Blocks stop it, players and mobs don't. */
	public static void render(float t) {
		Minecraft mc = Minecraft.getInstance();
		var me = mc.player;
		if (!Modules.MINI_YOU.enabled() || me == null) {
			body = null;
			return;
		}
		double px = me.prevX + (me.x - me.prevX) * t, py = me.prevY + (me.y - me.prevY) * t, pz = me.prevZ + (me.z - me.prevZ) * t, side = Math.toRadians(me.bodyYaw + 65);
		double homeX = px + Math.sin(side) * 1.4, homeZ = pz - Math.cos(side) * 1.4;
		long now = System.nanoTime();
		double passed = (now - last) / 1e9;
		last = now;
		if (body == null || world != mc.world) {
			world = mc.world;
			body = new Ragdoll(SIZE);
			come(px, py, pz, homeX, homeZ);
		}
		Ragdoll b = body;
		boolean key = mc.screen == null && SimpleClient.isKeyDown(Modules.MINI_YOU.key);
		double pitch = Math.toRadians(me.pitch), yaw = Math.toRadians(me.yaw), ahead = Math.cos(pitch), lookX = -Math.sin(yaw) * ahead, lookY = -Math.sin(pitch), lookZ = Math.cos(yaw) * ahead;
		if (key) {
			double hx = px + lookX * 1.9, hy = py + me.getEyeHeight() + lookY * 1.9 - 0.15, hz = pz + lookZ * 1.9;
			if (b.state != Ragdoll.State.HELD) {
				b.grab();
				b.x = px + lookX * 0.8;
				b.y = py + me.getEyeHeight() - 0.4;
				b.z = pz + lookZ * 0.8;
			}
			b.yaw = me.yaw + 180;
			b.pull(hx, hy, hz);
		} else if (b.state == Ragdoll.State.HELD) {
			double power = Modules.MINI_POWER.get() / 100;
			b.vx = (b.vx + lookX * 5) * power;
			b.vy = (b.vy + lookY * 5 + 1.5) * power;
			b.vz = (b.vz + lookZ * 5) * power;
			b.letGo();
		}
		double dx = homeX - b.x, dz = homeZ - b.z, far = Math.hypot(dx, dz);
		if (b.state == Ragdoll.State.STANDING) {
			walking = far > (walking ? 0.3 : 1.5);
			double speed = walking ? Math.clamp(far * 3.2, 2, 13) : 0;
			// Hops up steps, like you would.
			if (walking && b.ground && Math.hypot(b.vx, b.vz) < speed * 0.5 && b.stride > 0.4) b.vy = 7.5;
			b.vx = far > 0 ? dx / far * speed : 0;
			b.vz = far > 0 ? dz / far * speed : 0;
			float want = walking ? (float) Math.toDegrees(Math.atan2(dz, dx)) - 90 : me.bodyYaw;
			b.yaw += MathHelper.wrapDegrees((float) (want - b.yaw)) * Math.min(1, passed * 9);
		}
		b.stride += ((walking && b.state == Ragdoll.State.STANDING ? 0.9 : 0) - b.stride) * Math.min(1, passed * 10);
		b.walk += b.stride * passed * 22;
		b.step(passed, MiniYou::move);
		if (Math.sqrt(far * far + Math.pow(b.y - py, 2)) > 26 || b.state == Ragdoll.State.STANDING && (far > 12 || Math.abs(b.y - py) > 6)) come(px, py, pz, homeX, homeZ);
		double bump = b.bump();
		if (bump > 0 && Modules.MINI_SOUND.get()) me.playSound(bump > 11 ? "mob.slime.big" : "mob.slime.small", (float) Math.min(0.5, bump * 0.03), 1.5f);
		if (me.isInvisible()) return;

		var camera = mc.getEntityRenderDispatcher();
		mc.gameRenderer.enableLightMap();
		// shortcut: lit like you are, not like the spot where it lies. Look the light up there if it's ever noticeable.
		int light = me.getLightLevel(t);
		GLX.multiTexCoord2f(GLX.GL_TEXTURE1, light & 0xFFFF, light >>> 16);
		GlStateManager.disableBlend();
		GlStateManager.blendFunc(770, 771);
		GlStateManager.color4f(1, 1, 1, 1);
		GlStateManager.enableRescaleNormal();
		GlStateManager.pushMatrix();
		GlStateManager.translated(b.x - camera.cameraX, b.y - camera.cameraY + WorldFx.snow(world, b.x, b.y - Ragdoll.HALF * SIZE, b.z), b.z - camera.cameraZ);
		b.draw(me, t);
		GlStateManager.popMatrix();
		GlStateManager.disableRescaleNormal();
		mc.gameRenderer.disableLightMap();
	}

	/** Puts it next to you, or right on you when there's a wall. */
	private static void come(double px, double py, double pz, double homeX, double homeZ) {
		body.state = Ragdoll.State.STANDING;
		body.x = px;
		body.y = py + Ragdoll.HALF * SIZE + 0.05;
		body.z = pz;
		body.vx = body.vy = body.vz = 0;
		body.x += move(0, homeX - px);
		body.z += move(2, homeZ - pz);
	}

	private static double move(int axis, double by) {
		double r = Ragdoll.HALF * SIZE;
		Box box = new Box(body.x - r, body.y - r, body.z - r, body.x + r, body.y + r, body.z + r);
		for (Box wall : world.getBlockCollisions(box.expanded(axis == 0 ? by : 0, axis == 1 ? by : 0, axis == 2 ? by : 0)))
			by = axis == 0 ? wall.intersectX(box, by) : axis == 1 ? wall.intersectY(box, by) : wall.intersectZ(box, by);
		return by;
	}
}
