package fish.client.hud.elements;

import fish.client.hud.HudAnchor;

public final class HungerHud extends TextHud {
	public HungerHud() { super("Hunger", "Food and saturation", false, HudAnchor.BOTTOM_LEFT, 4, 112); }
	@Override protected String label() { return "Food"; }
	@Override protected String value() {
		if (mc.player == null) return "-";
		var f = mc.player.getFoodData();
		return f.getFoodLevel() + "/20  sat " + String.format(java.util.Locale.ROOT, "%.1f", f.getSaturationLevel());
	}
}
