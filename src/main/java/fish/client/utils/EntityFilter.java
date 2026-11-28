package fish.client.utils;

import fish.client.core.Module;
import fish.client.settings.BooleanSetting;
import fish.client.settings.ColorSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

/** Shared entity-type toggles and colors for visual modules. */
public final class EntityFilter {
	public final BooleanSetting players;
	public final BooleanSetting mobs;
	public final BooleanSetting animals;
	public final BooleanSetting items;
	public final ColorSetting playerColor;
	public final ColorSetting mobColor;
	public final ColorSetting animalColor;
	public final ColorSetting itemColor;

	public EntityFilter(Module m, ModuleAdder adder, boolean itemsDefault) {
		players = adder.add(new BooleanSetting("Players", "Include players", true));
		mobs = adder.add(new BooleanSetting("Mobs", "Include hostile mobs", true));
		animals = adder.add(new BooleanSetting("Animals", "Include passive animals", false));
		items = adder.add(new BooleanSetting("Items", "Include dropped items", itemsDefault));
		playerColor = adder.add(new ColorSetting("Player Color", "Color for players", 0xFF00D4FF));
		mobColor = adder.add(new ColorSetting("Mob Color", "Color for hostile mobs", 0xFFFF4D5E));
		animalColor = adder.add(new ColorSetting("Animal Color", "Color for animals", 0xFF3DDC84));
		itemColor = adder.add(new ColorSetting("Item Color", "Color for items", 0xFFFFD166));
	}

	public interface ModuleAdder {
		<S extends fish.client.settings.Setting<?>> S add(S s);
	}

	/** Returns the color for the entity, or 0 if it is filtered out. */
	public int color(Entity e) {
		if (e == Minecraft.getInstance().player) {
			return 0;
		}
		if (e instanceof Player) {
			return players.on() ? playerColor.argb() : 0;
		}
		if (e instanceof Enemy) {
			return mobs.on() ? mobColor.argb() : 0;
		}
		if (e instanceof Animal) {
			return animals.on() ? animalColor.argb() : 0;
		}
		if (e instanceof ItemEntity) {
			return items.on() ? itemColor.argb() : 0;
		}
		return 0;
	}
}
