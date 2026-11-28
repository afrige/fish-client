package fish.client.hud.elements;

import fish.client.gui.render.RenderUtil;
import fish.client.hud.HudAnchor;
import fish.client.hud.HudModule;
import fish.client.settings.BooleanSetting;
import net.minecraft.client.gui.GuiGraphics;

public abstract class HudModule2 extends HudModule {
	public final BooleanSetting showLabel = add(new BooleanSetting("Show Label", "Show the accent-colored label on first line", true));

	protected HudModule2(String name, String description, boolean def, HudAnchor anchor, float x, float y) {
		super(name, description, def, anchor, x, y);
	}

	protected abstract String[] lines();

	@Override public int width() {
		int w = 0; for (String l : lines()) w = Math.max(w, RenderUtil.width(l));
		return w + 8;
	}
	@Override public int height() { return Math.max(14, lines().length * 10 + 4); }

	@Override
	public void draw(GuiGraphics g, float partialTick, boolean editor) {
		String[] ls = lines();
		panel(g, width(), height());
		for (int i = 0; i < ls.length; i++) {
			int y = 3 + i * 10;
			if (i == 0 && showLabel.on() && ls[i].contains(":")) {
				int idx = ls[i].indexOf(':') + 1;
				String a = ls[i].substring(0, idx);
				String b = ls[i].substring(idx);
				text(g, a, 4, y, accent());
				text(g, b, 4 + RenderUtil.width(a), y, textColor.argb());
			} else {
				text(g, ls[i], 4, y, i == 0 ? accent() : textColor.argb());
			}
		}
	}
}
