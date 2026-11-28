package fish.client.modules.movement;

import fish.client.core.Category;
import fish.client.core.Module;
import fish.client.event.Events;

/** Holds sneak while enabled (bind a key to toggle). */
public final class ToggleSneak extends Module {
	public ToggleSneak() {
		super("Toggle Sneak", "Keeps you sneaking while enabled; bind a key to toggle it", Category.MOVEMENT);
		listen(Events.Tick.class, e -> {
			if (mc.player != null && mc.screen == null) {
				mc.options.keyShift.setDown(true);
			}
		});
	}

	@Override
	protected void onDisable() {
		mc.options.keyShift.setDown(false);
	}
}
