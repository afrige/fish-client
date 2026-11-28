package fish.client.gui.components;

import fish.client.gui.render.RenderUtil;
import fish.client.gui.theme.ThemeManager;
import fish.client.settings.ModeSetting;
import fish.client.utils.Animation;
import fish.client.utils.ColorUtil;
import net.minecraft.client.gui.GuiGraphics;

/** Dropdown: click to expand the option list, click an option to select. */
public final class ModeComponent extends SettingComponent<ModeSetting> {
	private boolean open;
	private final Animation expand = new Animation(0f);

	public ModeComponent(ModeSetting s) {
		super(s);
	}

	@Override
	public int height() {
		return ROW + Math.round(expand.get() * setting.getModes().size() * 12);
	}

	@Override
	protected void draw(GuiGraphics g, int mx, int my, ThemeManager t) {
		label(g, t);
		expand.setTarget(open ? 1f : 0f);
		float e = expand.update(1.8f * t.animationSpeed());
		String v = setting.get() + (open ? " \u25B4" : " \u25BE");
		int bw = RenderUtil.width(v) + 8;
		RenderUtil.roundedRect(g, x + width - bw, y + 2, x + width, y + 14, 3, 0xFF1A2B40);
		RenderUtil.text(g, v, x + width - bw + 4, y + 4, t.accent(), false);
		if (e > 0.01f) {
			int listY = y + ROW;
			int h = Math.round(e * setting.getModes().size() * 12);
			g.enableScissor(x, listY, x + width, listY + h);
			RenderUtil.roundedRect(g, x + 4, listY, x + width, listY + setting.getModes().size() * 12, 3, 0xFF0F1F33);
			for (int i = 0; i < setting.getModes().size(); i++) {
				String m = setting.getModes().get(i);
				int oy = listY + i * 12;
				boolean sel = setting.is(m);
				boolean over = RenderUtil.hovered(mx, my, x + 4, oy, width - 4, 12);
				if (over) {
					g.fill(x + 4, oy, x + width, oy + 12, ColorUtil.withAlpha(t.accent(), 40));
				}
				if (sel) {
					g.fill(x + 4, oy + 2, x + 6, oy + 10, t.accent());
				}
				RenderUtil.text(g, m, x + 10, oy + 2, sel ? t.accent() : t.text(), false);
			}
			g.disableScissor();
		}
	}

	@Override
	protected boolean onClick(double mx, double my, int button) {
		if (my < y + ROW) {
			if (button == 1) {
				setting.cycle(1);
			} else {
				open = !open;
			}
			return true;
		}
		if (open) {
			int i = (int) ((my - y - ROW) / 12);
			if (i >= 0 && i < setting.getModes().size()) {
				setting.set(setting.getModes().get(i));
				open = false;
			}
		}
		return true;
	}

	@Override
	public void unfocus() {
		open = false;
	}
}
