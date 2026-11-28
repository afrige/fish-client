package fish.client.core;

import fish.client.settings.SettingManager;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ModuleManager {
	private final Map<String, Module> byName = new LinkedHashMap<>();
	private final Map<Class<? extends Module>, Module> byClass = new LinkedHashMap<>();
	private final Map<Category, List<Module>> byCategory = new EnumMap<>(Category.class);

	public <M extends Module> M register(M module) {
		String key = module.getName().toLowerCase(Locale.ROOT);
		if (byName.containsKey(key)) {
			throw new IllegalStateException("Duplicate module " + module.getName());
		}
		byName.put(key, module);
		byClass.put(module.getClass(), module);
		byCategory.computeIfAbsent(module.getCategory(), c -> new ArrayList<>()).add(module);
		return module;
	}

	public void applyDefaults() {
		for (Module m : byName.values()) {
			m.setEnabled(m.isEnabledByDefault() || m.isSettingsOnly(), false);
		}
	}

	@SuppressWarnings("unchecked")
	public <M extends Module> M get(Class<M> type) {
		return (M) byClass.get(type);
	}

	public Module get(String name) {
		return byName.get(name.toLowerCase(Locale.ROOT));
	}

	public List<Module> all() {
		return List.copyOf(byName.values());
	}

	public List<Module> inCategory(Category category) {
		return Collections.unmodifiableList(byCategory.getOrDefault(category, List.of()));
	}

	public List<Module> search(String query) {
		String q = query.trim().toLowerCase(Locale.ROOT);
		List<Module> result = new ArrayList<>();
		for (Module m : byName.values()) {
			if (q.isEmpty() || m.getName().toLowerCase(Locale.ROOT).contains(q)
					|| m.getDescription().toLowerCase(Locale.ROOT).contains(q)) {
				result.add(m);
			}
		}
		return result;
	}

	public void onWorldLeave() {
		for (Module m : byName.values()) {
			try {
				m.onWorldLeave();
			} catch (RuntimeException e) {
				FishClient.LOGGER.error("onWorldLeave failed for {}", m.getName(), e);
			}
		}
	}

	/** Serializes modules matching the filter as {name: {enabled, settings}}. */
	public JsonObject write(String file) {
		JsonObject root = new JsonObject();
		for (Module m : byName.values()) {
			if (!m.configFile().equals(file)) {
				continue;
			}
			JsonObject o = new JsonObject();
			o.addProperty("enabled", m.isEnabled());
			o.add("settings", SettingManager.write(m.getSettings()));
			if (m instanceof Persistable p) {
				p.writeExtra(o);
			}
			root.add(m.getName(), o);
		}
		return root;
	}

	public void read(JsonObject root, String file) {
		for (Module m : byName.values()) {
			if (!m.configFile().equals(file)) {
				continue;
			}
			JsonElement e = root.get(m.getName());
			if (e == null || !e.isJsonObject()) {
				continue;
			}
			JsonObject o = e.getAsJsonObject();
			try {
				SettingManager.read(m.getSettings(), o.get("settings"));
				if (m instanceof Persistable p) {
					p.readExtra(o);
				}
				JsonElement en = o.get("enabled");
				if (!m.isSettingsOnly() && en != null && en.isJsonPrimitive() && en.getAsJsonPrimitive().isBoolean()) {
					m.setEnabled(en.getAsBoolean(), false);
				}
			} catch (RuntimeException ex) {
				FishClient.LOGGER.warn("Ignoring invalid config for module {}", m.getName(), ex);
			}
		}
	}

	public JsonObject writeKeybinds() {
		JsonObject o = new JsonObject();
		for (Module m : byName.values()) {
			o.addProperty(m.getName(), m.getKeybind().key());
		}
		return o;
	}

	public void readKeybinds(JsonObject o) {
		for (Module m : byName.values()) {
			try {
				m.getKeybind().fromJson(o.get(m.getName()));
			} catch (RuntimeException ignored) {
			}
		}
	}

	/** Modules with additional non-setting state (e.g. HUD positions). */
	public interface Persistable {
		void writeExtra(JsonObject o);

		void readExtra(JsonObject o);
	}
}
