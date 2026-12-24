package lol.realcat.simpleclient.cosmetics;

/** Colour maths shared by the capes and the voxel models. */
final class Paint {
	private Paint() {}

	static int mix(int a, int b, double t) {
		t = Math.clamp(t, 0, 1);
		int out = 0;
		for (int shift = 0; shift <= 16; shift += 8) {
			int ca = a >> shift & 255, cb = b >> shift & 255;
			out |= (int) (ca + (cb - ca) * t) << shift;
		}
		return out;
	}

	/** Below 1 darkens towards violet, above 1 lightens towards cream. Straight black and white look flat. */
	static int shade(int rgb, double amount) {
		return amount < 1 ? mix(0x140A28, rgb, amount) : mix(rgb, 0xFFF6DC, amount - 1);
	}

	/** Several colours blended along 0 to 1. */
	static int ramp(double t, int... colors) {
		double at = Math.clamp(t, 0, 1) * (colors.length - 1);
		int i = Math.min((int) at, colors.length - 2);
		return mix(colors[i], colors[i + 1], at - i);
	}

	/** A fixed random number from 0 to 1 for a pair of whole numbers. */
	static double hash(int x, int y) {
		int h = x * 374761393 + y * 668265263;
		h = (h ^ h >>> 13) * 1274126177;
		return ((h ^ h >>> 16) & 0xFFFF) / 65535.0;
	}

	/** Smooth random hills that repeat every {@code wrap} units downwards, so scrolling art can loop. */
	static double noise(double x, double y, int wrap) {
		int ix = (int) Math.floor(x), iy = (int) Math.floor(y);
		double fx = x - ix, fy = y - iy;
		fx = fx * fx * (3 - 2 * fx);
		fy = fy * fy * (3 - 2 * fy);
		int top = Math.floorMod(iy, wrap), bottom = Math.floorMod(iy + 1, wrap);
		double a = hash(ix, top) + (hash(ix + 1, top) - hash(ix, top)) * fx;
		double b = hash(ix, bottom) + (hash(ix + 1, bottom) - hash(ix, bottom)) * fx;
		return a + (b - a) * fy;
	}
}
