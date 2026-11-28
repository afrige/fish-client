package fish.client.performance;

import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import net.minecraft.client.Minecraft;

/**
 * Collects real measurements: per-frame timings (from a GameRenderer hook), JVM memory,
 * process CPU load (when the JVM exposes it) and GPU identification strings.
 */
public final class PerformanceMonitor {
	public static final long WINDOW = 5_000_000_000L;
	public static final int HISTORY = 120;

	private final FrameStats frames = new FrameStats(4096);
	private final float[] fpsHistory = new float[HISTORY];
	private final float[] memHistory = new float[HISTORY];
	private int historyHead;
	private int historyCount;
	private long lastFrame;
	private long lastSample;
	private final long sessionStart = System.currentTimeMillis();

	private double avgFps;
	private double low1;
	private double minFps;
	private double frameTimeMs;
	private double cpuLoad = -1;
	private long lastGcCount;
	private long gcCountDelta;
	private String gpuRenderer;
	private String gpuVendor;
	private String gpuBackend;
	private final OperatingSystemMXBean os = ManagementFactory.getOperatingSystemMXBean();

	/** Called at the start of every rendered frame. */
	public void onFrame() {
		long now = System.nanoTime();
		if (lastFrame != 0) {
			frames.add(now - lastFrame);
		}
		lastFrame = now;
	}

	/** Called every client tick; samples aggregated statistics every 500 ms. */
	public void tick() {
		long now = System.nanoTime();
		if (now - lastSample < 500_000_000L) {
			return;
		}
		lastSample = now;
		avgFps = frames.averageFps(WINDOW);
		low1 = frames.percentLowFps(WINDOW, 0.01);
		minFps = frames.minFps(WINDOW);
		frameTimeMs = frames.averageFrameTimeMs(1_000_000_000L);
		if (os instanceof com.sun.management.OperatingSystemMXBean sun) {
			double load = sun.getProcessCpuLoad();
			cpuLoad = load >= 0 ? load : -1;
		}
		long gc = 0;
		for (GarbageCollectorMXBean b : ManagementFactory.getGarbageCollectorMXBeans()) {
			gc += Math.max(0, b.getCollectionCount());
		}
		gcCountDelta = lastGcCount == 0 ? 0 : gc - lastGcCount;
		lastGcCount = gc;
		fpsHistory[historyHead] = Minecraft.getInstance().getFps();
		memHistory[historyHead] = (float) usedMemory() / Math.max(1, maxMemory());
		historyHead = (historyHead + 1) % HISTORY;
		historyCount = Math.min(HISTORY, historyCount + 1);
	}

	public FrameStats frames() {
		return frames;
	}

	public int currentFps() {
		return Minecraft.getInstance().getFps();
	}

	public double averageFps() {
		return avgFps;
	}

	/** 0 when not yet measurable. */
	public double onePercentLow() {
		return low1;
	}

	public double minFps() {
		return minFps;
	}

	public double frameTimeMs() {
		return frameTimeMs;
	}

	public long sessionStart() {
		return sessionStart;
	}

	/** Process CPU load 0..1, or -1 if unavailable. */
	public double cpuLoad() {
		return cpuLoad;
	}

	public int cpuCores() {
		return Runtime.getRuntime().availableProcessors();
	}

	public long gcSinceLastSample() {
		return gcCountDelta;
	}

	public long usedMemory() {
		Runtime r = Runtime.getRuntime();
		return r.totalMemory() - r.freeMemory();
	}

	public long allocatedMemory() {
		return Runtime.getRuntime().totalMemory();
	}

	public long maxMemory() {
		return Runtime.getRuntime().maxMemory();
	}

	public long availableMemory() {
		return maxMemory() - usedMemory();
	}

	public int historyCount() {
		return historyCount;
	}

	/** History sample {@code i} (0 = oldest). */
	public float fpsHistory(int i) {
		return fpsHistory[Math.floorMod(historyHead - historyCount + i, HISTORY)];
	}

	public float memoryHistory(int i) {
		return memHistory[Math.floorMod(historyHead - historyCount + i, HISTORY)];
	}

	public String gpuRenderer() {
		resolveGpu();
		return gpuRenderer;
	}

	public String gpuVendor() {
		resolveGpu();
		return gpuVendor;
	}

	public String gpuBackend() {
		resolveGpu();
		return gpuBackend;
	}

	private void resolveGpu() {
		if (gpuRenderer != null) {
			return;
		}
		try {
			GpuDevice d = RenderSystem.getDevice();
			gpuRenderer = d.getRenderer();
			gpuVendor = d.getVendor();
			gpuBackend = d.getBackendName() + " " + d.getVersion();
		} catch (RuntimeException e) {
			gpuRenderer = "Unavailable";
			gpuVendor = "Unavailable";
			gpuBackend = "Unavailable";
		}
	}

	public static String formatBytes(long bytes) {
		return bytes >= 1L << 30 ? String.format(java.util.Locale.ROOT, "%.1f GB", bytes / (double) (1L << 30))
				: String.format(java.util.Locale.ROOT, "%d MB", bytes >> 20);
	}
}
