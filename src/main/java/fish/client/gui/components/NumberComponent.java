package fish.client.gui.components;

import fish.client.gui.render.RenderUtil;
import fish.client.gui.theme.ThemeManager;
import fish.client.settings.NumberSetting;
import fish.client.utils.Animation;
import net.minecraft.client.gui.GuiGraphics;

public final class NumberComponent extends SettingComponent<NumberSetting> {
	private boolean dragging;
	private final Animation fill;

	public NumberComponent(NumberSetting s) {
		super(s);
		fill = new Animation(fraction());
	}

	private float fraction() {
		return (float) ((setting.get() - setting.getMin()) / (setting.getMax() - setting.getMin()));
	}

	@Override
	public int height() {
		return 22;
	}

	@Override
	protected void draw(GuiGraphics g, int mx, int my, ThemeManager t) {
		label(g, t);
		String v = setting.format();
		RenderUtil.text(g, v, x + width - RenderUtil.width(v), y + 4, t.accent(), false);
		int by = y + 15;
		RenderUtil.roundedRect(g, x, by, x + width, by + 3, 1, 0xFF22324A);
		fill.setTarget(fraction());
		float f = fill.update(2.5f * t.animationSpeed());
		int fx = x + Math.round(width * f);
		RenderUtil.horizontalGradient(g, x, by, Math.max(x + 1, fx), by + 3, t.accent(), t.accent2());
		RenderUtil.circle(g, fx, by + 1, dragging ? 4 : 3, 0xFFFFFFFF);
	}

	@Override
	protected boolean onClick(double mx, double my, int button) {
		if (button == 1) {
			setting.reset();
			return true;
		}
		dragging = true;
		drag(mx, my);
		return true;
	}

	@Override
	public void drag(double mx, double my) {
		if (dragging) {
			double f = Math.max(0, Math.min(1, (mx - x) / width));
			setting.set(setting.getMin() + f * (setting.getMax() - setting.getMin()));
		}
	}

	@Override
	public void release() {
		dragging = false;
	}
}
