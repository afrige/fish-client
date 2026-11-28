package fish.client.hud.elements;

import fish.client.hud.HudAnchor;

public final class DimensionHud extends TextHud {
	public DimensionHud() { super("Dimension", "Current dimension", false, HudAnchor.TOP_RIGHT, 4, 146); }
	@Override protected String label() { return "Dim"; }
	@Override protected String value() {
		if (mc.level == null) return "-";
		String raw = String.valueOf(mc.level.dimension());
		int i = raw.indexOf(" / ");
		String pathRaw = i >= 0 ? raw.substring(i + 3, raw.length() - 1) : raw;
		String path = pathRaw.contains(":") ? pathRaw.substring(pathRaw.indexOf(":") + 1) : pathRaw;
		if (path.isEmpty()) return "-";
		return path.substring(0, 1).toUpperCase() + path.substring(1).replace("_", " ");
	}
}
