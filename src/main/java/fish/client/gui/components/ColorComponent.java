package fish.client.gui.components;

import fish.client.gui.render.RenderUtil;
import fish.client.gui.theme.ThemeManager;
import fish.client.settings.ColorSetting;
import fish.client.utils.Animation;
import fish.client.utils.ColorUtil;
import net.minecraft.client.gui.GuiGraphics;

/** Color picker with saturation/value square, hue bar and alpha bar. */
public final class ColorComponent extends SettingComponent<ColorSetting> {
	private static final int PICKER = 64;
	private boolean open;
	private int dragTarget;
	private float hue;
	private float sat;
	private float val;
	private final Animation expand = new Animation(0f);

	public ColorComponent(ColorSetting s) {
		super(s);
		syncFromSetting();
	}

	private void syncFromSetting() {
		float[] hsv = ColorUtil.toHsv(setting.argb());
		hue = hsv[0];
		sat = hsv[1];
		val = hsv[2];
	}

	@Override
	public int height() {
		return ROW + Math.round(expand.get() * (PICKER + 8));
	}

	@Override
	protected void draw(GuiGraphics g, int mx, int my, ThemeManager t) {
		label(g, t);
		expand.setTarget(open ? 1f : 0f);
		float e = expand.update(1.8f * t.animationSpeed());
		String hex = setting.hex();
		int sw = x + width - 22;
		RenderUtil.text(g, hex, sw - RenderUtil.width(hex) - 4, y + 4, t.textDim(), false);
		checker(g, sw, y + 2, sw + 22, y + 14);
		RenderUtil.roundedRect(g, sw, y + 2, sw + 22, y + 14, 3, setting.argb());
		if (e <= 0.01f) {
			return;
		}
		int py = y + ROW + 2;
		g.enableScissor(x, y + ROW, x + width, y + height());
		int squareX = x;
		for (int i = 0; i < 32; i++) {
			int sx = squareX + PICKER * i / 32;
			int ex = squareX + PICKER * (i + 1) / 32;
			int top = ColorUtil.fromHsv(hue, i / 31f, 1f, 255);
			g.fillGradient(sx, py, ex, py + PICKER, top, 0xFF000000);
		}
		int cx = squareX + Math.round(sat * PICKER);
		int cy = py + Math.round((1 - val) * PICKER);
		RenderUtil.roundedOutline(g, cx - 3, cy - 3, cx + 3, cy + 3, 2, 0xFFFFFFFF);
		int hx = squareX + PICKER + 8;
		for (int i = 0; i < PICKER; i++) {
			g.fill(hx, py + i, hx + 10, py + i + 1, ColorUtil.fromHsv(i / (float) PICKER, 1f, 1f, 255));
		}
		int hy = py + Math.round(hue * PICKER);
		g.fill(hx - 1, hy - 1, hx + 11, hy + 1, 0xFFFFFFFF);
		int ax = hx + 18;
		checker(g, ax, py, ax + 10, py + PICKER);
		g.fillGradient(ax, py, ax + 10, py + PICKER, ColorUtil.withAlpha(setting.argb(), 255), ColorUtil.withAlpha(setting.argb(), 0));
		int ay = py + Math.round((1 - setting.alpha() / 255f) * PICKER);
		g.fill(ax - 1, ay - 1, ax + 11, ay + 1, 0xFFFFFFFF);
		RenderUtil.text(g, "A " + Math.round(setting.alpha() / 2.55f) + "%", ax + 16, py + 2, t.textDim(), false);
		g.disableScissor();
	}

	private static void checker(GuiGraphics g, int x1, int y1, int x2, int y2) {
		for (int yy = y1; yy < y2; yy += 4) {
			for (int xx = x1; xx < x2; xx += 4) {
				g.fill(xx, yy, Math.min(x2, xx + 4), Math.min(y2, yy + 4), ((xx - x1 + yy - y1) / 4 & 1) == 0 ? 0xFF888888 : 0xFF555555);
			}
		}
	}

	@Override
	protected boolean onClick(double mx, double my, int button) {
		if (my < y + ROW) {
			if (button == 1) {
				setting.reset();
				syncFromSetting();
			} else {
				open = !open;
				syncFromSetting();
			}
			return true;
		}
		if (!open) {
			return true;
		}
		int py = y + ROW + 2;
		int hx = x + PICKER + 8;
		int ax = hx + 18;
		if (mx >= x && mx < x + PICKER) {
			dragTarget = 1;
		} else if (mx >= hx - 2 && mx < hx + 12) {
			dragTarget = 2;
		} else if (mx >= ax - 2 && mx < ax + 12) {
			dragTarget = 3;
		} else {
			return true;
		}
		update(mx, my, py, hx, ax);
		return true;
	}

	@Override
	public void drag(double mx, double my) {
		if (dragTarget != 0) {
			int hx = x + PICKER + 8;
			update(mx, my, y + ROW + 2, hx, hx + 18);
		}
	}

	private void update(double mx, double my, int py, int hx, int ax) {
		float fy = (float) Math.max(0, Math.min(1, (my - py) / PICKER));
		int alpha = setting.alpha();
		switch (dragTarget) {
			case 1 -> {
				sat = (float) Math.max(0, Math.min(1, (mx - x) / PICKER));
				val = 1 - fy;
			}
			case 2 -> hue = Math.min(0.999f, fy);
			case 3 -> alpha = Math.round((1 - fy) * 255);
			default -> {
			}
		}
		setting.set(ColorUtil.fromHsv(hue, sat, val, alpha));
	}

	@Override
	public void release() {
		dragTarget = 0;
	}

	@Override
	public void unfocus() {
		open = false;
	}
}
