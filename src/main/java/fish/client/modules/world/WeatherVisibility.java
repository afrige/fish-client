package fish.client.modules.world;

import fish.client.core.Category;
import fish.client.core.Module;

/** Hides rain and snow rendering (WeatherEffectRendererMixin). Gameplay weather is unchanged. */
public final class WeatherVisibility extends Module {
	public static WeatherVisibility INSTANCE;

	public WeatherVisibility() {
		super("Hide Weather", "Hides rain and snow visuals", Category.WORLD);
		INSTANCE = this;
	}

	public static boolean hidden() {
		return INSTANCE != null && INSTANCE.isEnabled();
	}
}
