package fish.client.modules.combat;

import fish.client.core.Category;
import fish.client.core.FishClient;
import fish.client.core.Module;
import fish.client.event.Events;
import fish.client.settings.BooleanSetting;
import fish.client.utils.WorldRenderUtil;
import net.minecraft.world.phys.Vec3;

/** Draws a ring around you at your entity interaction range. */
public final class AttackRange extends Module {
	public final BooleanSetting inThirdPersonOnly = add(new BooleanSetting("Third Person Only", "Only show when the camera is in third person", false));

	public AttackRange() {
		super("Attack Range", "Visualizes your melee reach as a ring on the ground", Category.COMBAT);
		listen(Events.WorldRender.class, e -> {
			if (mc.player == null || (inThirdPersonOnly.on() && mc.options.getCameraType().isFirstPerson())) {
				return;
			}
			Vec3 p = WorldRenderUtil.lerpPos(mc.player, e.partialTick).add(0, 0.02, 0);
			WorldRenderUtil.circle(e.context, p, mc.player.entityInteractionRange(), 72,
					FishClient.get().theme().accent(), WorldRenderUtil.lineWidth(1.5f));
		});
	}
}
