package fish.client.modules.render;

import fish.client.core.Category;
import fish.client.core.Module;
import fish.client.settings.BooleanSetting;
import fish.client.settings.NumberSetting;

/** Overrides the field of view, optionally disabling FOV changes from speed effects. */
public final class CustomFov extends Module {
	public static CustomFov INSTANCE;
	public final NumberSetting fov = add(new NumberSetting("FOV", "Field of view", 90, 30, 130, 1, "\u00B0"));
	public final BooleanSetting staticFov = add(new BooleanSetting("Static", "Ignore sprint/speed FOV changes", false));

	public CustomFov() {
		super("Custom FOV", "Custom field of view beyond the vanilla slider", Category.RENDER);
		INSTANCE = this;
	}
}
