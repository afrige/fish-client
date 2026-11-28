package fish.client.hud.elements;

import fish.client.core.FishClient;
import fish.client.gui.render.Logo;
import fish.client.gui.render.RenderUtil;
import fish.client.hud.HudAnchor;
import fish.client.hud.HudModule;
import fish.client.settings.BooleanSetting;
import net.minecraft.client.gui.GuiGraphics;

public final class WatermarkHud extends HudModule {
	public final BooleanSetting showVersion = add(new BooleanSetting("Show Version", "Show the client version", true));
	public final BooleanSetting animated = add(new BooleanSetting("Animated Gradient", "Animate the wordmark gradient", true));

	public WatermarkHud() {
		super("Watermark", "Fish Client logo", true, HudAnchor.TOP_LEFT, 4, 4);
	}

	private String version() {
		return showVersion.on() ? " v" + FishClient.VERSION : "";
	}

	@Override
	public int width() {
		return 24 + RenderUtil.width("FISH CLIENT") + RenderUtil.width(version()) + 6;
	}

	@Override
	public int height() {
		return 20;
	}

	@Override
	public void draw(GuiGraphics g, float partialTick, boolean editor) {
		panel(g, width(), height());
		Logo.icon(g, 3, 2, 16, 1f);
		int w = Logo.wordmark(g, "FISH CLIENT", 22, 6, 1f, 1f, animated.on());
		text(g, version(), 22 + w, 6, FishClient.get().theme().textDim());
	}
}
