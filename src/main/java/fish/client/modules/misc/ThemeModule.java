package fish.client.modules.misc;

import fish.client.core.Category;
import fish.client.core.FishClient;
import fish.client.core.Module;
import fish.client.gui.theme.Theme;
import fish.client.settings.ColorSetting;
import fish.client.settings.ModeSetting;
import fish.client.settings.NumberSetting;

public final class ThemeModule extends Module {
	public final ModeSetting preset = add(new ModeSetting("Theme", "Color theme", "Ocean Blue", "Ocean Blue", "Midnight", "Deep Sea", "Arctic", "Custom"));
	public final ColorSetting accent = add(new ColorSetting("Accent Color", "Custom theme accent", 0xFF00B4FF).visibleWhen(() -> preset.is("Custom")));
	public final ColorSetting accent2 = add(new ColorSetting("Secondary Accent", "Custom theme gradient end", 0xFF00F0D8).visibleWhen(() -> preset.is("Custom")));
	public final ColorSetting background = add(new ColorSetting("Background Color", "Custom theme background", 0xFF050E1A).visibleWhen(() -> preset.is("Custom")));
	public final ColorSetting panel = add(new ColorSetting("Panel Color", "Custom theme panels", 0xFF0B1B2E).visibleWhen(() -> preset.is("Custom")));
	public final ColorSetting text = add(new ColorSetting("Text Color", "Custom theme text", 0xFFEAF6FF).visibleWhen(() -> preset.is("Custom")));
	public final NumberSetting opacity = add(new NumberSetting("Opacity", "Interface background opacity", 0.92, 0.3, 1.0, 0.01));
	public final NumberSetting radius = add(new NumberSetting("Corner Radius", "Rounded corner size", 6, 0, 12, 1, "px"));
	public final NumberSetting animationSpeed = add(new NumberSetting("Animation Speed", "Speed of interface animations", 1.0, 0.25, 3.0, 0.05, "x"));
	public final NumberSetting scale = add(new NumberSetting("Interface Scale", "Scale of the ClickGUI and Fish Client screens", 1.0, 0.6, 1.5, 0.05, "x"));

	public ThemeModule() {
		super("Theme", "Colors, opacity, corner radius, animation speed and interface scale", Category.MISC, true);
		setSettingsOnly();
		Runnable apply = this::apply;
		for (var s : getSettings()) {
			s.onChange(apply);
		}
		apply();
	}

	@Override
	public String configFile() {
		return "themes";
	}

	public void apply() {
		Theme t = switch (preset.get()) {
			case "Midnight" -> Theme.MIDNIGHT;
			case "Deep Sea" -> Theme.DEEP_SEA;
			case "Arctic" -> Theme.ARCTIC;
			case "Custom" -> new Theme("Custom", accent.argb(), accent2.argb(), background.argb(), panel.argb(), text.argb(),
					fish.client.utils.ColorUtil.lerp(text.argb(), background.argb(), 0.45f));
			default -> Theme.OCEAN_BLUE;
		};
		FishClient.get().theme().apply(t, opacity.floatValue(), radius.intValue(), animationSpeed.floatValue(), scale.floatValue());
	}
}
