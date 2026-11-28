package fish.client.utils;

/** Counts real mouse clicks per second using a ring buffer of timestamps (ms). */
public final class CpsTracker {
	private final long[] times = new long[128];
	private int head;
	private int count;
	private long lastClick;

	public synchronized void click(long now) {
		times[head] = now;
		head = (head + 1) % times.length;
		count = Math.min(times.length, count + 1);
		lastClick = now;
	}

	public synchronized int cps(long now) {
		int n = 0;
		for (int i = 0; i < count; i++) {
			long t = times[Math.floorMod(head - 1 - i, times.length)];
			if (now - t <= 1000) {
				n++;
			} else {
				break;
			}
		}
		return n;
	}

	public long lastClick() {
		return lastClick;
	}

	public static final CpsTracker LEFT = new CpsTracker();
	public static final CpsTracker RIGHT = new CpsTracker();
}
