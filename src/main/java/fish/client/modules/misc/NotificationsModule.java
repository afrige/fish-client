package fish.client.modules.misc;

import fish.client.core.Category;
import fish.client.core.FishClient;
import fish.client.core.Module;
import fish.client.settings.BooleanSetting;
import fish.client.settings.ModeSetting;
import fish.client.settings.NumberSetting;

public final class NotificationsModule extends Module {
	public final BooleanSetting moduleToggles = add(new BooleanSetting("Module Toggles", "Notify when modules are toggled", true));
	public final NumberSetting duration = add(new NumberSetting("Duration", "How long notifications stay visible", 2.5, 1, 10, 0.5, "s"));
	public final ModeSetting position = add(new ModeSetting("Position", "Screen corner", "Bottom Right", "Bottom Right", "Top Right", "Bottom Left", "Top Left"));

	public NotificationsModule() {
		super("Notifications", "Toast notifications for module toggles and client events", Category.MISC, true);
		setHidden(true);
		for (var s : getSettings()) {
			s.onChange(this::apply);
		}
	}

	@Override
	protected void onEnable() {
		apply();
	}

	@Override
	protected void onDisable() {
		FishClient.get().notifications().configure(false, false, 0, position.get());
	}

	private void apply() {
		FishClient.get().notifications().configure(isEnabled(), moduleToggles.on(), Math.round(duration.get() * 1000), position.get());
	}
}
