package fish.client.hud.elements;

import fish.client.hud.HudAnchor;

public final class XpHud extends TextHud {
	public XpHud() { super("XP", "Experience level and progress", false, HudAnchor.BOTTOM_LEFT, 4, 128); }
	@Override protected String label() { return "XP"; }
	@Override protected String value() {
		if (mc.player == null) return "-";
		return mc.player.experienceLevel + "  " + Math.round(mc.player.experienceProgress * 100) + "%";
	}
}
