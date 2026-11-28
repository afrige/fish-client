package fish.client.modules.movement;

import fish.client.core.Category;
import fish.client.core.FishClient;
import fish.client.core.Module;
import fish.client.event.Events;
import fish.client.gui.render.RenderUtil;
import fish.client.settings.NumberSetting;
import java.util.Locale;
import net.minecraft.world.phys.Vec3;

/** Small readout under the crosshair with speed, vertical velocity and movement state. */
public final class MovementInfo extends Module {
	public final NumberSetting offset = add(new NumberSetting("Offset", "Distance below the crosshair", 20, 8, 80, 1, "px"));

	public MovementInfo() {
		super("Movement Info", "Shows speed, vertical speed and sprint/sneak/fly state", Category.MOVEMENT);
		listen(Events.HudRender.class, e -> {
			if (mc.player == null || mc.options.hideGui || mc.screen != null) {
				return;
			}
			Vec3 d = mc.player.position().subtract(mc.player.xo, mc.player.yo, mc.player.zo);
			double h = Math.sqrt(d.x * d.x + d.z * d.z) * 20;
			String state = mc.player.getAbilities().flying ? "Flying" : mc.player.isSwimming() ? "Swimming"
					: mc.player.isSprinting() ? "Sprinting" : mc.player.isShiftKeyDown() ? "Sneaking" : mc.player.onGround() ? "Walking" : "Airborne";
			String s = String.format(Locale.ROOT, "%.2f m/s  \u2195 %.2f  %s", h, d.y * 20, state);
			int x = e.graphics.guiWidth() / 2;
			int y = e.graphics.guiHeight() / 2 + offset.intValue();
			RenderUtil.centeredText(e.graphics, s, x, y, FishClient.get().theme().text(), true);
		});
	}
}
