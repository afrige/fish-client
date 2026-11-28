package fish.client.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** GLFW key code; -1 means unbound. */
public class KeybindSetting extends Setting<Integer> {
	public static final int NONE = -1;

	public KeybindSetting(String name, String description, int defaultKey) {
		super(name, description, defaultKey);
	}

	public int key() {
		return value;
	}

	@Override
	protected Integer sanitize(Integer v) {
		if (v == null) {
			return null;
		}
		return v < -1 || v > 400 ? null : v;
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(value);
	}

	@Override
	public void fromJson(JsonElement e) {
		if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber()) {
			set(e.getAsInt());
		}
	}
}
