package fish.client.modules.render;

import fish.client.core.Category;
import fish.client.core.Module;
import fish.client.settings.NumberSetting;

/** Brightens dark areas through the light texture night-vision path (see LightTextureMixin). */
public final class Fullbright extends Module {
	public static Fullbright INSTANCE;
	public final NumberSetting strength = add(new NumberSetting("Strength", "Brightness boost", 100, 10, 100, 5, "%"));

	public Fullbright() {
		super("Fullbright", "See clearly in dark areas (client-side lighting only)", Category.RENDER);
		INSTANCE = this;
	}

	public static boolean active() {
		return INSTANCE != null && INSTANCE.isEnabled();
	}
}
