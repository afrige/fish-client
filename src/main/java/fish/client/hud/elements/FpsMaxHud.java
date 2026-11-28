package fish.client.hud.elements;

import fish.client.hud.HudAnchor;

public final class FpsMaxHud extends TextHud {
	public FpsMaxHud() { super("Max FPS", "Highest FPS in recent window", false, HudAnchor.TOP_LEFT, 4, 74); }
	@Override protected String label() { return "Max FPS"; }
	@Override protected String value() {
		var p = fish.client.core.FishClient.get().performance();
		// reuse frames: estimate max from min frame time
		double minMs = Double.MAX_VALUE;
		var f = p.frames();
		int n = f.count();
		for (int i = 0; i < n; i++) minMs = Math.min(minMs, f.get(i) / 1e6);
		if (minMs == Double.MAX_VALUE || minMs <= 0) return "-";
		return String.valueOf((int)Math.round(1000.0 / minMs));
	}
}
