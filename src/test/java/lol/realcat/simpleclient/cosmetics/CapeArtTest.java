package lol.realcat.simpleclient.cosmetics;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.function.IntFunction;
import org.junit.jupiter.api.Test;

class CapeArtTest {
	private static final List<IntFunction<CapeArt.Art>> MOVING = List.of(CapeArt::midnight, CapeArt::moonCat, CapeArt::galaxy, CapeArt::aurora, CapeArt::sunset, CapeArt::synthwave,
			CapeArt::sakura, CapeArt::koi, CapeArt::ocean, CapeArt::lava, CapeArt::snowfall, CapeArt::stainedGlass);

	/** A cape that doesn't end where it began would visibly jump every few seconds. */
	@Test
	void movingCapesLoopWithoutAJump() {
		for (int i = 0; i < MOVING.size(); i++) {
			var art = MOVING.get(i).apply(0x4D8DFF);
			int jumps = 0, moved = 0;
			for (int y = 0; y < CapeArt.H; y++) for (int x = 0; x < CapeArt.W; x++) {
				if (distance(art.at(x, y, 0), art.at(x, y, 1)) > 6) jumps++;
				if (distance(art.at(x, y, 0), art.at(x, y, 0.37)) > 6) moved++;
			}
			// Rounding can flip a few pixels right on an edge.
			assertTrue(jumps < 12, "cape " + i + " jumps at " + jumps + " pixels");
			assertTrue(moved > 20, "cape " + i + " doesn't move");
		}
	}

	private static int distance(int a, int b) {
		return Math.abs((a >> 16 & 255) - (b >> 16 & 255)) + Math.abs((a >> 8 & 255) - (b >> 8 & 255)) + Math.abs((a & 255) - (b & 255));
	}
}
