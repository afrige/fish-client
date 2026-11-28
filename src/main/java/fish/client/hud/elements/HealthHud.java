package fish.client.hud.elements;

import fish.client.hud.HudAnchor;
import java.util.Locale;

public final class HealthHud extends TextHud {
	public HealthHud() { super("Health", "Player health value", false, HudAnchor.BOTTOM_LEFT, 4, 96); }
	@Override protected String label() { return "HP"; }
	@Override protected String value() {
		if (mc.player == null) return "-";
		return String.format(Locale.ROOT, "%.1f/%.1f", mc.player.getHealth(), mc.player.getMaxHealth());
	}
}
