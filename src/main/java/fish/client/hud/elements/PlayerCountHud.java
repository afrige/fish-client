package fish.client.hud.elements;

import fish.client.hud.HudAnchor;

public final class PlayerCountHud extends TextHud {
	public PlayerCountHud() { super("Player Count", "Online players on server", false, HudAnchor.TOP_RIGHT, 4, 162); }
	@Override protected String label() { return "Players"; }
	@Override protected String value() {
		if (mc.getConnection() == null) return "-";
		return String.valueOf(mc.getConnection().getOnlinePlayers().size());
	}
}
