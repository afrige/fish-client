package fish.client.performance;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fish.client.core.FishClient;
import fish.client.settings.SettingManager;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.server.level.ParticleStatus;

/**
 * Fish Boost: applies presets and recommendations to real vanilla options, records exactly
 * what changed, and keeps a snapshot so every change can be undone.
 */
public final class OptimizationManager {
	public enum Preset {
		QUALITY("Quality", "Best visuals, vanilla-like fancy settings"),
		BALANCED("Balanced", "Good visuals with sensible distances"),
		PERFORMANCE("Performance", "Reduced effects and distances for higher FPS"),
		MAX_FPS("Max FPS", "Minimum effects and distances for the highest FPS");

		public final String label;
		public final String description;

		Preset(String label, String description) {
			this.label = label;
			this.description = description;
		}
	}

	public record Change(String id, String label, String before, String after) {
		public String describe() {
			return label + ": " + before + " \u2192 " + after;
		}
	}

	public record Recommendation(String id, String label, String current, String recommended, String reason, boolean autoApplicable) {
	}

	private final Map<String, Tunable<?>> tunables = new LinkedHashMap<>();
	private Map<String, String> undoSnapshot = new LinkedHashMap<>();
	private List<Change> lastChanges = new ArrayList<>();
	private String lastAction = "None";

	public OptimizationManager() {
		register(new Tunable<>("renderDistance", "Render Distance", () -> opts().renderDistance(), Integer::parseInt, v -> v + " chunks"));
		register(new Tunable<>("simulationDistance", "Simulation Distance", () -> opts().simulationDistance(), Integer::parseInt, v -> v + " chunks"));
		register(new Tunable<>("entityDistance", "Entity Distance", () -> opts().entityDistanceScaling(), Double::parseDouble, v -> Math.round(v * 100) + "%"));
		register(new Tunable<>("clouds", "Clouds", () -> opts().cloudStatus(), CloudStatus::valueOf, OptimizationManager::pretty));
		register(new Tunable<>("cloudRange", "Cloud Distance", () -> opts().cloudRange(), Integer::parseInt, v -> v + " chunks"));
		register(new Tunable<>("particles", "Particles", () -> opts().particles(), ParticleStatus::valueOf, OptimizationManager::pretty));
		register(new Tunable<>("weatherRadius", "Weather Radius", () -> opts().weatherRadius(), Integer::parseInt, String::valueOf));
		register(new Tunable<>("entityShadows", "Entity Shadows", () -> opts().entityShadows(), Boolean::parseBoolean, OptimizationManager::onOff));
		register(new Tunable<>("biomeBlend", "Biome Blend", () -> opts().biomeBlendRadius(), Integer::parseInt, v -> v == 0 ? "Off" : (v * 2 + 1) + "x" + (v * 2 + 1)));
		register(new Tunable<>("ambientOcclusion", "Smooth Lighting", () -> opts().ambientOcclusion(), Boolean::parseBoolean, OptimizationManager::onOff));
		register(new Tunable<>("improvedTransparency", "Improved Transparency", () -> opts().improvedTransparency(), Boolean::parseBoolean, OptimizationManager::onOff));
		register(new Tunable<>("cutoutLeaves", "Cutout Leaves", () -> opts().cutoutLeaves(), Boolean::parseBoolean, OptimizationManager::onOff));
		register(new Tunable<>("mipmapLevels", "Mipmap Levels", () -> opts().mipmapLevels(), Integer::parseInt, String::valueOf));
		register(new Tunable<>("chunkFade", "Chunk Fade-in", () -> opts().chunkSectionFadeInTime(), Double::parseDouble, v -> v <= 0 ? "Off" : String.format(Locale.ROOT, "%.2fs", v)));
	}

	private void register(Tunable<?> t) {
		tunables.put(t.id(), t);
	}

	private static Options opts() {
		return Minecraft.getInstance().options;
	}

	private static String pretty(Enum<?> e) {
		String n = e.name().toLowerCase(Locale.ROOT).replace('_', ' ');
		return Character.toUpperCase(n.charAt(0)) + n.substring(1);
	}

	private static String onOff(Boolean b) {
		return b ? "On" : "Off";
	}

	public Map<String, Tunable<?>> tunables() {
		return tunables;
	}

	/** Target values for each preset. Only listed options are touched. */
	public static Map<String, String> presetValues(Preset preset) {
		Map<String, String> v = new LinkedHashMap<>();
		switch (preset) {
			case QUALITY -> {
				v.put("renderDistance", "16");
				v.put("simulationDistance", "12");
				v.put("entityDistance", "1.0");
				v.put("clouds", "FANCY");
				v.put("particles", "ALL");
				v.put("entityShadows", "true");
				v.put("biomeBlend", "2");
				v.put("ambientOcclusion", "true");
				v.put("mipmapLevels", "4");
			}
			case BALANCED -> {
				v.put("renderDistance", "12");
				v.put("simulationDistance", "8");
				v.put("entityDistance", "1.0");
				v.put("clouds", "FAST");
				v.put("particles", "ALL");
				v.put("entityShadows", "true");
				v.put("biomeBlend", "1");
				v.put("ambientOcclusion", "true");
				v.put("improvedTransparency", "false");
			}
			case PERFORMANCE -> {
				v.put("renderDistance", "8");
				v.put("simulationDistance", "6");
				v.put("entityDistance", "0.75");
				v.put("clouds", "FAST");
				v.put("particles", "DECREASED");
				v.put("entityShadows", "false");
				v.put("biomeBlend", "0");
				v.put("improvedTransparency", "false");
				v.put("weatherRadius", "5");
			}
			case MAX_FPS -> {
				v.put("renderDistance", "6");
				v.put("simulationDistance", "5");
				v.put("entityDistance", "0.5");
				v.put("clouds", "OFF");
				v.put("particles", "MINIMAL");
				v.put("entityShadows", "false");
				v.put("biomeBlend", "0");
				v.put("ambientOcclusion", "false");
				v.put("improvedTransparency", "false");
				v.put("cutoutLeaves", "false");
				v.put("mipmapLevels", "0");
				v.put("weatherRadius", "3");
				v.put("chunkFade", "0.0");
			}
		}
		return v;
	}

	/** Lists the changes a preset would make, without applying them. */
	public List<Change> preview(Map<String, String> targets) {
		List<Change> out = new ArrayList<>();
		for (Map.Entry<String, String> e : targets.entrySet()) {
			Tunable<?> t = tunables.get(e.getKey());
			if (t == null) {
				continue;
			}
			String cur = t.getRaw();
			if (!equalValues(cur, e.getValue())) {
				out.add(new Change(t.id(), t.label(), t.displayCurrent(), t.display(e.getValue())));
			}
		}
		return out;
	}

	public List<Change> applyPreset(Preset preset) {
		List<Change> changes = apply(presetValues(preset), "Preset: " + preset.label);
		FishClient.get().notifications().success("Fish Boost", preset.label + " applied (" + changes.size() + " changes)");
		return changes;
	}

	/** Applies the given targets, saving a fresh undo snapshot of every value touched. */
	public List<Change> apply(Map<String, String> targets, String action) {
		Map<String, String> snapshot = new LinkedHashMap<>();
		List<Change> changes = new ArrayList<>();
		for (Map.Entry<String, String> e : targets.entrySet()) {
			Tunable<?> t = tunables.get(e.getKey());
			if (t == null) {
				continue;
			}
			String before = t.getRaw();
			if (equalValues(before, e.getValue())) {
				continue;
			}
			String beforeDisplay = t.displayCurrent();
			if (t.setRaw(e.getValue()) || !equalValues(before, t.getRaw())) {
				snapshot.put(t.id(), before);
				changes.add(new Change(t.id(), t.label(), beforeDisplay, t.displayCurrent()));
			}
		}
		if (!changes.isEmpty()) {
			undoSnapshot = snapshot;
			opts().save();
		}
		lastChanges = changes;
		lastAction = action;
		SettingManager.markDirty();
		FishClient.LOGGER.info("Fish Boost {}: {}", action, changes.stream().map(Change::describe).toList());
		return changes;
	}

	public boolean canUndo() {
		return !undoSnapshot.isEmpty();
	}

	public List<Change> undo() {
		Map<String, String> snapshot = undoSnapshot;
		undoSnapshot = new LinkedHashMap<>();
		List<Change> changes = new ArrayList<>();
		for (Map.Entry<String, String> e : snapshot.entrySet()) {
			Tunable<?> t = tunables.get(e.getKey());
			if (t == null) {
				continue;
			}
			String before = t.displayCurrent();
			if (t.setRaw(e.getValue())) {
				changes.add(new Change(t.id(), t.label(), before, t.displayCurrent()));
			}
		}
		opts().save();
		lastChanges = changes;
		lastAction = "Undo";
		SettingManager.markDirty();
		FishClient.get().notifications().info("Fish Boost", "Restored " + changes.size() + " settings");
		return changes;
	}

	/** Analyses current settings against measured performance and installed mods. */
	public List<Recommendation> analyze(boolean preserveRenderDistance) {
		PerformanceMonitor perf = FishClient.get().performance();
		ModCompat compat = FishClient.get().compat();
		double fps = perf.averageFps() > 0 ? perf.averageFps() : perf.currentFps();
		Options o = opts();
		List<Recommendation> out = new ArrayList<>();
		int rd = o.renderDistance().get();
		boolean low = fps < 60;
		boolean veryLow = fps < 35;

		if (!preserveRenderDistance && rd > 12 && low) {
			rec(out, "renderDistance", veryLow ? "8" : "12", "Measured " + Math.round(fps) + " FPS; distant chunks are the largest render cost");
		}
		int sim = o.simulationDistance().get();
		int simTarget = Math.min(preserveRenderDistance ? rd : Math.min(rd, 12), 10);
		if (sim > simTarget) {
			rec(out, "simulationDistance", String.valueOf(simTarget), "Simulating beyond " + simTarget + " chunks adds CPU work with little visible benefit");
		}
		if (o.cloudStatus().get() == CloudStatus.FANCY && fps < 90) {
			rec(out, "clouds", "FAST", "Fancy clouds render extra geometry");
		}
		if (o.particles().get() == ParticleStatus.ALL && low) {
			rec(out, "particles", "DECREASED", "Fewer particles reduce spikes in busy scenes");
		}
		if (o.entityShadows().get() && low) {
			rec(out, "entityShadows", "false", "Entity shadows are drawn per entity");
		}
		if (o.biomeBlendRadius().get() > 2) {
			rec(out, "biomeBlend", "2", "Large biome blend slows chunk building");
		}
		if (o.improvedTransparency().get() && fps < 90) {
			rec(out, "improvedTransparency", "false", "Improved transparency uses an extra render pass");
		}
		if (o.entityDistanceScaling().get() > 1.0 && low) {
			rec(out, "entityDistance", "1.0", "Entities beyond vanilla distance are rarely useful");
		}
		long maxMb = perf.maxMemory() >> 20;
		if (maxMb < 2048) {
			out.add(new Recommendation("memory", "Allocated memory", maxMb + " MB", "2048+ MB",
					"Low max heap can cause stutter. Change this in your launcher (Fish Client never edits JVM arguments).", false));
		}
		if (!compat.has("sodium")) {
			out.add(new Recommendation("sodium", "Sodium", "Not installed", "Install",
					"Sodium usually gives the largest rendering improvement. Optional; install manually if you want it.", false));
		}
		if (!compat.has("ferritecore") && maxMb < 4096) {
			out.add(new Recommendation("ferritecore", "FerriteCore", "Not installed", "Install",
					"Reduces memory usage on limited heaps. Optional.", false));
		}
		if (o.enableVsync().get() && fps < 60) {
			out.add(new Recommendation("vsync", "VSync", "On", "Your choice",
					"VSync can cap FPS below your monitor rate when the game drops frames. Left untouched as a personal preference.", false));
		}
		return out;
	}

	private void rec(List<Recommendation> out, String id, String target, String reason) {
		Tunable<?> t = tunables.get(id);
		out.add(new Recommendation(id, t.label(), t.displayCurrent(), t.display(target) + "\u0000" + target, reason, true));
	}

	/** Applies only auto-applicable recommendations. */
	public List<Change> applyRecommendations(List<Recommendation> recs) {
		Map<String, String> targets = new LinkedHashMap<>();
		for (Recommendation r : recs) {
			if (r.autoApplicable()) {
				targets.put(r.id(), rawTarget(r));
			}
		}
		List<Change> changes = apply(targets, "Optimize My Game");
		FishClient.get().notifications().success("Optimize My Game", changes.isEmpty() ? "Already optimized" : changes.size() + " safe changes applied");
		return changes;
	}

	public static String displayTarget(Recommendation r) {
		int i = r.recommended().indexOf('\u0000');
		return i < 0 ? r.recommended() : r.recommended().substring(0, i);
	}

	private static String rawTarget(Recommendation r) {
		int i = r.recommended().indexOf('\u0000');
		return i < 0 ? r.recommended() : r.recommended().substring(i + 1);
	}

	static boolean equalValues(String a, String b) {
		if (a.equals(b)) {
			return true;
		}
		try {
			return Math.abs(Double.parseDouble(a) - Double.parseDouble(b)) < 1e-6;
		} catch (NumberFormatException e) {
			return a.equalsIgnoreCase(b);
		}
	}

	public List<Change> lastChanges() {
		return lastChanges;
	}

	public String lastAction() {
		return lastAction;
	}

	public JsonObject write() {
		JsonObject o = new JsonObject();
		JsonObject snap = new JsonObject();
		undoSnapshot.forEach(snap::addProperty);
		o.add("undoSnapshot", snap);
		o.addProperty("lastAction", lastAction);
		JsonArray changes = new JsonArray();
		for (Change c : lastChanges) {
			changes.add(c.describe());
		}
		o.add("lastChanges", changes);
		return o;
	}

	public void read(JsonObject o) {
		if (o.has("undoSnapshot") && o.get("undoSnapshot").isJsonObject()) {
			Map<String, String> snap = new LinkedHashMap<>();
			for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("undoSnapshot").entrySet()) {
				if (tunables.containsKey(e.getKey()) && e.getValue().isJsonPrimitive()) {
					snap.put(e.getKey(), e.getValue().getAsString());
				}
			}
			undoSnapshot = snap;
		}
		if (o.has("lastAction") && o.get("lastAction").isJsonPrimitive()) {
			lastAction = o.get("lastAction").getAsString();
		}
	}
}
