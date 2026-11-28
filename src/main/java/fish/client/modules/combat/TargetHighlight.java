package fish.client.modules.combat;

import fish.client.core.Category;
import fish.client.core.Module;
import fish.client.event.Events;
import fish.client.utils.ColorUtil;
import fish.client.utils.TargetTracker;
import fish.client.utils.WorldRenderUtil;
import net.minecraft.world.entity.LivingEntity;

/** Outlines your current target, colored by its health. */
public final class TargetHighlight extends Module {
	public TargetHighlight() {
		super("Target Highlight", "Highlights the entity you are fighting, colored by health", Category.COMBAT);
		listen(Events.WorldRender.class, e -> {
			LivingEntity t = TargetTracker.get(3000);
			if (t == null || t == mc.player) {
				return;
			}
			int c = ColorUtil.health(t.getHealth() / t.getMaxHealth());
			WorldRenderUtil.box(e.context, WorldRenderUtil.renderBox(t, e.partialTick).inflate(0.05), c, WorldRenderUtil.lineWidth(2.5f));
		});
	}
}
