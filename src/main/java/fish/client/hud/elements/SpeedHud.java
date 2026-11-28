package fish.client.hud.elements;

import fish.client.hud.HudAnchor;
import fish.client.hud.HudModule;
import fish.client.utils.ColorUtil;
import net.minecraft.client.gui.GuiGraphics;

public final class SpeedHud extends HudModule {
	public SpeedHud() { super("Speed", "Shows movement speed", false, HudAnchor.BOTTOM_LEFT, 4, 80); }
	@Override public int width() { return 70; }
	@Override public int height() { return 14; }
	@Override public void draw(GuiGraphics g, float partialTick, boolean editor) {
		panel(g, width(), height());
		double speed = 0;
		if (mc.player != null) {
			double dx = mc.player.getX() - mc.player.xOld;
			double dz = mc.player.getZ() - mc.player.zOld;
			speed = Math.sqrt(dx*dx + dz*dz) * 20;
		}
		String v = String.format("%.2f b/s", speed);
		text(g, "Speed ", 4, 3, accent());
		fish.client.gui.render.RenderUtil.text(g, v, 4 + fish.client.gui.render.RenderUtil.width("Speed "), 3, textColor.argb(), textShadow.on());
	}
}
