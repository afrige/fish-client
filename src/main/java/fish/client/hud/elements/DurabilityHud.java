package fish.client.hud.elements;

import fish.client.gui.render.RenderUtil;
import fish.client.hud.HudAnchor;
import fish.client.hud.HudModule;
import fish.client.settings.NumberSetting;
import fish.client.utils.ColorUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

/** Held item durability with a low-durability warning. */
public final class DurabilityHud extends HudModule {
	public final NumberSetting warn = add(new NumberSetting("Warning Threshold", "Flash when durability falls below this", 10, 1, 50, 1, "%"));

	public DurabilityHud() {
		super("Durability", "Held item durability", false, HudAnchor.BOTTOM_CENTER, 0, 58);
	}

	private ItemStack stack() {
		return mc.player == null ? ItemStack.EMPTY : mc.player.getMainHandItem();
	}

	@Override
	public boolean shouldRender() {
		return stack().isDamageableItem();
	}

	@Override
	public int width() {
		return 18 + RenderUtil.width("0000/0000") + 6;
	}

	@Override
	public int height() {
		return 18;
	}

	@Override
	public void draw(GuiGraphics g, float partialTick, boolean editor) {
		ItemStack s = stack();
		panel(g, width(), height());
		if (!s.isDamageableItem()) {
			text(g, "No tool", 4, 5, textColor.argb());
			return;
		}
		g.renderItem(s, 1, 1);
		int left = s.getMaxDamage() - s.getDamageValue();
		float f = left / (float) s.getMaxDamage();
		boolean low = f * 100 < warn.get();
		int col = low && (System.currentTimeMillis() / 400) % 2 == 0 ? 0xFFFF4D5E : ColorUtil.health(f);
		text(g, left + "/" + s.getMaxDamage(), 19, 5, col);
	}
}
