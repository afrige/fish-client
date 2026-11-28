package fish.client.hud.elements;

import fish.client.gui.render.RenderUtil;
import fish.client.hud.HudAnchor;
import fish.client.hud.HudModule;
import fish.client.settings.BooleanSetting;
import fish.client.utils.ColorUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** Armor pieces and held item with durability. */
public final class ArmorHud extends HudModule {
	private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
	public final BooleanSetting percent = add(new BooleanSetting("Percentage", "Show durability as percent instead of remaining uses", false));
	public final BooleanSetting held = add(new BooleanSetting("Held Item", "Include main-hand item", true));

	public ArmorHud() {
		super("Armor", "Equipped armor and durability", true, HudAnchor.BOTTOM_RIGHT, 4, 100);
	}

	@Override
	public int width() {
		return 18 + RenderUtil.width("100%") + 6;
	}

	@Override
	public int height() {
		return (held.on() ? 5 : 4) * 17 + 2;
	}

	@Override
	public boolean shouldRender() {
		if (mc.player == null) {
			return false;
		}
		for (EquipmentSlot slot : SLOTS) {
			if ((slot != EquipmentSlot.MAINHAND || held.on()) && !mc.player.getItemBySlot(slot).isEmpty()) {
				return true;
			}
		}
		return false;
	}

	@Override
	public void draw(GuiGraphics g, float partialTick, boolean editor) {
		panel(g, width(), height());
		int y = 1;
		for (EquipmentSlot slot : SLOTS) {
			if (slot == EquipmentSlot.MAINHAND && !held.on()) {
				continue;
			}
			ItemStack stack = mc.player == null ? ItemStack.EMPTY : mc.player.getItemBySlot(slot);
			if (!stack.isEmpty()) {
				g.renderItem(stack, 1, y);
				if (stack.isDamageableItem()) {
					int left = stack.getMaxDamage() - stack.getDamageValue();
					float f = left / (float) stack.getMaxDamage();
					String s = percent.on() ? Math.round(f * 100) + "%" : String.valueOf(left);
					text(g, s, 19, y + 4, ColorUtil.health(f));
				} else if (stack.getCount() > 1) {
					text(g, "x" + stack.getCount(), 19, y + 4, textColor.argb());
				}
			} else if (editor) {
				text(g, "-", 7, y + 4, 0x80FFFFFF);
			}
			y += 17;
		}
	}
}
