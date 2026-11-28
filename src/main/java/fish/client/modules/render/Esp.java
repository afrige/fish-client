package fish.client.modules.render;

import fish.client.core.Category;
import fish.client.core.Module;
import fish.client.event.Events;
import fish.client.settings.ModeSetting;
import fish.client.settings.NumberSetting;
import fish.client.utils.EntityFilter;
import fish.client.utils.WorldRenderUtil;
import net.minecraft.world.entity.Entity;

/** Visual entity highlighting: glow outlines (EntityRendererMixin) or 3D boxes. */
public final class Esp extends Module {
	public static Esp INSTANCE;
	public final ModeSetting mode = add(new ModeSetting("Mode", "Outline uses the glowing effect; Box draws 3D boxes", "Outline", "Outline", "Box"));
	public final EntityFilter filter = new EntityFilter(this, this::add, false);
	public final NumberSetting range = add(new NumberSetting("Range", "Maximum distance", 64, 8, 256, 8, "m"));

	public Esp() {
		super("ESP", "Highlights players, mobs, animals and items (visual only)", Category.RENDER);
		INSTANCE = this;
		listen(Events.WorldRender.class, e -> {
			if (!mode.is("Box") || mc.level == null || mc.player == null) {
				return;
			}
			float w = WorldRenderUtil.lineWidth(1.5f);
			for (Entity en : mc.level.entitiesForRendering()) {
				int c = outlineColor(en);
				if (c != 0) {
					WorldRenderUtil.box(e.context, WorldRenderUtil.renderBox(en, e.partialTick), c, w);
				}
			}
		});
	}

	/** Color for an entity, or 0 when it should not be highlighted. */
	public int outlineColor(Entity e) {
		if (!isEnabled() || mc.player == null || e.distanceToSqr(mc.player) > range.get() * range.get()) {
			return 0;
		}
		return filter.color(e);
	}

	public boolean glow(Entity e) {
		return mode.is("Outline") && outlineColor(e) != 0;
	}

	@Override
	public String getSuffix() {
		return mode.get();
	}
}
