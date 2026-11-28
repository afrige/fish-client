package fish.client.hud.elements;

import fish.client.hud.HudAnchor;

public final class ChunkCoordsHud extends TextHud {
	public ChunkCoordsHud() { super("Chunk Coords", "Current chunk coordinates", false, HudAnchor.TOP_RIGHT, 4, 114); }
	@Override protected String label() { return "Chunk"; }
	@Override protected String value() {
		if (mc.player == null) return "-";
		int cx = mc.player.blockPosition().getX() >> 4;
		int cz = mc.player.blockPosition().getZ() >> 4;
		return cx + " " + cz;
	}
}
