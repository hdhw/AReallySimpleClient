package lol.realcat.simpleclient.fx;

import java.util.ArrayList;
import java.util.List;
import lol.realcat.simpleclient.Colors;
import lol.realcat.simpleclient.Modules;
import lol.realcat.simpleclient.Waypoints;
import lol.realcat.simpleclient.ui.Type;
import lol.realcat.simpleclient.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;

/** Things that belong to a spot in the world: waypoints, chunk edges, footprints and the hat of light. */
final class Places {
	private record Step(double x, double y, double z, double yaw, boolean left, long born) {}

	private static final long STEP_MS = 6000;
	private static final List<Step> STEPS = new ArrayList<>();
	private static double lastX, lastZ;
	private static boolean left;
	/** How many item names the last frame had, for the tests. */
	private static int labels;

	private Places() {}

	static boolean busy() {
		return !STEPS.isEmpty() || Modules.CHUNK_BORDERS.enabled() || Modules.LIGHT_HAT.enabled() || Modules.ITEM_LABELS.enabled() || Modules.WAYPOINTS.enabled() && !Waypoints.here().isEmpty();
	}

	static void tick(Minecraft mc) {
		var me = mc.player;
		long now = System.currentTimeMillis();
		STEPS.removeIf(s -> now - s.born > STEP_MS);
		double moved = Math.hypot(me.x - lastX, me.z - lastZ);
		if (moved > 10) STEPS.clear();
		if (moved < 0.85) return;
		lastX = me.x;
		lastZ = me.z;
		if (!Modules.FOOTPRINTS.enabled() || !me.onGround || me.isInvisible() || me.vehicle != null || moved > 10) return;
		left = !left;
		double yaw = Math.toRadians(me.bodyYaw), side = left ? 0.14 : -0.14;
		STEPS.add(new Step(me.x + Math.cos(yaw) * side, me.y + 0.02 + WorldFx.snow(me.world, me.x, me.y, me.z), me.z + Math.sin(yaw) * side, yaw, left, now));
	}

	static void render(Minecraft mc, float t) {
		if (!STEPS.isEmpty()) footprints();
		if (Modules.CHUNK_BORDERS.enabled()) chunk(mc.player);
		if (Modules.ITEM_LABELS.enabled()) items(mc, t);
		if (Modules.LIGHT_HAT.enabled() && mc.options.perspective != 0 && !mc.player.isInvisible() && Emotes.playing() == null && !Modules.UPSIDE_DOWN.get()) hat(mc.player, t);
	}

	/** Walls and blocks cover these, so they never show an item you couldn't see anyway. */
	private static void items(Minecraft mc, float t) {
		labels = 0;
		for (var e : mc.world.getEntities()) {
			if (!(e instanceof ItemEntity item) || item.squaredDistanceTo(mc.player) > 64) continue;
			ItemStack stack = item.getItem();
			String name = net.minecraft.text.Formatting.strip(stack.getHoverName()) + (stack.size > 1 ? " x" + stack.size : "");
			GlStateManager.pushMatrix();
			WorldFx.billboard(item.prevX + (item.x - item.prevX) * t, item.prevY + (item.y - item.prevY) * t + 0.85, item.prevZ + (item.z - item.prevZ) * t, 0.011);
			double w = Type.STRONG.width(name) + 12;
			Ui.round(-w / 2, -8, w, 16, 8, 0xC81A1524, 0xC81A1524);
			Type.STRONG.center(name, -w / 2, w, 0, 0xFF000000 | mc.textRenderer.getColor(stack.getRarity().formatting.toString().charAt(1)));
			GlStateManager.popMatrix();
			labels++;
		}
	}

	private static void footprints() {
		var out = WorldFx.begin();
		long now = System.currentTimeMillis();
		boolean paws = Modules.FOOT_KIND.get().equals("Paws");
		int rgb = Colors.of(Modules.FOOT_COLOR.get());
		for (Step s : STEPS) {
			double alpha = 0.75 * Math.min(1, (STEP_MS - now + s.born) / 2000.0);
			if (paws) {
				flat(out, s, 0, -0.03, 0.075, 0.06, rgb, alpha);
				for (int toe = -1; toe <= 1; toe++) flat(out, s, toe * 0.065, 0.075 - Math.abs(toe) * 0.02, 0.026, 0.032, rgb, alpha);
			} else {
				flat(out, s, 0, 0.05, 0.065, 0.085, rgb, alpha);
				flat(out, s, 0, -0.1, 0.055, 0.04, rgb, alpha);
			}
		}
		WorldFx.end();
	}

	/** A small flat box: {@code side} and {@code front} from the middle of the foot. */
	private static void flat(BufferBuilder out, Step s, double side, double front, double w, double h, int rgb, double alpha) {
		double cos = Math.cos(s.yaw), sin = Math.sin(s.yaw);
		for (int[] c : new int[][] {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}}) {
			double a = side + c[0] * w, b = front + c[1] * h;
			WorldFx.vertex(out, s.x + a * cos - b * sin - WorldFx.camX, s.y - WorldFx.camY, s.z + a * sin + b * cos - WorldFx.camZ, rgb, alpha);
		}
	}

	/** The walls of the chunk you're in, as a grid. */
	private static void chunk(PlayerEntity me) {
		double x0 = Math.floor(me.x / 16) * 16 - WorldFx.camX, z0 = Math.floor(me.z / 16) * 16 - WorldFx.camZ, base = Math.floor(me.y / 8) * 8 - WorldFx.camY, low = base - 24, high = base + 32;
		int rgb = Colors.of(Modules.CHUNK_COLOR.get());
		var out = WorldFx.begin();
		for (int i = 0; i <= 16; i += 4) {
			double thick = i % 16 == 0 ? 0.04 : 0.015, alpha = i % 16 == 0 ? 0.9 : 0.45;
			for (double[] p : new double[][] {{x0 + i, z0}, {x0 + i, z0 + 16}, {x0, z0 + i}, {x0 + 16, z0 + i}}) {
				WorldFx.box(out, p[0] - thick, low, p[1] - thick, p[0] + thick, high, p[1] + thick, rgb, alpha);
			}
		}
		for (double y = low; y <= high; y += 8) {
			for (double z : new double[] {z0, z0 + 16}) WorldFx.box(out, x0, y - 0.015, z - 0.015, x0 + 16, y + 0.015, z + 0.015, rgb, 0.45);
			for (double x : new double[] {x0, x0 + 16}) WorldFx.box(out, x - 0.015, y - 0.015, z0, x + 0.015, y + 0.015, z0 + 16, rgb, 0.45);
		}
		WorldFx.end();
	}

	private static void hat(PlayerEntity me, float t) {
		double size = Modules.YOUR_SIZE.enabled() ? Modules.BODY_SIZE.get() / 100 : 1;
		double x = me.prevX + (me.x - me.prevX) * t - WorldFx.camX, y = me.prevY + (me.y - me.prevY) * t - WorldFx.camY + (me.isSneaking() ? 1.62 : 1.86) * size, z = me.prevZ + (me.z - me.prevZ) * t - WorldFx.camZ;
		double wide = 0.68 * size, tall = 0.32 * size;
		String color = Modules.LIGHT_HAT_COLOR.get();
		var out = WorldFx.begin();
		for (int i = 0; i < 48; i++) {
			double a = i * Math.PI / 24, b = (i + 1) * Math.PI / 24;
			int ca = color.equals("Chroma") ? wheel(i / 48.0) : Colors.of(color), cb = color.equals("Chroma") ? wheel((i + 1) / 48.0) : ca;
			WorldFx.vertex(out, x, y + tall, z, ca, 0.75);
			WorldFx.vertex(out, x, y + tall, z, cb, 0.75);
			WorldFx.vertex(out, x + Math.cos(b) * wide, y, z + Math.sin(b) * wide, cb, 0.4);
			WorldFx.vertex(out, x + Math.cos(a) * wide, y, z + Math.sin(a) * wide, ca, 0.4);
		}
		WorldFx.end();
	}

	private static int wheel(double at) {
		return java.awt.Color.HSBtoRGB((float) (at + System.currentTimeMillis() % 5000 / 5000.0), 0.6f, 1);
	}

	/** Drawn last and over everything, because a waypoint behind a hill is still where you want to go. */
	static void waypoints(Minecraft mc) {
		List<Waypoints.Point> points = Waypoints.shown();
		if (points.isEmpty()) return;
		GlStateManager.disableDepthTest();
		for (Waypoints.Point p : points) {
			double x = p.x() + 0.5 - WorldFx.camX, y = p.y() + 1.6 - WorldFx.camY, z = p.z() + 0.5 - WorldFx.camZ, d = Math.sqrt(x * x + y * y + z * z);
			// Gone once you're there, or the beam would fill the screen. In third person the camera can be closer than you are.
			double near = Math.min(Math.hypot(x, z), Math.hypot(p.x() + 0.5 - mc.player.x, p.z() + 0.5 - mc.player.z));
			if (near < 3) continue;
			// Pulled closer so it is never past the edge of what the game draws. From the camera that looks the same.
			double k = Math.min(1, 20 / d), alpha = Math.min(1, (near - 3) / 3);
			int rgb = Colors.of(p.color()) & 0xFFFFFF;
			if (Modules.WAYPOINT_BEAM.get()) beam(x * k, (y - 1.6) * k, z * k, Math.max(0.12 * k, 0.03), 60 * k, rgb, alpha);
			GlStateManager.pushMatrix();
			WorldFx.billboard(WorldFx.camX + x * k, WorldFx.camY + y * k, WorldFx.camZ + z * k, d * k * 0.0028 * Modules.WAYPOINT_SIZE.get() / 100);
			String far = d < 1000 ? (int) d + " m" : String.format(java.util.Locale.ROOT, "%.1f km", d / 1000);
			double name = Type.STRONG.width(p.name()), w = name + Type.SMALL.width(far) + 25;
			int back = (int) (alpha * 0xC8) << 24 | 0x1A1524, ink = (int) (alpha * 255) << 24;
			Ui.round(-w / 2, -8, w, 16, 8, back, back);
			Ui.round(-w / 2 + 6, -2.5, 5, 5, 2.5, ink | rgb, ink | rgb);
			Type.STRONG.draw(p.name(), -w / 2 + 15, 0, ink | 0xFFFFFF);
			Type.SMALL.draw(far, -w / 2 + 19 + name, 0, ink | 0xC9BFD6);
			GlStateManager.popMatrix();
		}
		GlStateManager.enableDepthTest();
	}

	private static void beam(double x, double y, double z, double half, double tall, int rgb, double alpha) {
		double away = Math.max(Math.hypot(x, z), 1e-3), sx = -z / away * half, sz = x / away * half;
		var out = WorldFx.begin();
		WorldFx.vertex(out, x - sx, y, z - sz, rgb, 0.55 * alpha);
		WorldFx.vertex(out, x + sx, y, z + sz, rgb, 0.55 * alpha);
		WorldFx.vertex(out, x + sx, y + tall, z + sz, rgb, 0);
		WorldFx.vertex(out, x - sx, y + tall, z - sz, rgb, 0);
		WorldFx.end();
	}
}
