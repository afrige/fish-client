package fish.client.hud.elements;

import fish.client.gui.render.RenderUtil;
import fish.client.hud.HudAnchor;
import fish.client.hud.HudModule;
import fish.client.settings.BooleanSetting;
import net.minecraft.client.gui.GuiGraphics;

/** Single-line "Label value" element. */
public abstract class TextHud extends HudModule {
	public final BooleanSetting showLabel = add(new BooleanSetting("Show Label", "Show the accent-colored label", true));

	protected TextHud(String name, String description, boolean def, HudAnchor anchor, float x, float y) {
		super(name, description, def, anchor, x, y);
	}

	protected abstract String label();

	protected abstract String value();

	private String prefix() {
		return showLabel.on() ? label() + " " : "";
	}

	@Override
	public int width() {
		return RenderUtil.width(prefix() + value()) + 8;
	}

	@Override
	public int height() {
		return 14;
	}

	@Override
	public void draw(GuiGraphics g, float partialTick, boolean editor) {
		panel(g, width(), height());
		String p = prefix();
		text(g, p, 4, 3, accent());
		text(g, value(), 4 + RenderUtil.width(p), 3, textColor.argb());
	}
}
