package fish.client.modules.combat;

import fish.client.core.Category;
import fish.client.core.FishClient;
import fish.client.core.Module;
import fish.client.event.Events;
import fish.client.gui.render.RenderUtil;
import java.util.Locale;
import net.minecraft.world.entity.Entity;

/** Shows the distance to the entity under your crosshair. */
public final class EntityDistance extends Module {
	public EntityDistance() {
		super("Entity Distance", "Distance to the entity you are looking at", Category.COMBAT);
		listen(Events.HudRender.class, e -> {
			Entity t = mc.crosshairPickEntity;
			if (t == null || mc.player == null || mc.screen != null || mc.options.hideGui) {
				return;
			}
			String s = String.format(Locale.ROOT, "%.2fm", mc.player.distanceTo(t));
			RenderUtil.centeredText(e.graphics, s, e.graphics.guiWidth() / 2f, e.graphics.guiHeight() / 2f - 16, FishClient.get().theme().accent(), true);
		});
	}
}
