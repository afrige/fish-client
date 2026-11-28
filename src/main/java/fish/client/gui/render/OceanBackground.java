package fish.client.gui.render;

import fish.client.core.FishClient;
import fish.client.utils.ColorUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

/** Animated premium background for title/custom screens. */
public final class OceanBackground {
	private OceanBackground() {}

	public static void render(GuiGraphics g, int w, int h, float alpha) {
		int top = ColorUtil.multiplyAlpha(0xFF030812, alpha);
		int mid = ColorUtil.multiplyAlpha(0xFF071827, alpha);
		int bottom = ColorUtil.multiplyAlpha(0xFF04101D, alpha);
		g.fillGradient(0, 0, w, h / 2, top, mid);
		g.fillGradient(0, h / 2, w, h, mid, bottom);
		float t = (System.currentTimeMillis() % 16000L) / 16000f;
		int accent = FishClient.get() != null ? FishClient.get().theme().accent() : 0xFF00D4FF;
		int accent2 = FishClient.get() != null ? FishClient.get().theme().accent2() : 0xFF2B8CFF;

		// ambient orbs
		for (int i = 0; i < 6; i++) {
			float p = (t + i * 0.17f) % 1f;
			int cx = Math.round(w * (0.1f + 0.16f * i) + Mth.sin((t + i * 0.21f) * Mth.TWO_PI) * 55);
			int cy = Math.round(Mth.lerp(p, h + 80, -80));
			int r = 90 + (i % 3) * 28;
			int c = ColorUtil.multiplyAlpha(ColorUtil.withAlpha(i % 2 == 0 ? accent : accent2, 18 + (i % 3) * 4), alpha);
			RenderUtil.circle(g, cx, cy, r, c);
			RenderUtil.circle(g, cx, cy, Math.max(20, r / 2), ColorUtil.multiplyAlpha(ColorUtil.withAlpha(0xFFFFFFFF, 5), alpha));
		}

		// subtle grid
		int grid = ColorUtil.multiplyAlpha(0x0FFFFFFF, alpha);
		for (int x = 0; x < w; x += 40) g.fill(x, 0, x + 1, h, grid);
		for (int y = 0; y < h; y += 40) g.fill(0, y, w, y + 1, grid);
		// diagonal sheen
		for (int i = -h; i < w; i += 120) {
			int c = ColorUtil.multiplyAlpha(ColorUtil.withAlpha(accent, 7), alpha);
			g.fill(i, 0, i + 1, h, c);
		}

		// vignette
		g.fillGradient(0, 0, w, 90, ColorUtil.multiplyAlpha(0x88000000, alpha), 0);
		g.fillGradient(0, h - 120, w, h, 0, ColorUtil.multiplyAlpha(0xBB02060D, alpha));
		g.fill(0, 0, 2, h, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(accent, 25), alpha));
		g.fill(w - 2, 0, w, h, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(accent2, 25), alpha));

		// bottom accent
		for (int x = 0; x < w; x++) {
			float f = (float) x / Math.max(1, w - 1);
			int c = ColorUtil.multiplyAlpha(ColorUtil.lerp(accent, accent2, f), alpha);
			g.fill(x, h - 2, x + 1, h, c);
			g.fill(x, h - 3, x + 1, h - 2, ColorUtil.multiplyAlpha(c, 0.25f));
		}
	}
}
