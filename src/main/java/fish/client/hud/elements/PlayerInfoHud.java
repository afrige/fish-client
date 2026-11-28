package fish.client.hud.elements;

import fish.client.core.FishClient;
import fish.client.hud.HudAnchor;
import fish.client.hud.HudModule;
import fish.client.settings.BooleanSetting;
import fish.client.utils.ColorUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;

public final class PlayerInfoHud extends HudModule {
	public final BooleanSetting showName = add(new BooleanSetting("Name", "Show player name", true));
	public final BooleanSetting showPing = add(new BooleanSetting("Ping", "Show ping", true));
	public final BooleanSetting showCoords = add(new BooleanSetting("XYZ", "Show coordinates", false));

	public PlayerInfoHud() {
		super("Player Info", "Shows player name and connection info", false, HudAnchor.TOP_RIGHT, 4, 60);
	}

	@Override public int width() { return 120; }
	@Override public int height() { return 14 + (showCoords.on() ? 10 : 0); }

	@Override
	public void draw(GuiGraphics g, float partialTick, boolean editor) {
		panel(g, width(), height());
		String name = mc.player != null ? mc.player.getName().getString() : "Player";
		String ping = "-";
		if (mc.player != null && mc.getConnection() != null) {
			PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
			if (info != null) ping = info.getLatency() + "ms";
		}
		String line = (showName.on() ? name : "Player") + (showPing.on() ? "  •  " + ping : "");
		text(g, line, 4, 3, textColor.argb());
		if (showCoords.on() && mc.player != null) {
			String xyz = Math.round(mc.player.getX()) + " " + Math.round(mc.player.getY()) + " " + Math.round(mc.player.getZ());
			fish.client.gui.render.RenderUtil.text(g, xyz, 4, 14, ColorUtil.multiplyAlpha(textColor.argb(), 0.8f), textShadow.on());
		}
	}
}
