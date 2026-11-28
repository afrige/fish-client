package fish.client.hud.elements;

import fish.client.hud.HudAnchor;
import fish.client.hud.HudModule;
import fish.client.utils.ColorUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public final class ServerInfoHud extends HudModule {
	public ServerInfoHud() {
		super("Server Info", "Shows server/IP/player count", false, HudAnchor.TOP_RIGHT, 4, 80);
	}

	@Override public int width() { return 130; }
	@Override public int height() { return 24; }

	@Override
	public void draw(GuiGraphics g, float partialTick, boolean editor) {
		panel(g, width(), height());
		String server = mc.getCurrentServer() != null ? mc.getCurrentServer().ip : (mc.hasSingleplayerServer() ? "Singleplayer" : "No server");
		String players = "-";
		if (mc.getConnection() != null) {
			List<PlayerInfo> list = mc.getConnection().getOnlinePlayers().stream().limit(999).collect(Collectors.toList());
			players = list.size() + " players";
		}
		text(g, fish.client.gui.render.RenderUtil.trim(server, 122), 4, 3, accent());
		fish.client.gui.render.RenderUtil.text(g, players, 4, 14, ColorUtil.multiplyAlpha(textColor.argb(), 0.85f), textShadow.on());
	}
}
