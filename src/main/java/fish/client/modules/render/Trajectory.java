package fish.client.modules.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import fish.client.core.Category;
import fish.client.core.FishClient;
import fish.client.core.Module;
import fish.client.event.Events;
import fish.client.utils.WorldRenderUtil;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.EggItem;
import net.minecraft.world.item.EnderpearlItem;
import net.minecraft.world.item.ExperienceBottleItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SnowballItem;
import net.minecraft.world.item.ThrowablePotionItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Predicts where your held projectile will land (visual aid; does not aim for you). */
public final class Trajectory extends Module {
	public Trajectory() {
		super("Projectile Trajectory", "Shows the predicted path of bows, tridents and throwables", Category.RENDER);
		listen(Events.WorldRender.class, e -> render(e.context, e.partialTick));
	}

	private record Physics(double speed, double gravity, double drag) {
	}

	private Physics physics(ItemStack s) {
		Item i = s.getItem();
		if (i instanceof BowItem) {
			if (mc.player.getUseItem() != s) {
				return null;
			}
			float p = BowItem.getPowerForTime(mc.player.getTicksUsingItem());
			return p < 0.1f ? null : new Physics(p * 3.0, 0.05, 0.99);
		}
		if (i instanceof CrossbowItem) {
			return CrossbowItem.isCharged(s) ? new Physics(3.15, 0.05, 0.99) : null;
		}
		if (i instanceof TridentItem) {
			return mc.player.getUseItem() == s ? new Physics(2.5, 0.05, 0.99) : null;
		}
		if (i instanceof SnowballItem || i instanceof EggItem || i instanceof EnderpearlItem) {
			return new Physics(1.5, 0.03, 0.99);
		}
		if (i instanceof ThrowablePotionItem) {
			return new Physics(0.5, 0.05, 0.99);
		}
		if (i instanceof ExperienceBottleItem) {
			return new Physics(0.7, 0.07, 0.99);
		}
		return null;
	}

	private void render(net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext ctx, float pt) {
		if (mc.player == null || mc.level == null || !mc.options.getCameraType().isFirstPerson()) {
			return;
		}
		Physics ph = physics(mc.player.getItemInHand(InteractionHand.MAIN_HAND));
		if (ph == null) {
			ph = physics(mc.player.getItemInHand(InteractionHand.OFF_HAND));
		}
		if (ph == null) {
			return;
		}
		Vec3 pos = WorldRenderUtil.lerpPos(mc.player, pt).add(0, mc.player.getEyeHeight() - 0.1, 0);
		Vec3 vel = mc.player.getViewVector(pt).normalize().scale(ph.speed);
		int col = FishClient.get().theme().accent();
		float w = WorldRenderUtil.lineWidth(2f);
		VertexConsumer vc = WorldRenderUtil.lines(ctx);
		for (int step = 0; step < 300; step++) {
			Vec3 next = pos.add(vel);
			HitResult hit = mc.level.clip(new ClipContext(pos, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
			if (hit.getType() != HitResult.Type.MISS) {
				Vec3 h = hit.getLocation();
				WorldRenderUtil.line(ctx, vc, pos, h, col, w);
				WorldRenderUtil.box(ctx, new AABB(h.x - 0.25, h.y - 0.25, h.z - 0.25, h.x + 0.25, h.y + 0.25, h.z + 0.25), FishClient.get().theme().accent2(), w);
				return;
			}
			if (step > 0) {
				WorldRenderUtil.line(ctx, vc, pos, next, col, w);
			}
			pos = next;
			vel = vel.scale(ph.drag).subtract(0, ph.gravity, 0);
			if (pos.y < mc.level.getMinY() - 16) {
				return;
			}
		}
	}
}
