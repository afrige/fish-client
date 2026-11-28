package fish.client.performance;

import java.util.Arrays;

/** Ring buffer of frame durations (nanoseconds) with derived statistics. Pure Java for testability. */
public final class FrameStats {
	private final long[] frames;
	private int head;
	private int count;
	private long[] scratch;

	public FrameStats(int capacity) {
		frames = new long[capacity];
		scratch = new long[capacity];
	}

	public void add(long frameNanos) {
		if (frameNanos <= 0) {
			return;
		}
		frames[head] = frameNanos;
		head = (head + 1) % frames.length;
		if (count < frames.length) {
			count++;
		}
	}

	public int count() {
		return count;
	}

	public void clear() {
		head = 0;
		count = 0;
	}

	/** Frame time {@code i} frames ago (0 = most recent). */
	public long get(int ago) {
		if (ago >= count) {
			return 0;
		}
		return frames[Math.floorMod(head - 1 - ago, frames.length)];
	}

	/** Average FPS over frames within the last {@code windowNanos}. */
	public double averageFps(long windowNanos) {
		long total = 0;
		int n = 0;
		for (int i = 0; i < count && total < windowNanos; i++) {
			total += get(i);
			n++;
		}
		return total == 0 ? 0 : n * 1e9 / total;
	}

	public double averageFrameTimeMs(long windowNanos) {
		double fps = averageFps(windowNanos);
		return fps == 0 ? 0 : 1000.0 / fps;
	}

	/**
	 * "1% low": FPS equivalent of the mean of the slowest 1% of frames within the window.
	 * Returns 0 if fewer than 100 frames are available (not measurable).
	 */
	public double percentLowFps(long windowNanos, double fraction) {
		int n = collect(windowNanos);
		if (n < 100) {
			return 0;
		}
		Arrays.sort(scratch, 0, n);
		int worst = Math.max(1, (int) Math.round(n * fraction));
		long sum = 0;
		for (int i = n - worst; i < n; i++) {
			sum += scratch[i];
		}
		return sum == 0 ? 0 : worst * 1e9 / sum;
	}

	public double minFps(long windowNanos) {
		int n = collect(windowNanos);
		long max = 0;
		for (int i = 0; i < n; i++) {
			max = Math.max(max, scratch[i]);
		}
		return max == 0 ? 0 : 1e9 / max;
	}

	public double maxFps(long windowNanos) {
		int n = collect(windowNanos);
		long min = Long.MAX_VALUE;
		for (int i = 0; i < n; i++) {
			min = Math.min(min, scratch[i]);
		}
		return n == 0 ? 0 : 1e9 / min;
	}

	private int collect(long windowNanos) {
		long total = 0;
		int n = 0;
		for (int i = 0; i < count && total < windowNanos; i++) {
			long f = get(i);
			scratch[n++] = f;
			total += f;
		}
		return n;
	}
}
