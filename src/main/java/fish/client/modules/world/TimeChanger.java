package fish.client.modules.world;

import fish.client.core.Category;
import fish.client.core.Module;
import fish.client.settings.NumberSetting;

/** Client-side visual time of day (ClientLevelDataMixin). Server time is unaffected. */
public final class TimeChanger extends Module {
	public static TimeChanger INSTANCE;
	public final NumberSetting time = add(new NumberSetting("Time", "Ticks (0 = sunrise, 6000 = noon, 18000 = midnight)", 6000, 0, 23999, 250, ""));

	public TimeChanger() {
		super("Time Changer", "Changes the visual time of day on your screen only", Category.WORLD);
		INSTANCE = this;
	}

	public static boolean active() {
		return INSTANCE != null && INSTANCE.isEnabled();
	}
}
