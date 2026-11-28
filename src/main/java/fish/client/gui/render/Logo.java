package fish.client.gui.render;

import fish.client.core.FishClient;
import fish.client.gui.theme.ThemeManager;
import fish.client.utils.ColorUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.RenderPipelines;

/** Draws the Fish Client logo texture and gradient wordmark. */
public final class Logo {
	public static final Identifier ICON = FishClient.id("icon.png");

	private Logo() {
	}

	public static void icon(GuiGraphics g, int x, int y, int size, float alpha) {
		g.blit(RenderPipelines.GUI_TEXTURED, ICON, x, y, 0f, 0f, size, size, size, size, size, size, ColorUtil.multiplyAlpha(0xFFFFFFFF, alpha));
	}

	/** Gradient "FISH CLIENT" wordmark drawn per character. Returns width. */
	public static int wordmark(GuiGraphics g, String text, float x, float y, float scale, float alpha, boolean animate) {
		ThemeManager t = FishClient.get().theme();
		g.pose().pushMatrix();
		g.pose().translate(x, y);
		g.pose().scale(scale, scale);
		int cx = 0;
		double time = System.nanoTime() / 1e9;
		int total = RenderUtil.width(text);
		for (int i = 0; i < text.length(); i++) {
			String ch = String.valueOf(text.charAt(i));
			float f = total == 0 ? 0 : (float) RenderUtil.width(text.substring(0, i)) / Math.max(1, total);
			if (animate) {
				f = (float) (0.5 + 0.5 * Math.sin(f * Math.PI * 2 - time * 2));
			}
			int color = ColorUtil.multiplyAlpha(t.accentGradient(f), alpha);
			RenderUtil.text(g, ch, cx, 0, color, true);
			cx += RenderUtil.width(ch);
		}
		g.pose().popMatrix();
		return Math.round(total * scale);
	}
}
