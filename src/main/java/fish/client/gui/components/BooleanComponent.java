package fish.client.gui.components;

import fish.client.gui.render.RenderUtil;
import fish.client.gui.theme.ThemeManager;
import fish.client.settings.BooleanSetting;
import fish.client.utils.Animation;
import net.minecraft.client.gui.GuiGraphics;

public final class BooleanComponent extends SettingComponent<BooleanSetting> {
	private final Animation knob;

	public BooleanComponent(BooleanSetting s) {
		super(s);
		knob = new Animation(s.on() ? 1f : 0f);
	}

	@Override
	protected void draw(GuiGraphics g, int mx, int my, ThemeManager t) {
		label(g, t);
		knob.setTarget(setting.on() ? 1f : 0f);
		Switch.draw(g, x + width - 20, y + 3, knob.update(1.6f * t.animationSpeed()), t);
	}

	@Override
	protected boolean onClick(double mx, double my, int button) {
		setting.toggle();
		return true;
	}

	/** Shared toggle switch drawing (also used by module cards). */
	public static final class Switch {
		private Switch() {
		}

		public static void draw(GuiGraphics g, int x, int y, float p, ThemeManager t) {
			int off = 0xFF2A3A4E;
			int on = t.accent();
			RenderUtil.roundedRect(g, x, y, x + 20, y + 10, 5, fish.client.utils.ColorUtil.lerp(off, on, p));
			int kx = Math.round(x + 1 + p * 10);
			RenderUtil.circle(g, kx + 4, y + 5, 4, 0xFFFFFFFF);
		}
	}
}
