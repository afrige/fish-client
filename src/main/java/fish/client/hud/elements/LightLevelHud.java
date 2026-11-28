package fish.client.hud.elements;

import fish.client.hud.HudAnchor;
import net.minecraft.world.level.LightLayer;

public final class LightLevelHud extends TextHud {
	public LightLevelHud() { super("Light Level", "Block and sky light at your position", false, HudAnchor.TOP_RIGHT, 4, 130); }
	@Override protected String label() { return "Light"; }
	@Override protected String value() {
		if (mc.player == null || mc.level == null) return "-";
		var pos = mc.player.blockPosition();
		int block = mc.level.getBrightness(LightLayer.BLOCK, pos);
		int sky = mc.level.getBrightness(LightLayer.SKY, pos);
		return block + " block / " + sky + " sky";
	}
}
