package fish.client.modules.movement;

import fish.client.core.Category;
import fish.client.core.Module;
import fish.client.event.Events;
import fish.client.settings.ModeSetting;

/** Keeps the sprint key held (vanilla sprint rules still apply: hunger, blindness, etc.). */
public final class ToggleSprint extends Module {
	public final ModeSetting mode = add(new ModeSetting("Mode", "Always: sprint whenever moving forward. Toggle: press sprint key to switch", "Always", "Always", "Toggle"));
	private boolean toggled = true;
	private boolean wasPhysicallyDown;

	public ToggleSprint() {
		super("Toggle Sprint", "Sprint without holding the sprint key", Category.MOVEMENT);
		listen(Events.Tick.class, e -> tick());
	}

	private void tick() {
		if (mc.player == null) {
			return;
		}
		boolean physical = com.mojang.blaze3d.platform.InputConstants.isKeyDown(mc.getWindow(),
				com.mojang.blaze3d.platform.InputConstants.getKey(mc.options.keySprint.saveString()).getValue());
		if (mode.is("Toggle") && physical && !wasPhysicallyDown && mc.screen == null) {
			toggled = !toggled;
		}
		wasPhysicallyDown = physical;
		boolean want = mode.is("Always") || toggled;
		if (want && mc.screen == null && mc.options.keyUp.isDown()) {
			mc.options.keySprint.setDown(true);
		}
	}

	@Override
	protected void onDisable() {
		mc.options.keySprint.setDown(false);
	}

	@Override
	public String getSuffix() {
		return mode.is("Toggle") ? (toggled ? "On" : "Off") : null;
	}
}
