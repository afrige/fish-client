package fish.client.gui.screens;

import fish.client.core.FishClient;
import fish.client.gui.components.Button;
import fish.client.gui.render.Logo;
import fish.client.gui.render.RenderUtil;
import fish.client.gui.theme.ThemeManager;
import fish.client.performance.FrameStats;
import fish.client.performance.ModCompat;
import fish.client.performance.OptimizationManager;
import fish.client.performance.OptimizationManager.Change;
import fish.client.performance.OptimizationManager.Preset;
import fish.client.performance.OptimizationManager.Recommendation;
import fish.client.performance.PerformanceMonitor;
import fish.client.modules.performance.FishBoostModule;
import fish.client.utils.ColorUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

/** FISH BOOST dashboard: live measurements, presets, Optimize My Game and mod compatibility. */
public final class FishBoostScreen extends FishScreen {
	private static final int W = 520;
	private static final int H = 330;
	private static final String[] TABS = {"Dashboard", "Presets", "Optimize", "Mods"};
	private static int lastTab;

	private int tab = lastTab;
	private int px;
	private int py;
	private final List<Button> tabButtons = new ArrayList<>();
	private final List<Button> presetButtons = new ArrayList<>();
	private final Button undo = new Button("Undo last changes", this::undo);
	private final Button optimize = new Button("OPTIMIZE MY GAME", this::analyze).primary();
	private final Button applyRecs = new Button("Apply safe changes", this::applyRecs).primary();
	private final Button back = new Button("Back", this::onClose);
	private List<Recommendation> recommendations;
	private List<Change> report;
	private Preset hoveredPreset;

	public FishBoostScreen(Screen parent) {
		super("Fish Boost", parent);
		for (int i = 0; i < TABS.length; i++) {
			int idx = i;
			tabButtons.add(new Button(TABS[i], () -> {
				tab = idx;
				lastTab = idx;
			}));
		}
		for (Preset p : Preset.values()) {
			presetButtons.add(new Button(p.label, () -> report = FishClient.get().optimizations().applyPreset(p)));
		}
	}

	private OptimizationManager opt() {
		return FishClient.get().optimizations();
	}

	@Override
	protected void layout() {
		px = (vw - W) / 2;
		py = (vh - H) / 2;
		int tx = px + 150;
		for (Button b : tabButtons) {
			b.at(tx, py + 10, 72, 16);
			tx += 76;
		}
		back.at(px + W - 60, py + H - 24, 50, 16);
		int bx = px + 14;
		for (Button b : presetButtons) {
			b.at(bx, py + 48, 116, 22);
			bx += 124;
		}
		undo.at(px + 14, py + H - 24, 130, 16);
		optimize.at(px + W / 2 - 80, py + 48, 160, 24);
		applyRecs.at(px + W / 2 - 70, py + H - 24, 140, 16);
	}

	@Override
	protected void renderContent(GuiGraphics g, int mx, int my, float delta, float a) {
		ThemeManager t = theme();
		RenderUtil.shadow(g, px, py, px + W, py + H, t.radius(), 8, ColorUtil.multiplyAlpha(0xC0000000, a));
		RenderUtil.roundedRect(g, px, py, px + W, py + H, t.radius(), ColorUtil.multiplyAlpha(t.background(), a));
		RenderUtil.horizontalGradient(g, px + t.radius(), py, px + W - t.radius(), py + 2, t.accent(), t.accent2());
		Logo.icon(g, px + 10, py + 8, 20, a);
		Logo.wordmark(g, "FISH BOOST", px + 34, py + 14, 1.1f, a, true);
		for (int i = 0; i < tabButtons.size(); i++) {
			Button b = tabButtons.get(i);
			b.primary = i == tab;
			b.render(g, mx, my, a);
		}
		back.render(g, mx, my, a);
		switch (tab) {
			case 0 -> dashboard(g, t);
			case 1 -> presets(g, mx, my, t, a);
			case 2 -> optimizeTab(g, mx, my, t, a);
			default -> mods(g, t);
		}
	}

	private void dashboard(GuiGraphics g, ThemeManager t) {
		PerformanceMonitor p = FishClient.get().performance();
		int x = px + 14;
		int y = py + 38;
		int cw = 118;
		stat(g, t, x, y, cw, "FPS", String.valueOf(p.currentFps()), t.accent());
		stat(g, t, x + 124, y, cw, "Average (5s)", fmt(p.averageFps()), t.text());
		stat(g, t, x + 248, y, cw, "1% Low", p.onePercentLow() > 0 ? fmt(p.onePercentLow()) : "Measuring...", t.text());
		stat(g, t, x + 372, y, cw, "Frame Time", String.format(Locale.ROOT, "%.2f ms", p.frameTimeMs()), t.text());
		y += 40;
		stat(g, t, x, y, cw, "Memory Used", PerformanceMonitor.formatBytes(p.usedMemory()), t.text());
		stat(g, t, x + 124, y, cw, "Allocated / Max", PerformanceMonitor.formatBytes(p.allocatedMemory()) + " / " + PerformanceMonitor.formatBytes(p.maxMemory()), t.text());
		stat(g, t, x + 248, y, cw, "Available", PerformanceMonitor.formatBytes(p.availableMemory()), t.text());
		stat(g, t, x + 372, y, cw, "CPU (process)", p.cpuLoad() >= 0 ? Math.round(p.cpuLoad() * 100) + "% of " + p.cpuCores() + " cores" : "Unavailable", t.text());
		y += 40;
		RenderUtil.roundedRect(g, x, y, x + 490, y + 22, 4, t.panelLight());
		RenderUtil.text(g, "GPU", x + 6, y + 3, t.textDim(), false);
		RenderUtil.text(g, RenderUtil.trim(p.gpuRenderer() + "  \u2022  " + p.gpuVendor() + "  \u2022  " + p.gpuBackend(), 460), x + 6, y + 12, t.text(), false);
		y += 28;
		RenderUtil.text(g, "FPS history (0.5s samples)", x, y, t.textDim(), false);
		RenderUtil.text(g, "Frame times (last 240 frames)", x + 250, y, t.textDim(), false);
		y += 11;
		fpsGraph(g, t, p, x, y, 240, 80);
		frameGraph(g, t, p.frames(), x + 250, y, 240, 80);
		RenderUtil.text(g, "Preset: " + opt().lastAction(), x, py + H - 30, t.textDim(), false);
		RenderUtil.text(g, "Active: " + activeOptimizations(), x, py + H - 20, t.textDim(), false);
	}

	private String activeOptimizations() {
		List<String> names = new ArrayList<>();
		for (var m : FishClient.get().modules().inCategory(fish.client.core.Category.PERFORMANCE)) {
			if (m.isEnabled() && !m.isSettingsOnly()) {
				names.add(m.getName());
			}
		}
		String s = names.isEmpty() ? "none" : String.join(", ", names);
		return RenderUtil.trim(s, 420);
	}

	private static String fmt(double v) {
		return v <= 0 ? "-" : String.valueOf(Math.round(v));
	}

	private void stat(GuiGraphics g, ThemeManager t, int x, int y, int w, String label, String value, int color) {
		RenderUtil.roundedRect(g, x, y, x + w, y + 34, 4, t.panelLight());
		RenderUtil.text(g, label, x + 6, y + 5, t.textDim(), false);
		RenderUtil.scaledText(g, RenderUtil.trim(value, (int) ((w - 12) / 1.2f)), x + 6, y + 17, 1.2f, color, false);
	}

	private void fpsGraph(GuiGraphics g, ThemeManager t, PerformanceMonitor p, int x, int y, int w, int h) {
		RenderUtil.roundedRect(g, x, y, x + w, y + h, 4, t.panelLight());
		int n = p.historyCount();
		if (n < 2) {
			RenderUtil.centeredText(g, "Collecting...", x + w / 2f, y + h / 2f - 4, t.textDim(), false);
			return;
		}
		float max = 30;
		for (int i = 0; i < n; i++) {
			max = Math.max(max, p.fpsHistory(i));
		}
		float bw = (float) w / PerformanceMonitor.HISTORY;
		for (int i = 0; i < n; i++) {
			float v = p.fpsHistory(i) / max;
			int bx = x + Math.round((PerformanceMonitor.HISTORY - n + i) * bw);
			int top = y + h - 2 - Math.round(v * (h - 12));
			g.fillGradient(bx, top, Math.max(bx + 1, Math.round(bx + bw)), y + h - 2, t.accent(), ColorUtil.withAlpha(t.accent2(), 40));
		}
		RenderUtil.text(g, Math.round(max) + "", x + 3, y + 2, t.textDim(), false);
	}

	private void frameGraph(GuiGraphics g, ThemeManager t, FrameStats f, int x, int y, int w, int h) {
		RenderUtil.roundedRect(g, x, y, x + w, y + h, 4, t.panelLight());
		int n = Math.min(240, f.count());
		double maxMs = 1000.0 / 30;
		for (int i = 0; i < n; i++) {
			maxMs = Math.max(maxMs, f.get(i) / 1e6);
		}
		for (int i = 0; i < n; i++) {
			double ms = f.get(i) / 1e6;
			int bx = x + w - 1 - i;
			int top = y + h - 2 - (int) Math.round(ms / maxMs * (h - 12));
			int col = ms > 33.4 ? 0xFFFF4D5E : ms > 16.8 ? 0xFFFFB020 : t.accent2();
			g.fill(bx, top, bx + 1, y + h - 2, col);
		}
		int ly = y + h - 2 - (int) Math.round(16.67 / maxMs * (h - 12));
		g.fill(x, ly, x + w, ly + 1, 0x55FFFFFF);
		RenderUtil.text(g, String.format(Locale.ROOT, "%.0f ms", maxMs), x + 3, y + 2, t.textDim(), false);
		RenderUtil.text(g, "60 FPS", x + w - 36, ly - 9, 0x99FFFFFF, false);
	}

	private void presets(GuiGraphics g, int mx, int my, ThemeManager t, float a) {
		RenderUtil.text(g, "Presets change real video settings. Every change is listed and can be undone.", px + 14, py + 34, t.textDim(), false);
		RenderUtil.text(g, "Current preset/action: " + opt().lastAction(), px + 14, py + 44, t.textDim(), false);
		hoveredPreset = null;
		for (int i = 0; i < presetButtons.size(); i++) {
			Button b = presetButtons.get(i);
			b.render(g, mx, my, a);
			if (RenderUtil.hovered(mx, my, b.x, b.y, b.w, b.h)) {
				hoveredPreset = Preset.values()[i];
			}
		}
		undo.active = opt().canUndo();
		undo.render(g, mx, my, a);
		int y = py + 90;
		if (hoveredPreset != null) {
			RenderUtil.text(g, hoveredPreset.label + " \u2014 " + hoveredPreset.description, px + 14, y, t.accent(), false);
			List<Change> preview = opt().preview(OptimizationManager.presetValues(hoveredPreset));
			changeList(g, t, preview, y + 14, preview.isEmpty() ? "Already matches your current settings." : "Would change:");
		} else {
			List<Change> changes = report != null ? report : opt().lastChanges();
			changeList(g, t, changes, y, "Last action: " + opt().lastAction() + (changes.isEmpty() ? " (no changes)" : ""));
		}
	}

	private void changeList(GuiGraphics g, ThemeManager t, List<Change> changes, int y, String header) {
		RenderUtil.text(g, header, px + 14, y, t.text(), false);
		y += 13;
		for (Change c : changes) {
			if (y > py + H - 36) {
				RenderUtil.text(g, "...", px + 20, y, t.textDim(), false);
				break;
			}
			RenderUtil.text(g, "\u2022 " + c.label(), px + 20, y, t.text(), false);
			RenderUtil.text(g, c.before() + "  \u2192  ", px + 200, y, t.textDim(), false);
			RenderUtil.text(g, c.after(), px + 200 + RenderUtil.width(c.before() + "  \u2192  "), y, t.accent(), false);
			y += 11;
		}
	}

	private void optimizeTab(GuiGraphics g, int mx, int my, ThemeManager t, float a) {
		RenderUtil.centeredText(g, "Analyzes your settings, measured FPS, memory and installed mods.", px + W / 2f, py + 34, t.textDim(), false);
		optimize.render(g, mx, my, a);
		int y = py + 82;
		if (report != null && recommendations == null) {
			changeList(g, t, report, y, report.isEmpty() ? "No safe changes were needed." : "Applied " + report.size() + " changes (Undo is available in Presets):");
			return;
		}
		if (recommendations == null) {
			RenderUtil.centeredText(g, "No changes are made until you review and apply them. JVM arguments are never modified.", px + W / 2f, y + 20, t.textDim(), false);
			return;
		}
		if (recommendations.isEmpty()) {
			RenderUtil.centeredText(g, "Your settings already look good for the measured performance.", px + W / 2f, y + 20, t.accent(), false);
			return;
		}
		for (Recommendation r : recommendations) {
			if (y > py + H - 52) {
				break;
			}
			RenderUtil.roundedRect(g, px + 14, y, px + W - 14, y + 24, 4, t.panelLight());
			RenderUtil.text(g, (r.autoApplicable() ? "\u2714 " : "\u2139 ") + r.label(), px + 20, y + 3, r.autoApplicable() ? t.accent() : 0xFFFFB020, false);
			String change = r.current() + " \u2192 " + OptimizationManager.displayTarget(r);
			RenderUtil.text(g, change, px + W - 20 - RenderUtil.width(change), y + 3, t.text(), false);
			RenderUtil.text(g, RenderUtil.trim(r.reason(), W - 46), px + 20, y + 13, t.textDim(), false);
			y += 27;
		}
		applyRecs.active = recommendations.stream().anyMatch(Recommendation::autoApplicable);
		applyRecs.render(g, mx, my, a);
	}

	private void mods(GuiGraphics g, ThemeManager t) {
		ModCompat c = FishClient.get().compat();
		int y = py + 38;
		RenderUtil.text(g, c.modCount() + " mods loaded. Fish Boost avoids duplicating features of installed optimization mods.", px + 14, y, t.textDim(), false);
		y += 16;
		for (ModCompat.KnownMod m : ModCompat.KNOWN) {
			String version = null;
			for (ModCompat.Detected d : c.detected()) {
				if (d.mod() == m) {
					version = d.version();
				}
			}
			RenderUtil.roundedRect(g, px + 14, y, px + W - 14, y + 24, 4, t.panelLight());
			RenderUtil.circle(g, px + 24, y + 12, 3, version != null ? 0xFF3DDC84 : 0xFF46566A);
			RenderUtil.text(g, m.name(), px + 34, y + 4, t.text(), false);
			RenderUtil.text(g, m.role(), px + 34, y + 14, t.textDim(), false);
			String st = version != null ? "Installed " + version : "Not installed";
			RenderUtil.text(g, st, px + W - 20 - RenderUtil.width(st), y + 8, version != null ? 0xFF3DDC84 : t.textDim(), false);
			y += 27;
		}
		if (c.has("sodium")) {
			RenderUtil.text(g, "Sodium detected: use its Video Settings for renderer options; Fish Boost only adjusts shared vanilla options.", px + 14, y + 2, t.accent(), false);
		}
	}

	private void analyze() {
		FishBoostModule fb = FishClient.get().modules().get(FishBoostModule.class);
		recommendations = opt().analyze(fb != null && fb.preserveRenderDistance.on());
		report = null;
	}

	private void applyRecs() {
		if (recommendations != null) {
			report = opt().applyRecommendations(recommendations);
			recommendations = null;
		}
	}

	private void undo() {
		report = opt().undo();
	}

	@Override
	protected boolean clicked(double mx, double my, int button, boolean dbl) {
		for (Button b : tabButtons) {
			if (b.click(mx, my)) {
				return true;
			}
		}
		if (back.click(mx, my)) {
			return true;
		}
		if (tab == 1) {
			for (Button b : presetButtons) {
				if (b.click(mx, my)) {
					return true;
				}
			}
			return undo.click(mx, my);
		}
		if (tab == 2) {
			return optimize.click(mx, my) || (recommendations != null && applyRecs.click(mx, my));
		}
		return false;
	}
}


