package lol.realcat.simpleclient.fx;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class RagdollTest {
	/** Throws it inside a box 10 wide with its floor at 0, and returns the seconds until it stands again. */
	private static double fly(Ragdoll b, double fps, double vx, double vy) {
		b.y = 2;
		b.grab();
		b.vx = vx;
		b.vy = vy;
		b.letGo();
		Ragdoll.Room room = (axis, by) -> switch (axis) {
			case 0 -> Math.clamp(b.x + by, -5, 5) - b.x;
			case 1 -> Math.max(b.y + by, 0) - b.y;
			default -> by;
		};
		double time = 0;
		while (b.state != Ragdoll.State.STANDING) {
			b.step(1 / fps, room);
			time += 1 / fps;
			assertTrue(b.y >= 0 && Math.abs(b.x) <= 5, "went through a wall");
			assertTrue(time < 15, "never got up again");
		}
		return time;
	}

	@Test
	void bouncesThenGetsUp() {
		Ragdoll b = new Ragdoll(1);
		double time = fly(b, 200, 6, 5);
		assertTrue(time > 1, "stood up in mid-air");
		assertTrue(b.bump() > 2, "never bumped into anything");
		assertEquals(0, b.y, 0.02);
	}

	@Test
	void onlyHardHitsMakeItDizzy() {
		Ragdoll soft = new Ragdoll(1), hard = new Ragdoll(1);
		assertTrue(fly(hard, 200, 30, 4) - fly(soft, 200, 1, 0) > 1.5, "a hard throw should keep it down for longer");
	}

	@Test
	void fliesTheSameAtAnyFrameRate() {
		Ragdoll slow = new Ragdoll(1), fast = new Ragdoll(1);
		fly(slow, 60, 4, 6);
		fly(fast, 1000, 4, 6);
		assertEquals(fast.x, slow.x, 0.6);
	}

	@Test
	void aThrowHasATopSpeed() {
		Ragdoll b = new Ragdoll(1);
		b.vx = 900;
		b.letGo();
		assertTrue(b.vx <= 32);
	}
}
