package fish.client.gui.components;

import fish.client.core.FishClient;
import fish.client.gui.render.RenderUtil;
import fish.client.gui.theme.ThemeManager;
import fish.client.utils.Animation;
import fish.client.utils.ColorUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Styled main-menu button that keeps vanilla button behavior. */
public class FishMainMenuButton extends Button {
	private final Animation hover = new Animation(0f);
	private final boolean primary;

	public FishMainMenuButton(int x, int y, int w, int h, Component message, OnPress onPress, boolean primary) {
		super(x, y, w, h, message, onPress, DEFAULT_NARRATION);
		this.primary = primary;
	}

	public FishMainMenuButton(int x, int y, int w, int h, Component message, OnPress onPress) {
		this(x, y, w, h, message, onPress, false);
	}

	@Override
	protected void renderContents(GuiGraphics g, int mx, int my, float partialTick) {
		ThemeManager t = FishClient.get() != null ? FishClient.get().theme() : null;
		int accent = t != null ? t.accent() : 0xFF00C8FF;
		int accent2 = t != null ? t.accent2() : 0xFF2B8CFF;
		int panel = t != null ? t.panel() : 0xFF0B1B2E;
		int text = t != null ? t.text() : 0xFFEAF6FF;
		boolean over = this.isHoveredOrFocused() && this.active;
		hover.setTarget(over ? 1f : 0f);
		float hv = hover.update(1.8f * (t != null ? t.animationSpeed() : 1f));
		int x1 = getX(), y1 = getY(), x2 = getX() + getWidth(), y2 = getY() + getHeight();
		int r = Math.min(8, getHeight() / 2);
		int bg = primary
				? ColorUtil.lerp(ColorUtil.withAlpha(accent, 180), ColorUtil.withAlpha(accent2, 220), hv)
				: ColorUtil.lerp(ColorUtil.withAlpha(panel, 190), ColorUtil.withAlpha(0xFF182E43, 230), hv * 0.8f);
		if (!active) bg = ColorUtil.multiplyAlpha(bg, 0.45f);
		RenderUtil.shadow(g, x1, y1 + 1, x2, y2 + 1, r, 4, ColorUtil.withAlpha(0x000000, Math.round(60 + hv * 30)));
		RenderUtil.roundedRect(g, x1, y1, x2, y2, r, bg);
		int border = primary ? ColorUtil.withAlpha(0xFFFFFFFF, 55) : ColorUtil.withAlpha(accent, Math.round(active ? 45 + hv * 150 : 30));
		RenderUtil.roundedOutline(g, x1, y1, x2, y2, r, border);
		if (active) RenderUtil.roundedRect(g, x1 + 4, y2 - 2, x2 - 4, y2 - 1, 0, ColorUtil.withAlpha(accent, primary ? 120 : Math.round(50 + hv * 140)));
		int tc = !active ? 0xFF7A8A99 : primary ? 0xFF07131E : text;
		RenderUtil.centeredText(g, RenderUtil.trim(getMessage().getString(), getWidth() - 12), x1 + getWidth() / 2f, y1 + (getHeight() - 8) / 2f, tc, false);
	}
}
