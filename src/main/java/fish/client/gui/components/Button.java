package fish.client.gui.components;

import fish.client.core.FishClient;
import fish.client.gui.render.RenderUtil;
import fish.client.gui.theme.ThemeManager;
import fish.client.utils.Animation;
import fish.client.utils.ColorUtil;
import net.minecraft.client.gui.GuiGraphics;

/** Themed animated button used across Fish Client screens. */
public final class Button {
	public int x;
	public int y;
	public int w;
	public int h;
	public String label;
	public boolean active = true;
	public boolean primary;
	private final Runnable action;
	private final Animation hover = new Animation(0f);

	public Button(String label, Runnable action) {
		this.label = label;
		this.action = action;
	}

	public Button at(int x, int y, int w, int h) {
		this.x = x;
		this.y = y;
		this.w = w;
		this.h = h;
		return this;
	}

	public Button primary() {
		this.primary = true;
		return this;
	}

	public void render(GuiGraphics g, int mx, int my, float alpha) {
		ThemeManager t = FishClient.get().theme();
		boolean over = active && RenderUtil.hovered(mx, my, x, y, w, h);
		hover.setTarget(over ? 1f : 0f);
		float hv = hover.update(1.6f * t.animationSpeed());
		int r = Math.min(t.radius(), h / 2);
		int base = primary ? ColorUtil.lerp(t.accent(), t.accent2(), hv * 0.5f) : ColorUtil.lerp(t.panelLight(), ColorUtil.withAlpha(t.accent(), 90), hv);
		if (!active) {
			base = ColorUtil.multiplyAlpha(t.panel(), 0.6f);
		}
		RenderUtil.roundedRect(g, x, y, x + w, y + h, r, ColorUtil.multiplyAlpha(base, alpha));
		if (hv > 0.01f && !primary) {
			RenderUtil.roundedOutline(g, x, y, x + w, y + h, r, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(t.accent(), Math.round(200 * hv)), alpha));
		}
		int tc = primary ? 0xFF02121C : active ? t.text() : t.textDim();
		RenderUtil.centeredText(g, RenderUtil.trim(label, w - 6), x + w / 2f, y + (h - 8) / 2f, ColorUtil.multiplyAlpha(tc, alpha), !primary);
	}

	public boolean click(double mx, double my) {
		if (active && RenderUtil.hovered(mx, my, x, y, w, h)) {
			net.minecraft.client.Minecraft.getInstance().getSoundManager().play(
					net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0f));
			action.run();
			return true;
		}
		return false;
	}
}
