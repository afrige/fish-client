package fish.client.hud.elements;

import fish.client.hud.HudAnchor;
import java.util.Locale;

public final class RotationHud extends TextHud {
	public RotationHud() { super("Rotation", "Yaw and pitch", false, HudAnchor.TOP_RIGHT, 4, 178); }
	@Override protected String label() { return "Rot"; }
	@Override protected String value() {
		if (mc.player == null) return "-";
		return String.format(Locale.ROOT, "%.1f / %.1f", net.minecraft.util.Mth.wrapDegrees(mc.player.getYRot()), mc.player.getXRot());
	}
}
