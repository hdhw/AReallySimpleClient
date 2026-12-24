package lol.realcat.simpleclient.fx;

import lol.realcat.simpleclient.Modules;
import lol.realcat.simpleclient.cosmetics.PetFollower;
import lol.realcat.simpleclient.music.Lyrics;
import lol.realcat.simpleclient.music.NowPlaying;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

/** Everything SimpleClient draws in the world after the game is done with it. It only ever draws: nothing here touches entities, blocks or the server. */
public final class WorldFx {
	/** The camera, for this frame. */
	static double camX, camY, camZ;
	static float yaw, pitch;

	private WorldFx() {}

	public static void tick(Minecraft mc) {
		boolean air = Modules.LYRICS.enabled(), pill = Modules.LYRICS_PILL.enabled();
		NowPlaying.want(air || pill, air && Modules.LYRICS_ANY.get() || pill && Modules.LYRICS_PILL.any.get());
		if (air || pill) Lyrics.tick();
		Trails.tick(mc);
		Places.tick(mc);
		Party.tick(mc);
		Emotes.tick(mc);
	}

	public static void render(float t) {
		Minecraft mc = Minecraft.getInstance();
		boolean pet = PetFollower.talks(), places = Places.busy();
		if (mc.player == null || !pet && !places && !Party.busy() && !Trails.busy() && !Modules.LYRICS.enabled() && !Modules.SPARKLES.enabled()) return;
		var view = mc.getEntityRenderDispatcher();
		camX = view.cameraX;
		camY = view.cameraY;
		camZ = view.cameraZ;
		yaw = view.cameraYaw;
		pitch = mc.options.perspective == 2 ? -view.cameraPitch : view.cameraPitch;
		mc.gameRenderer.disableLightMap();
		GlStateManager.disableLighting();
		GlStateManager.disableFog();
		GlStateManager.disableCull();
		GlStateManager.depthMask(false);
		Trails.render(mc, t);
		if (places) Places.render(mc, t);
		if (Party.busy()) Party.render(t);
		if (Modules.SPARKLES.enabled()) Sparkles.render();
		if (pet) PetFollower.speech(t);
		if (Modules.LYRICS.enabled()) AirLyrics.render(mc, t);
		if (places) Places.waypoints(mc);
		GlStateManager.depthMask(true);
		GlStateManager.enableCull();
		GlStateManager.blendFuncSeparate(770, 771, 1, 0);
		GlStateManager.color4f(1, 1, 1, 1);
	}

	/** Things sink an eighth of a block into thin snow. This is how far flat ones have to be raised to stay visible. */
	public static float snow(World world, double x, double y, double z) {
		return world.getBlockState(new BlockPos(x, y + 0.01, z)).getBlock() == Blocks.SNOW_LAYER ? 0.125f : 0;
	}

	/** Turns towards the camera at a spot in the world, with text the right way up. */
	public static void billboard(double x, double y, double z, double scale) {
		GlStateManager.translated(x - camX, y - camY, z - camZ);
		face(yaw, pitch, scale);
	}

	static void face(float yaw, float pitch, double scale) {
		GlStateManager.rotatef(-yaw, 0, 1, 0);
		GlStateManager.rotatef(pitch, 1, 0, 0);
		GlStateManager.scaled(-scale, -scale, scale);
	}

	/** Starts plain coloured quads. */
	public static BufferBuilder begin() {
		GlStateManager.disableTexture();
		GlStateManager.enableBlend();
		GlStateManager.blendFuncSeparate(770, 771, 1, 771);
		GlStateManager.disableAlphaTest();
		GlStateManager.shadeModel(GL11.GL_SMOOTH);
		BufferBuilder out = Tesselator.getInstance().getBuffer();
		out.begin(GL11.GL_QUADS, DefaultVertexFormat.POSITION_COLOR);
		return out;
	}

	/** {@code alpha} runs from 0 to 1 and replaces the one in the colour. Coordinates are relative to the camera. */
	public static void vertex(BufferBuilder out, double x, double y, double z, int rgb, double alpha) {
		out.vertex(x, y, z).color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, (int) (Math.clamp(alpha, 0.0, 1.0) * 255)).nextVertex();
	}

	/** A bar along one of the axes, drawn as two crossed strips. */
	static void box(BufferBuilder out, double x0, double y0, double z0, double x1, double y1, double z1, int rgb, double alpha) {
		double mx = (x0 + x1) / 2, my = (y0 + y1) / 2, mz = (z0 + z1) / 2, dx = x1 - x0, dy = y1 - y0, dz = z1 - z0;
		if (dy > dx && dy > dz) {
			quad(out, x0, y0, mz, x1, y0, mz, x1, y1, mz, x0, y1, mz, rgb, alpha);
			quad(out, mx, y0, z0, mx, y0, z1, mx, y1, z1, mx, y1, z0, rgb, alpha);
		} else if (dx > dz) {
			quad(out, x0, y0, mz, x1, y0, mz, x1, y1, mz, x0, y1, mz, rgb, alpha);
			quad(out, x0, my, z0, x1, my, z0, x1, my, z1, x0, my, z1, rgb, alpha);
		} else {
			quad(out, mx, y0, z0, mx, y0, z1, mx, y1, z1, mx, y1, z0, rgb, alpha);
			quad(out, x0, my, z0, x1, my, z0, x1, my, z1, x0, my, z1, rgb, alpha);
		}
	}

	private static void quad(BufferBuilder out, double ax, double ay, double az, double bx, double by, double bz, double cx, double cy, double cz, double dx, double dy, double dz, int rgb, double alpha) {
		vertex(out, ax, ay, az, rgb, alpha);
		vertex(out, bx, by, bz, rgb, alpha);
		vertex(out, cx, cy, cz, rgb, alpha);
		vertex(out, dx, dy, dz, rgb, alpha);
	}

	public static void end() {
		Tesselator.getInstance().end();
		GlStateManager.shadeModel(GL11.GL_FLAT);
		GlStateManager.enableAlphaTest();
		GlStateManager.enableTexture();
		GlStateManager.disableBlend();
		GlStateManager.clearColor();
	}
}
