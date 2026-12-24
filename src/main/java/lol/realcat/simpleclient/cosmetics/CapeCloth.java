package lol.realcat.simpleclient.cosmetics;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

/** A cape that bends and ripples like cloth. The game's own cape is a stiff board. */
public final class CapeCloth {
	private static final int ROWS = 16;
	private static final double ROW = 1 / 16.0, HALF = 5 / 16.0, THICK = 0.045;
	private static final double[] y = new double[ROWS + 1], z = new double[ROWS + 1], tilt = new double[ROWS + 1];
	private static double side, ripple;

	/** Nobody can see a cape move more often than this, and building it costs more than drawing it. */
	private static final long REBUILD_NANOS = 1_000_000_000 / 240;
	private static int list;
	private static long built;
	private static Identifier builtFor;

	private CapeCloth() {}

	public static void draw(Cosmetic.Cape cape, ClientPlayerEntity p, float tickDelta) {
		Cosmetic.Skin skin = cape.skin();
		long now = System.nanoTime();
		if (now - built > REBUILD_NANOS || skin.texture() != builtFor) {
			double ticks = Math.min((now - built) / 5e7, 2);
			built = now;
			builtFor = skin.texture();
			bend(p, tickDelta, ticks);
			if (list == 0) list = GL11.glGenLists(1);
			mesh(skin);
		}
		GlStateManager.pushMatrix();
		GlStateManager.translated(0, p.isSneaking() ? 0.125 : 0, p.inventory.getArmor(2) == null ? 0.128 : 0.19);
		GlStateManager.rotatef((float) side / 2, 0, 0, 1);
		GlStateManager.rotatef((float) -side / 3, 0, 1, 0);
		Minecraft.getInstance().getTextureManager().bind(skin.texture());
		GlStateManager.shadeModel(GL11.GL_SMOOTH);
		GlStateManager.disableCull();
		GlStateManager.callList(list);
		GlStateManager.enableCull();
		GlStateManager.shadeModel(GL11.GL_FLAT);
		// Baked colours change the current colour behind the game's back.
		GlStateManager.clearColor();
		GlStateManager.color4f(1, 1, 1, 1);
		GlStateManager.popMatrix();
	}

	/** Works out how far each row leans from how you are moving. */
	private static void bend(ClientPlayerEntity p, float tickDelta, double ticks) {
		double dx = mid(p.lastCapeX, p.capeX, tickDelta) - mid(p.lastX, p.x, tickDelta);
		double dy = mid(p.lastCapeY, p.capeY, tickDelta) - mid(p.lastY, p.y, tickDelta);
		double dz = mid(p.lastCapeZ, p.capeZ, tickDelta) - mid(p.lastZ, p.z, tickDelta);
		double yaw = Math.toRadians(p.lastBodyYaw + (p.bodyYaw - p.lastBodyYaw) * tickDelta), sin = Math.sin(yaw), cos = -Math.cos(yaw);
		double rise = MathHelper.clamp((float) dy * 10, -6, 32), back = Math.max(0, Math.min((dx * sin + dz * cos) * 100, 150));
		side = MathHelper.clamp((float) (dx * cos - dz * sin) * 100, -40, 40);
		double bob = mid(p.lastBob, p.bob, tickDelta), walk = mid(p.lastWalkDistance, p.walkDistance, tickDelta);
		rise += Math.sin(walk * 6) * 32 * bob;
		boolean sneaking = p.isSneaking();
		double lean = 6 + back / 2 + rise + (sneaking ? 25 : 0), wind = Math.min(1, back / 60 + bob * 4);

		// Added up step by step, so speeding up never makes the ripple jump.
		ripple = (ripple + ticks * (0.09 + wind * 0.25)) % (Math.PI * 2);
		double down = 0, out = 0;
		for (int i = 0; i <= ROWS; i++) {
			double share = i / (double) ROWS;
			// The top follows the shoulders, the bottom trails behind and hangs back towards the ground.
			double angle = lean * (0.75 + 0.45 * Math.sin(share * Math.PI) - 0.2 * share);
			angle += Math.sin(ripple - share * 5) * (2.5 + wind * 11) * share;
			tilt[i] = Math.toRadians(Math.clamp(angle, sneaking ? 20 : 2, 100));
			y[i] = down;
			z[i] = out;
			down += Math.cos(tilt[i]) * ROW;
			out += Math.sin(tilt[i]) * ROW;
		}
	}

	private static double mid(double a, double b, float t) {
		return a + (b - a) * t;
	}

	private static void mesh(Cosmetic.Skin skin) {
		double u0 = skin.right(), u1 = skin.left(), v0 = skin.top(), v1 = skin.bottom(), edge = (u1 - u0) / 80;
		BufferBuilder b = Tesselator.getInstance().getBuffer();
		b.begin(GL11.GL_QUADS, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
		for (int i = 0; i < ROWS; i++) {
			int n = i + 1;
			double t = v0 + (v1 - v0) * i / ROWS, l = v0 + (v1 - v0) * n / ROWS;
			for (int s = -1; s <= 1; s += 2) {
				// Outside first, then the darker lining.
				boolean lining = s < 0;
				double lift = lining ? 0 : THICK;
				corner(b, i, lining ? HALF : -HALF, lift, lining ? u1 : u0, t, s);
				corner(b, n, lining ? HALF : -HALF, lift, lining ? u1 : u0, l, s);
				corner(b, n, lining ? -HALF : HALF, lift, lining ? u0 : u1, l, s);
				corner(b, i, lining ? -HALF : HALF, lift, lining ? u0 : u1, t, s);
			}
			for (int s = -1; s <= 1; s += 2) {
				double u = s < 0 ? u0 + edge : u1 - edge;
				hem(b, i, s * HALF, s < 0 ? 0 : THICK, u, t);
				hem(b, n, s * HALF, s < 0 ? 0 : THICK, u, l);
				hem(b, n, s * HALF, s < 0 ? THICK : 0, u, l);
				hem(b, i, s * HALF, s < 0 ? THICK : 0, u, t);
			}
		}
		Voxels.record(list);
	}

	private static void corner(BufferBuilder b, int i, double x, double lift, double u, double v, int side) {
		double sin = Math.sin(tilt[i]), cos = Math.cos(tilt[i]);
		// Rows facing up catch the light. It is in the colour because 1.8.9 rounds slanted normals to nothing.
		int light = (int) ((side < 0 ? 92 : 176) + Math.clamp((sin - Math.sin(tilt[Math.max(0, i - 3)])) * 130, -40, 20));
		b.vertex(x, y[i] - sin * lift, z[i] + cos * lift).texture(u, v).color(light, light, light, 255).normal(0, -1, 0).nextVertex();
	}

	private static void hem(BufferBuilder b, int i, double x, double lift, double u, double v) {
		double sin = Math.sin(tilt[i]), cos = Math.cos(tilt[i]);
		b.vertex(x, y[i] - sin * lift, z[i] + cos * lift).texture(u, v).color(140, 140, 140, 255).normal(0, -1, 0).nextVertex();
	}
}
