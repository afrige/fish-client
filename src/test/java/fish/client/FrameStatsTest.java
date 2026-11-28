package fish.client;

import static org.junit.jupiter.api.Assertions.*;

import fish.client.performance.FrameStats;
import org.junit.jupiter.api.Test;

class FrameStatsTest {
	private static final long MS = 1_000_000L;

	@Test
	void averagesAndLows() {
		FrameStats f = new FrameStats(1000);
		for (int i = 0; i < 990; i++) {
			f.add(10 * MS);
		}
		for (int i = 0; i < 10; i++) {
			f.add(50 * MS);
		}
		long window = 60_000 * MS;
		assertEquals(1000, f.count());
		assertEquals(10.4, f.averageFrameTimeMs(window), 0.01);
		assertEquals(20.0, f.percentLowFps(window, 0.01), 0.01);
		assertEquals(20.0, f.minFps(window), 0.01);
		assertEquals(100.0, f.maxFps(window), 0.01);
	}

	@Test
	void notEnoughSamplesForOnePercentLow() {
		FrameStats f = new FrameStats(1000);
		for (int i = 0; i < 20; i++) {
			f.add(16 * MS);
		}
		assertTrue(f.percentLowFps(60_000 * MS, 0.01) <= 0);
	}

	@Test
	void ringBufferWraps() {
		FrameStats f = new FrameStats(10);
		for (int i = 1; i <= 25; i++) {
			f.add(i * MS);
		}
		assertEquals(10, f.count());
		assertEquals(25 * MS, f.get(0));
		assertEquals(16 * MS, f.get(9));
	}
}
