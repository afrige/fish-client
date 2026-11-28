package fish.client.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** ARGB color setting. */
public class ColorSetting extends Setting<Integer> {
	public ColorSetting(String name, String description, int defaultArgb) {
		super(name, description, defaultArgb);
	}

	public int argb() {
		return value;
	}

	public int alpha() {
		return (value >>> 24) & 0xFF;
	}

	public String hex() {
		return String.format("#%08X", value);
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(hex());
	}

	@Override
	public void fromJson(JsonElement e) {
		if (e == null || !e.isJsonPrimitive()) {
			return;
		}
		Integer parsed = parse(e.getAsString());
		if (parsed != null) {
			set(parsed);
		}
	}

	public static Integer parse(String s) {
		if (s == null) {
			return null;
		}
		String t = s.trim();
		if (t.startsWith("#")) {
			t = t.substring(1);
		}
		try {
			if (t.length() == 6) {
				return 0xFF000000 | Integer.parseUnsignedInt(t, 16);
			}
			if (t.length() == 8) {
				return (int) Long.parseLong(t, 16);
			}
		} catch (NumberFormatException ignored) {
		}
		return null;
	}
}
