package fish.client.hud.elements;

import fish.client.core.FishClient;
import fish.client.gui.render.RenderUtil;
import fish.client.hud.HudAnchor;
import fish.client.hud.HudModule;
import fish.client.performance.PerformanceMonitor;
import fish.client.settings.BooleanSetting;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;

/** Real FPS from the game plus Fish Client frame-time statistics. */
public final class FpsHud extends HudModule {
	public final BooleanSetting average = add(new BooleanSetting("Average", "Average FPS over 5 seconds", false));
	public final BooleanSetting low = add(new BooleanSetting("1% Low", "Average of the slowest 1% of frames (5s window)", false));
	public final BooleanSetting frameTime = add(new BooleanSetting("Frame Time", "Average frame time in ms", false));
	public final BooleanSetting graph = add(new BooleanSetting("Graph", "Frame time graph", false));

	public FpsHud() {
		super("FPS", "Frames per second and frame statistics", true, HudAnchor.TOP_LEFT, 4, 26);
	}

	private String line() {
		PerformanceMonitor p = FishClient.get().performance();
		StringBuilder b = new StringBuilder().append(p.currentFps());
		if (average.on()) {
			b.append("  avg ").append(Math.round(p.averageFps()));
		}
		if (low.on()) {
			b.append("  1% ").append(p.onePercentLow() > 0 ? String.valueOf(Math.round(p.onePercentLow())) : "-");
		}
		if (frameTime.on()) {
			b.append(String.format(Locale.ROOT, "  %.1fms", p.frameTimeMs()));
		}
		return b.toString();
	}

	@Override
	public int width() {
		return Math.max(graph.on() ? 90 : 0, RenderUtil.width("FPS " + line()) + 8);
	}

	@Override
	public int height() {
		return graph.on() ? 40 : 14;
	}

	@Override
	public void draw(GuiGraphics g, float partialTick, boolean editor) {
		int w = width();
		panel(g, w, height());
		text(g, "FPS ", 4, 3, accent());
		text(g, line(), 4 + RenderUtil.width("FPS "), 3, textColor.argb());
		if (graph.on()) {
			var f = FishClient.get().performance().frames();
			int gx = 4;
			int gy = 14;
			int gw = w - 8;
			int gh = 22;
			double max = 1000.0 / 30;
			int n = Math.min(gw, f.count());
			for (int i = 0; i < n; i++) {
				max = Math.max(max, f.get(i) / 1e6);
			}
			for (int i = 0; i < n; i++) {
				double ms = f.get(i) / 1e6;
				int h = Math.max(1, (int) Math.round(ms / max * gh));
				int col = ms > 33.4 ? 0xFFFF4D5E : ms > 16.8 ? 0xFFFFB020 : accent();
				g.fill(gx + gw - 1 - i, gy + gh - h, gx + gw - i, gy + gh, col);
			}
		}
	}
}
