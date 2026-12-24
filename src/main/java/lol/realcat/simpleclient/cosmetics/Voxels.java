package lol.realcat.simpleclient.cosmetics;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import org.lwjgl.opengl.GL11;

/**
 * A block of coloured cells, drawn in one call. Corners are shaded where cells meet, which is what gives the models their depth.
 * x is the wearer's left, y is up and z points backwards.
 */
public final class Voxels {
	interface Sheet {
		/** The colour at a cell, or {@link #NONE}. */
		int at(int x, int y);
	}

	static final int NONE = -1;
	private static final int[][] FACES = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
	private final Map<Integer, Integer> cells = new HashMap<>();
	private final double size;
	private boolean lit;
	private int list;

	/** {@code size} is how wide one cell is, in the player model's own pixels. */
	Voxels(double size) {
		this.size = size;
	}

	/** Lights the sides almost as much as the top. Thin upright shapes like wings look dull without it. */
	Voxels lit() {
		lit = true;
		return this;
	}

	private static int key(int x, int y, int z) {
		return x + 512 << 20 | y + 512 << 10 | z + 512;
	}

	Voxels set(int x, int y, int z, int rgb) {
		if (rgb != NONE) cells.put(key(x, y, z), rgb & 0xFFFFFF);
		return this;
	}

	Voxels box(int x, int y, int z, int w, int h, int d, int rgb) {
		for (int i = 0; i < w; i++) for (int j = 0; j < h; j++) for (int k = 0; k < d; k++) set(x + i, y + j, z + k, rgb);
		return this;
	}

	Voxels clear(int x, int y, int z, int w, int h, int d) {
		for (int i = 0; i < w; i++) for (int j = 0; j < h; j++) for (int k = 0; k < d; k++) cells.remove(key(x + i, y + j, z + k));
		return this;
	}

	/** An ellipsoid around a point. Cell centres sit on halves, so 0,0,0 is the middle of the model. */
	Voxels ball(double cx, double cy, double cz, double rx, double ry, double rz, int rgb) {
		for (int x = (int) Math.floor(cx - rx); x <= cx + rx; x++) for (int y = (int) Math.floor(cy - ry); y <= cy + ry; y++) for (int z = (int) Math.floor(cz - rz); z <= cz + rz; z++) {
			double a = (x + 0.5 - cx) / rx, b = (y + 0.5 - cy) / ry, c = (z + 0.5 - cz) / rz;
			if (a * a + b * b + c * c <= 1) set(x, y, z, rgb);
		}
		return this;
	}

	/** An upright ring, or a full disc when {@code inner} is 0. */
	Voxels ring(double cx, int y, double cz, int h, double outer, double inner, int rgb) {
		for (int x = (int) Math.floor(cx - outer); x <= cx + outer; x++) for (int z = (int) Math.floor(cz - outer); z <= cz + outer; z++) {
			double r = Math.hypot(x + 0.5 - cx, z + 0.5 - cz);
			if (r <= outer && r >= inner) box(x, y, z, 1, h, 1, rgb);
		}
		return this;
	}

	/** Flat art standing upright, {@code d} cells thick. */
	Voxels sheet(int x0, int y0, int z, int w, int h, int d, Sheet art) {
		for (int x = x0; x < x0 + w; x++) for (int y = y0; y < y0 + h; y++) for (int k = 0; k < d; k++) set(x, y, z + k, art.at(x, y));
		return this;
	}

	boolean isEmpty() {
		return cells.isEmpty();
	}

	void draw() {
		if (list == 0) compile();
		GlStateManager.callList(list);
	}

	void free() {
		if (list != 0) GL11.glDeleteLists(list, 1);
		list = 0;
	}

	private void compile() {
		list = GL11.glGenLists(1);
		BufferBuilder out = Tesselator.getInstance().getBuffer();
		out.begin(GL11.GL_QUADS, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
		cells.forEach((key, rgb) -> {
			int x = (key >> 20 & 1023) - 512, y = (key >> 10 & 1023) - 512, z = (key & 1023) - 512;
			for (int[] n : FACES) if (!filled(x + n[0], y + n[1], z + n[2])) face(out, x, y, z, n, rgb);
		});
		record(list);
	}

	/** Stores what is in the shared buffer as a display list. */
	static void record(int list) {
		// Argentum sends the current position to the graphics card late, at the next draw. Drawing nothing first keeps that out of the recording.
		GlStateManager.callList(0);
		GL11.glNewList(list, GL11.GL_COMPILE);
		Tesselator.getInstance().end();
		GL11.glEndList();
	}

	private boolean filled(int x, int y, int z) {
		return cells.containsKey(key(x, y, z));
	}

	private void face(BufferBuilder out, int x, int y, int z, int[] n, int rgb) {
		// Two directions along the face, ordered so every face winds the same way as the game's own models.
		int ax = Math.abs(n[0]), ay = Math.abs(n[1]), az = Math.abs(n[2]);
		int[] u = {ay, az, ax}, v = {az, ax, ay};
		if (n[0] + n[1] + n[2] < 0) {
			int[] swap = u;
			u = v;
			v = swap;
		}
		double grain = 0.97 + (x * 7919 + y * 104729 + z * 1299709 & 15) / 15.0 * 0.05;
		// 1.8.9 rounds slanted normals to nothing, so lit shapes point every face up and carry their shading in the colour.
		if (lit) grain *= n[1] > 0 ? 1 : n[1] == 0 ? 0.93 : 0.7;
		int[] a = {-1, 1, 1, -1}, b = {-1, -1, 1, 1};
		double[] light = new double[4];
		for (int i = 0; i < 4; i++) light[i] = corner(x + n[0], y + n[1], z + n[2], u, v, a[i], b[i]) * grain;
		// Split the quad along its brighter diagonal, or the shading shows a crease.
		int first = light[0] + light[2] < light[1] + light[3] ? 1 : 0;
		for (int j = 0; j < 4; j++) {
			int i = j + first & 3;
			double su = a[i] * 0.5, sv = b[i] * 0.5;
			double px = x + 0.5 + n[0] * 0.5 + u[0] * su + v[0] * sv;
			double py = y + 0.5 + n[1] * 0.5 + u[1] * su + v[1] * sv;
			double pz = z + 0.5 + n[2] * 0.5 + u[2] * su + v[2] * sv;
			double s = size / 16;
			out.vertex(px * s, -py * s, pz * s).texture(0.5, 0.5)
					.color((int) Math.min(255, (rgb >> 16 & 255) * light[i]), (int) Math.min(255, (rgb >> 8 & 255) * light[i]), (int) Math.min(255, (rgb & 255) * light[i]), 255)
					.normal(lit ? 0 : n[0], lit ? -1 : -n[1], lit ? 0 : n[2]).nextVertex();
		}
	}

	/** How open one corner of a face is: 1 with nothing around it, darker for each cell that boxes it in. */
	private double corner(int x, int y, int z, int[] u, int[] v, int a, int b) {
		boolean s1 = filled(x + u[0] * a, y + u[1] * a, z + u[2] * a), s2 = filled(x + v[0] * b, y + v[1] * b, z + v[2] * b);
		boolean c = filled(x + u[0] * a + v[0] * b, y + u[1] * a + v[1] * b, z + u[2] * a + v[2] * b);
		int blocked = s1 && s2 ? 3 : (s1 ? 1 : 0) + (s2 ? 1 : 0) + (c ? 1 : 0);
		return 1 - blocked * 0.13;
	}
}
