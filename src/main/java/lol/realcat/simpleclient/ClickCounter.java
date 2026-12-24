package lol.realcat.simpleclient;

import java.util.ArrayDeque;

/** Clicks in the last second. Times are in milliseconds. */
public final class ClickCounter {
	private final ArrayDeque<Long> clicks = new ArrayDeque<>();

	public void click(long now) {
		clicks.addLast(now);
	}

	public int cps(long now) {
		while (!clicks.isEmpty() && now - clicks.peekFirst() >= 1000) clicks.removeFirst();
		return clicks.size();
	}
}
