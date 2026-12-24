package lol.realcat.simpleclient.cosmetics;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import org.lwjgl.opengl.GL11;

/** An animated model: solid pieces that each move in their own way. */
public final class Shape {
	/**
	 * What the wearer is doing. {@code time} is in ticks, {@code speed} runs from 0 (still) to 1 (sprinting), {@code air} from 0 (on the ground) to 1,
	 * {@code beats} counts wing beats so far, and {@code light} is the packed world light.
	 */
	public record Motion(float time, float speed, float air, double beats, int light) {
		public static final int BRIGHT = 240 << 16 | 240;

		/** Standing still in full light, for menus. */
		public static Motion idle() {
			return new Motion(clock(), 0, 0, clock() / 80, BRIGHT);
		}

		public static float clock() {
			return System.nanoTime() / 1_000_000 % 7_200_000 / 50f;
		}

		/** A smooth back and forth between -1 and 1. */
		float wave(double period, double phase) {
			return (float) Math.sin((time / period + phase) * Math.PI * 2);
		}
	}

	interface Pose {
		void apply(Motion m);
	}

	private record Part(Voxels mesh, Pose pose, boolean glows, float alpha) {}

	private final List<Part> parts = new ArrayList<>();

	Shape add(Voxels mesh) {
		return add(mesh, null);
	}

	Shape add(Voxels mesh, Pose pose) {
		parts.add(new Part(mesh, pose, false, 1));
		return this;
	}

	/** A piece that ignores darkness. */
	Shape glow(Voxels mesh, Pose pose) {
		parts.add(new Part(mesh, pose, true, 1));
		return this;
	}

	/** A see-through piece. Add these last so the solid ones show behind them. */
	Shape glass(Voxels mesh, float alpha, boolean glows, Pose pose) {
		parts.add(new Part(mesh, pose, glows, alpha));
		return this;
	}

	/** Pivots around a point given in cells of {@code size}, using the same axes as {@link Voxels}. Angles are in degrees. */
	static void turn(double size, double x, double y, double z, double pitch, double yaw, double roll) {
		double s = size / 16;
		GlStateManager.translated(x * s, -y * s, z * s);
		if (roll != 0) GlStateManager.rotatef((float) roll, 0, 0, 1);
		if (yaw != 0) GlStateManager.rotatef((float) yaw, 0, 1, 0);
		if (pitch != 0) GlStateManager.rotatef((float) pitch, 1, 0, 0);
		GlStateManager.translated(-x * s, y * s, -z * s);
	}

	/** Slides by a distance in cells of {@code size}. */
	static void move(double size, double x, double y, double z) {
		GlStateManager.translated(x * size / 16, -y * size / 16, z * size / 16);
	}

	public void draw(Motion m) {
		GlStateManager.disableTexture();
		GlStateManager.shadeModel(GL11.GL_SMOOTH);
		boolean glowing = false, blending = false;
		for (Part p : parts) {
			if (p.glows != glowing) glow(glowing = p.glows, m);
			if (p.alpha < 1 && !blending) {
				blending = true;
				GlStateManager.enableBlend();
				// The alpha comes from here because the cells themselves are baked solid.
				GlStateManager.blendFuncSeparate(GL11.GL_CONSTANT_ALPHA, GL11.GL_ONE_MINUS_CONSTANT_ALPHA, 1, 0);
			}
			if (blending) org.lwjgl.opengl.GL14.glBlendColor(1, 1, 1, p.alpha);
			if (p.pose == null) {
				p.mesh.draw();
				continue;
			}
			GlStateManager.pushMatrix();
			p.pose.apply(m);
			p.mesh.draw();
			GlStateManager.popMatrix();
		}
		if (glowing) glow(false, m);
		if (blending) {
			GlStateManager.blendFuncSeparate(770, 771, 1, 0);
			GlStateManager.disableBlend();
		}
		GlStateManager.shadeModel(GL11.GL_FLAT);
		GlStateManager.enableTexture();
		// Baked colours change the current colour behind the game's back.
		GlStateManager.clearColor();
		GlStateManager.color4f(1, 1, 1, 1);
	}

	private static void glow(boolean on, Motion m) {
		int light = on ? Motion.BRIGHT : m.light;
		if (on) GlStateManager.disableLighting();
		else GlStateManager.enableLighting();
		GLX.multiTexCoord2f(GLX.GL_TEXTURE1, light & 0xFFFF, light >>> 16);
	}

	void free() {
		for (Part p : parts) p.mesh.free();
	}
}
