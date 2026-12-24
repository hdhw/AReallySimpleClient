package lol.realcat.simpleclient;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ClickCounterTest {
	@Test
	void countsOnlyTheLastSecond() {
		ClickCounter c = new ClickCounter();
		assertEquals(0, c.cps(0));
		c.click(0);
		c.click(500);
		c.click(999);
		assertEquals(3, c.cps(999));
		assertEquals(2, c.cps(1000));
		assertEquals(0, c.cps(5000));
	}
}
