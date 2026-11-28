package fish.client.modules.performance;

import fish.client.core.Category;
import fish.client.core.Module;
import fish.client.settings.NumberSetting;

/** Caps FPS while the game window is not focused (FramerateLimitTrackerMixin). */
public final class BackgroundFpsLimit extends Module {
	public static BackgroundFpsLimit INSTANCE;
	public final NumberSetting limit = add(new NumberSetting("Limit", "FPS cap when the window is unfocused", 30, 5, 120, 5, " FPS"));

	public BackgroundFpsLimit() {
		super("Background FPS Limit", "Saves power and heat when you alt-tab", Category.PERFORMANCE);
		INSTANCE = this;
	}
}
