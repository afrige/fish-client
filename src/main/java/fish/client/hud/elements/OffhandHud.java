package fish.client.hud.elements;

import fish.client.hud.HudAnchor;

public final class OffhandHud extends TextHud {
	public OffhandHud() { super("Offhand", "Offhand item name", false, HudAnchor.BOTTOM_CENTER, 0, 96); }
	@Override protected String label() { return "Offhand"; }
	@Override protected String value() {
		if (mc.player == null) return "-";
		var s = mc.player.getOffhandItem();
		return s.isEmpty() ? "Empty" : s.getHoverName().getString();
	}
}
