package fish.client.modules.render;

import fish.client.core.Category;
import fish.client.core.Module;
import fish.client.settings.BooleanSetting;
import fish.client.settings.NumberSetting;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Adds health and distance to vanilla name tags (applied in EntityRendererMixin). */
public final class Nametags extends Module {
	public static Nametags INSTANCE;
	public final BooleanSetting health = add(new BooleanSetting("Health", "Show health", true));
	public final BooleanSetting distance = add(new BooleanSetting("Distance", "Show distance", true));
	public final BooleanSetting always = add(new BooleanSetting("Always Show", "Show tags on all living entities, not only named ones", true));
	public final NumberSetting range = add(new NumberSetting("Range", "Maximum distance for forced tags", 32, 4, 64, 1, "m"));
	public final BooleanSetting playersOnly = add(new BooleanSetting("Players Only", "Only modify player name tags", false));

	public Nametags() {
		super("Nametags", "Custom name tags with health and distance", Category.RENDER);
		INSTANCE = this;
	}

	public boolean forceShow(Entity e, double distSq) {
		if (!always.on() || !(e instanceof LivingEntity) || e == mc.player || e instanceof net.minecraft.world.entity.decoration.ArmorStand || e.isInvisible()) {
			return false;
		}
		if (playersOnly.on() && !(e instanceof Player)) {
			return false;
		}
		return distSq <= range.get() * range.get();
	}

	public Component decorate(Entity e, Component name) {
		if (playersOnly.on() && !(e instanceof Player)) {
			return name;
		}
		MutableComponent c = name.copy();
		if (health.on() && e instanceof LivingEntity l) {
			float hp = (l.getHealth() + l.getAbsorptionAmount()) / 2f;
			float f = l.getHealth() / l.getMaxHealth();
			ChatFormatting col = f > 0.66f ? ChatFormatting.GREEN : f > 0.33f ? ChatFormatting.YELLOW : ChatFormatting.RED;
			c.append(Component.literal(String.format(java.util.Locale.ROOT, " %.1f\u2764", hp)).withStyle(col));
		}
		if (distance.on() && mc.player != null) {
			c.append(Component.literal(String.format(java.util.Locale.ROOT, " %.0fm", mc.player.distanceTo(e))).withStyle(ChatFormatting.GRAY));
		}
		return c;
	}
}
