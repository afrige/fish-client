package fish.client.gui.components;

import fish.client.settings.BooleanSetting;
import fish.client.settings.ColorSetting;
import fish.client.settings.KeybindSetting;
import fish.client.settings.ModeSetting;
import fish.client.settings.NumberSetting;
import fish.client.settings.Setting;
import fish.client.settings.TextSetting;

public final class Components {
	private Components() {
	}

	public static SettingComponent<?> create(Setting<?> s) {
		if (s instanceof BooleanSetting b) {
			return new BooleanComponent(b);
		}
		if (s instanceof NumberSetting n) {
			return new NumberComponent(n);
		}
		if (s instanceof ModeSetting m) {
			return new ModeComponent(m);
		}
		if (s instanceof ColorSetting c) {
			return new ColorComponent(c);
		}
		if (s instanceof TextSetting t) {
			return new TextComponent(t);
		}
		if (s instanceof KeybindSetting k) {
			return new KeybindComponent(k);
		}
		throw new IllegalArgumentException("No component for " + s.getClass());
	}
}
