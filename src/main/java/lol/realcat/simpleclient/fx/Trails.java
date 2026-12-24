package lol.realcat.simpleclient.fx;

import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lol.realcat.simpleclient.Colors;
import lol.realcat.simpleclient.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.ThrownEntity;
import net.minecraft.world.World;

/** The ribbon behind you, the ones behind your own pearls and arrows, and the rings where you jump and land. */
final class Trails {
	private record Point(double x, double y, double z) {}

	private record Ring(double x, double y, double z, long born, double size) {}

	private static final long RING_MS = 650;
	private static final List<Point> PATH = new ArrayList<>();
	private static final Map<Entity, List<Point>> SHOTS = new LinkedHashMap<>();
	private static final List<Ring> RINGS = new ArrayList<>();
	private static World world;
	private static boolean ground = true;
	private static float fallen;
	private static long used;

	private Trails() {}

	static boolean busy() {
		return !PATH.isEmpty() || !SHOTS.isEmpty() || !RINGS.isEmpty();
	}

	static void tick(Minecraft mc) {
		var me = mc.player;
		if (world != mc.world) {
			world = mc.world;
			PATH.clear();
			SHOTS.clear();
			RINGS.clear();
			ground = true;
		}
		long now = System.currentTimeMillis();
		follow(PATH, me, Modules.TRAIL.enabled() && !me.isInvisible(), Modules.TRAIL_LENGTH.get().intValue());

		if (Modules.JUMP_RINGS.enabled() && !me.isInvisible() && me.vehicle == null) {
			if (ground && !me.onGround && me.velocityY > 0) RINGS.add(ring(me.prevX, me.prevY, me.prevZ, now, 1.1));
			if (!ground && me.onGround && fallen > 0.4) RINGS.add(ring(me.x, me.y, me.z, now, Math.min(1.3 + fallen * 0.18, 3)));
		}
		ground = me.onGround;
		fallen = me.onGround ? 0 : Math.max(fallen, me.fallDistance);
		RINGS.removeIf(r -> now - r.born > RING_MS);

		if (mc.options.useKey.isPressed()) used = now;
		if (Modules.SHOT_TRAILS.enabled() && now - used < 800) for (Entity e : mc.world.getEntities()) {
			// The game isn't told who threw something, so yours are the ones that appear next to you just after you used an item.
			if ((e instanceof ArrowEntity || e instanceof ThrownEntity) && e.ticks < 3 && e.distanceTo(me) < 4) SHOTS.computeIfAbsent(e, k -> new ArrayList<>());
		}
		SHOTS.entrySet().removeIf(s -> {
			follow(s.getValue(), s.getKey(), !s.getKey().removed, 25);
			return s.getKey().removed && s.getValue().isEmpty();
		});
	}

	private static Ring ring(double x, double y, double z, long now, double size) {
		return new Ring(x, y + WorldFx.snow(world, x, y, z), z, now, size);
	}

	/** Adds where something is now and forgets the oldest spot. A trail catches up when its owner stops. */
	private static void follow(List<Point> path, Entity e, boolean on, int length) {
		Point last = path.isEmpty() ? null : path.getLast();
		double moved = last == null ? 1 : Math.sqrt(Math.pow(e.x - last.x, 2) + Math.pow(e.y - last.y, 2) + Math.pow(e.z - last.z, 2));
		if (moved > 8 && last != null) path.clear();
		boolean add = on && moved > 0.01;
		if (add) path.add(new Point(e.x, e.y, e.z));
		if (!add && !path.isEmpty()) path.removeFirst();
		while (path.size() > length) path.removeFirst();
	}

	private static int color(String name, double along) {
		return name.equals("Chroma") ? Color.HSBtoRGB((float) (along * 0.8 + System.currentTimeMillis() % 4000 / 4000.0), 0.55f, 1) : Colors.of(name);
	}

	static void render(Minecraft mc, float t) {
		if (!busy()) return;
		var out = WorldFx.begin();
		var me = mc.player;
		int n = PATH.size();
		double mx = me.prevX + (me.x - me.prevX) * t, my = me.prevY + (me.y - me.prevY) * t, mz = me.prevZ + (me.z - me.prevZ) * t;
		for (int i = 0; i + 1 < n; i++) {
			// The newest piece ends at you, not at where you were last tick.
			Point a = PATH.get(i), b = i + 2 < n ? PATH.get(i + 1) : new Point(mx, my, mz);
			double from = i / (n - 1.0), to = (i + 1) / (n - 1.0);
			int ca = color(Modules.TRAIL_COLOR.get(), from), cb = color(Modules.TRAIL_COLOR.get(), to);
			// Strongest in the middle, fading out to the top and bottom.
			band(out, a, b, 0.15, 0.85, ca, cb, 0, from * 0.6, 0, to * 0.6);
			band(out, a, b, 0.85, 1.65, ca, cb, from * 0.6, 0, to * 0.6, 0);
			// From straight behind the ribbon is only a line, so these keep it visible from everywhere.
			for (double up = 0.25; up < 1.5; up += 0.5) thread(out, a, b, up, 0.3, from, to, ca, cb);
		}
		for (var s : SHOTS.entrySet()) {
			Entity e = s.getKey();
			List<Point> path = s.getValue();
			for (int i = 0; i + 1 < path.size(); i++) {
				Point a = path.get(i), b = path.get(i + 1);
				if (i + 2 == path.size() && !e.removed) b = new Point(e.prevX + (e.x - e.prevX) * t, e.prevY + (e.y - e.prevY) * t, e.prevZ + (e.z - e.prevZ) * t);
				double from = i / (path.size() - 1.0), to = (i + 1) / (path.size() - 1.0);
				thread(out, a, b, 0.1, 0.22, from, to, color(Modules.SHOT_COLOR.get(), from), color(Modules.SHOT_COLOR.get(), to));
			}
		}
		long now = System.currentTimeMillis();
		for (Ring r : RINGS) {
			double p = (now - r.born) / (double) RING_MS, grow = 1 - Math.pow(1 - p, 3), outer = 0.3 + r.size * grow, inner = outer * (0.45 + 0.45 * p);
			for (int i = 0; i < 40; i++) {
				double a = i * Math.PI / 20, b = (i + 1) * Math.PI / 20, y = r.y + 0.03 - WorldFx.camY, x = r.x - WorldFx.camX, z = r.z - WorldFx.camZ;
				int ca = color(Modules.JUMP_COLOR.get(), i / 40.0), cb = color(Modules.JUMP_COLOR.get(), (i + 1) / 40.0);
				WorldFx.vertex(out, x + Math.cos(a) * inner, y, z + Math.sin(a) * inner, ca, 0);
				WorldFx.vertex(out, x + Math.cos(a) * outer, y, z + Math.sin(a) * outer, ca, 0.85 * (1 - p));
				WorldFx.vertex(out, x + Math.cos(b) * outer, y, z + Math.sin(b) * outer, cb, 0.85 * (1 - p));
				WorldFx.vertex(out, x + Math.cos(b) * inner, y, z + Math.sin(b) * inner, cb, 0);
			}
		}
		WorldFx.end();
	}

	private static void band(net.minecraft.client.render.vertex.BufferBuilder out, Point a, Point b, double low, double high, int ca, int cb, double aLow, double aHigh, double bLow, double bHigh) {
		double x = WorldFx.camX, y = WorldFx.camY, z = WorldFx.camZ;
		WorldFx.vertex(out, a.x - x, a.y + low - y, a.z - z, ca, aLow);
		WorldFx.vertex(out, b.x - x, b.y + low - y, b.z - z, cb, bLow);
		WorldFx.vertex(out, b.x - x, b.y + high - y, b.z - z, cb, bHigh);
		WorldFx.vertex(out, a.x - x, a.y + high - y, a.z - z, ca, aHigh);
	}

	/** A thin ribbon that always shows its flat side. */
	private static void thread(net.minecraft.client.render.vertex.BufferBuilder out, Point a, Point b, double up, double wide, double from, double to, int ca, int cb) {
		double ax = a.x - WorldFx.camX, ay = a.y + up - WorldFx.camY, az = a.z - WorldFx.camZ, bx = b.x - WorldFx.camX, by = b.y + up - WorldFx.camY, bz = b.z - WorldFx.camZ;
		double dx = bx - ax, dy = by - ay, dz = bz - az, sx = dy * bz - dz * by, sy = dz * bx - dx * bz, sz = dx * by - dy * bx, length = Math.sqrt(sx * sx + sy * sy + sz * sz);
		if (length < 1e-6) return;
		sx /= length;
		sy /= length;
		sz /= length;
		for (int side = -1; side <= 1; side += 2) {
			double wa = wide * from * side, wb = wide * to * side;
			WorldFx.vertex(out, ax, ay, az, ca, from);
			WorldFx.vertex(out, bx, by, bz, cb, to);
			WorldFx.vertex(out, bx + sx * wb, by + sy * wb, bz + sz * wb, cb, 0);
			WorldFx.vertex(out, ax + sx * wa, ay + sy * wa, az + sz * wa, ca, 0);
		}
	}
}
