package fish.client.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Tracks the entity the player last attacked or aimed at (informational only). */
public final class TargetTracker {
	private static LivingEntity target;
	private static long lastSeen;

	private TargetTracker() {
	}

	public static void onAttack(Entity e) {
		if (e instanceof LivingEntity l) {
			target = l;
			lastSeen = System.currentTimeMillis();
		}
	}

	public static void tick(Minecraft mc) {
		if (mc.crosshairPickEntity instanceof LivingEntity l && l.isAlive()) {
			target = l;
			lastSeen = System.currentTimeMillis();
		}
		if (target != null && (!target.isAlive() || target.isRemoved() || mc.level == null || target.level() != mc.level)) {
			target = null;
		}
	}

	public static LivingEntity get(long timeoutMs) {
		return target != null && System.currentTimeMillis() - lastSeen <= timeoutMs ? target : null;
	}

	public static void clear() {
		target = null;
	}
}
