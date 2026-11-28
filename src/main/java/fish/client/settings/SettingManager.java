package fish.client.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.List;

/** Serialization helpers and the global dirty flag used by auto-save. */
public final class SettingManager {
	private static volatile boolean dirty;

	private SettingManager() {
	}

	public static void markDirty() {
		dirty = true;
	}

	public static boolean consumeDirty() {
		boolean d = dirty;
		dirty = false;
		return d;
	}

	public static JsonObject write(List<Setting<?>> settings) {
		JsonObject o = new JsonObject();
		for (Setting<?> s : settings) {
			o.add(s.getName(), s.toJson());
		}
		return o;
	}

	public static void read(List<Setting<?>> settings, JsonElement element) {
		if (element == null || !element.isJsonObject()) {
			return;
		}
		JsonObject o = element.getAsJsonObject();
		for (Setting<?> s : settings) {
			try {
				s.fromJson(o.get(s.getName()));
			} catch (RuntimeException ignored) {
				// keep current value on malformed entries
			}
		}
	}
}
