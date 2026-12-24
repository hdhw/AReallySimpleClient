package lol.realcat.simpleclient;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;

/** Zoom and freelook: both change the camera, never the player. */
public final class View {
	private static double zoom = 1, further = 1;
	private static long lastFrame;

	private static boolean looking;
	private static int oldPerspective;
	private static float yaw, pitch;
	private static final float[] real = new float[4];

	private View() {}

	/** Called once per frame. */
	public static void update() {
		long now = System.nanoTime();
		double seconds = Math.min((now - lastFrame) / 1e9, 0.1);
		lastFrame = now;
		boolean zooming = held(Modules.ZOOM);
		if (!zooming) further = 1;
		double target = zooming ? Math.max(1.1, Modules.ZOOM_AMOUNT.get() * further) : 1;
		zoom = Modules.ZOOM_SMOOTH.get() ? target + (zoom - target) * Math.exp(-seconds * 16) : target;
		if (Math.abs(zoom - target) < 0.005) zoom = target;

		Minecraft mc = Minecraft.getInstance();
		boolean want = held(Modules.FREELOOK) && mc.player != null;
		if (want == looking) return;
		looking = want;
		if (want) {
			oldPerspective = mc.options.perspective;
			yaw = mc.player.yaw;
			pitch = mc.player.pitch;
			mc.options.perspective = 1;
		} else {
			mc.options.perspective = oldPerspective;
		}
		if (mc.world != null) mc.worldRenderer.onViewChanged();
	}

	private static boolean held(Module m) {
		return m.enabled() && Minecraft.getInstance().screen == null && SimpleClient.isKeyDown(m.key);
	}

	/** Takes the mouse wheel while zooming. Returns false when it should change your slot as usual. */
	public static boolean scroll(int wheel) {
		if (wheel == 0 || !Modules.ZOOM_SCROLL.get() || !held(Modules.ZOOM)) return false;
		further = Math.clamp(further * (wheel > 0 ? 1.25 : 0.8), 0.3, 6.0);
		return true;
	}

	public static float zoom() {
		return (float) zoom;
	}

	/** Takes mouse movement while freelooking. Returns false when the player should turn as usual. */
	public static boolean turn(float dx, float dy) {
		if (!looking) return false;
		yaw += dx * 0.15f;
		pitch = Math.clamp(pitch - dy * 0.15f, -90f, 90f);
		return true;
	}

	/** Points the camera entity at the freelook angle for one piece of camera math. Always pair with {@link #end}. */
	public static void begin(Entity e) {
		if (!looking || e == null) return;
		real[0] = e.yaw;
		real[1] = e.pitch;
		real[2] = e.lastYaw;
		real[3] = e.lastPitch;
		e.yaw = e.lastYaw = yaw;
		e.pitch = e.lastPitch = pitch;
	}

	public static void end(Entity e) {
		if (!looking || e == null) return;
		e.yaw = real[0];
		e.pitch = real[1];
		e.lastYaw = real[2];
		e.lastPitch = real[3];
	}
}
