package fish.client.modules.render;

import fish.client.core.Category;
import fish.client.core.Module;
import fish.client.event.Events;
import fish.client.settings.BooleanSetting;
import fish.client.settings.NumberSetting;
import fish.client.utils.EntityFilter;
import fish.client.utils.WorldRenderUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Draws entity bounding boxes (visual only; does not change hitbox sizes). */
public final class Hitboxes extends Module {
	public final EntityFilter filter = new EntityFilter(this, this::add, true);
	public final NumberSetting range = add(new NumberSetting("Range", "Maximum distance", 48, 8, 128, 4, "m"));
	public final NumberSetting width = add(new NumberSetting("Line Width", "Line thickness", 1.5, 0.5, 4, 0.5, ""));
	public final BooleanSetting lookLine = add(new BooleanSetting("Look Direction", "Show where entities are looking", true));
	public final BooleanSetting eyeLine = add(new BooleanSetting("Eye Height", "Show the eye-height plane", false));

	public Hitboxes() {
		super("Hitboxes", "Shows entity hitboxes", Category.RENDER);
		listen(Events.WorldRender.class, e -> {
			if (mc.level == null || mc.player == null) {
				return;
			}
			double r2 = range.get() * range.get();
			float w = WorldRenderUtil.lineWidth(width.floatValue());
			for (Entity en : mc.level.entitiesForRendering()) {
				int c = filter.color(en);
				if (c == 0 || en.distanceToSqr(mc.player) > r2 || en.isInvisibleTo(mc.player)) {
					continue;
				}
				AABB box = WorldRenderUtil.renderBox(en, e.partialTick);
				WorldRenderUtil.box(e.context, box, c, w);
				if (eyeLine.on()) {
					double y = box.minY + en.getEyeHeight();
					WorldRenderUtil.box(e.context, new AABB(box.minX, y, box.minZ, box.maxX, y, box.maxZ), 0xFFFF4D5E, w);
				}
				if (lookLine.on() && !(en instanceof net.minecraft.world.entity.item.ItemEntity)) {
					Vec3 eye = WorldRenderUtil.lerpPos(en, e.partialTick).add(0, en.getEyeHeight(), 0);
					WorldRenderUtil.line(e.context, WorldRenderUtil.lines(e.context), eye, eye.add(en.getViewVector(e.partialTick).scale(2)), 0xFF2B6CFF, w);
				}
			}
		});
	}
}
