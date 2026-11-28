package fish.client.hud.elements;

import fish.client.hud.HudAnchor;
import net.minecraft.core.registries.BuiltInRegistries;

public final class HeldItemHud extends TextHud {
	public HeldItemHud() { super("Held Item", "Main hand item name", false, HudAnchor.BOTTOM_CENTER, 0, 80); }
	@Override protected String label() { return "Item"; }
	@Override protected String value() {
		if (mc.player == null) return "-";
		var s = mc.player.getMainHandItem();
		return s.isEmpty() ? "Empty" : s.getHoverName().getString();
	}
}
