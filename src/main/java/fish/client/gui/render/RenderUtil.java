package fish.client.gui.render;

import fish.client.utils.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** 2D drawing helpers built only on {@link GuiGraphics} primitives. */
public final class RenderUtil {
	private RenderUtil() {
	}

	public static Font font() {
		return Minecraft.getInstance().font;
	}

	public static void rect(GuiGraphics g, float x1, float y1, float x2, float y2, int color) {
		g.fill(Math.round(x1), Math.round(y1), Math.round(x2), Math.round(y2), color);
	}

	public static void roundedRect(GuiGraphics g, int x1, int y1, int x2, int y2, int radius, int color) {
		if (ColorUtil.alpha(color) == 0 || x2 <= x1 || y2 <= y1) return;
		int r = Math.max(0, Math.min(radius, Math.min((x2 - x1) / 2, (y2 - y1) / 2)));
		if (r == 0) { g.fill(x1, y1, x2, y2, color); return; }
		g.fill(x1, y1 + r, x2, y2 - r, color);
		for (int i = 0; i < r; i++) {
			int inset = cornerInset(r, i);
			g.fill(x1 + inset, y1 + i, x2 - inset, y1 + i + 1, color);
			g.fill(x1 + inset, y2 - i - 1, x2 - inset, y2 - i, color);
		}
	}

	public static void roundedGradient(GuiGraphics g, int x1, int y1, int x2, int y2, int radius, int top, int bottom) {
		int r = Math.max(0, Math.min(radius, Math.min((x2 - x1) / 2, (y2 - y1) / 2)));
		int h = y2 - y1; if (h <= 0) return;
		g.fillGradient(x1, y1 + r, x2, y2 - r, ColorUtil.lerp(top, bottom, (float) r / h), ColorUtil.lerp(top, bottom, (float) (h - r) / h));
		for (int i = 0; i < r; i++) {
			int inset = cornerInset(r, i);
			g.fill(x1 + inset, y1 + i, x2 - inset, y1 + i + 1, ColorUtil.lerp(top, bottom, (float) i / h));
			g.fill(x1 + inset, y2 - i - 1, x2 - inset, y2 - i, ColorUtil.lerp(top, bottom, (float) (h - i - 1) / h));
		}
	}

	public static void horizontalGradient(GuiGraphics g, int x1, int y1, int x2, int y2, int left, int right) {
		int w = x2 - x1; if (w <= 0) return;
		int slices = Math.min(w, 32);
		for (int i = 0; i < slices; i++) {
			int sx = x1 + w * i / slices; int ex = x1 + w * (i + 1) / slices;
			g.fill(sx, y1, ex, y2, ColorUtil.lerp(left, right, (float) i / Math.max(1, slices - 1)));
		}
	}

	public static void roundedOutline(GuiGraphics g, int x1, int y1, int x2, int y2, int radius, int color) {
		int r = Math.max(0, Math.min(radius, Math.min((x2 - x1) / 2, (y2 - y1) / 2)));
		g.fill(x1 + r, y1, x2 - r, y1 + 1, color);
		g.fill(x1 + r, y2 - 1, x2 - r, y2, color);
		g.fill(x1, y1 + r, x1 + 1, y2 - r, color);
		g.fill(x2 - 1, y1 + r, x2, y2 - r, color);
		for (int i = 0; i < r; i++) {
			int inset = cornerInset(r, i);
			int next = i + 1 < r ? cornerInset(r, i + 1) : 0;
			int w = Math.max(1, inset - next);
			g.fill(x1 + inset, y1 + i, x1 + inset + w, y1 + i + 1, color);
			g.fill(x2 - inset - w, y1 + i, x2 - inset, y1 + i + 1, color);
			g.fill(x1 + inset, y2 - i - 1, x1 + inset + w, y2 - i, color);
			g.fill(x2 - inset - w, y2 - i - 1, x2 - inset, y2 - i, color);
		}
	}

	private static int cornerInset(int r, int row) {
		double dy = r - row - 0.5;
		return (int) Math.round(r - Math.sqrt(Math.max(0, r * r - dy * dy)));
	}

	public static void circle(GuiGraphics g, int cx, int cy, int radius, int color) {
		for (int dy = -radius; dy < radius; dy++) {
			double y = dy + 0.5;
			int half = (int) Math.round(Math.sqrt(Math.max(0, radius * radius - y * y)));
			g.fill(cx - half, cy + dy, cx + half, cy + dy + 1, color);
		}
	}

	public static void shadow(GuiGraphics g, int x1, int y1, int x2, int y2, int radius, int size, int color) {
		int a = ColorUtil.alpha(color);
		for (int i = size; i > 0; i--) {
			int alpha = a * (size - i + 1) / (size * size);
			roundedRect(g, x1 - i, y1 - i + 1, x2 + i, y2 + i + 1, radius + i, ColorUtil.withAlpha(color, alpha));
		}
	}

	public static void text(GuiGraphics g, String s, float x, float y, int color, boolean shadow) {
		g.drawString(font(), s, Math.round(x), Math.round(y), color, shadow);
	}

	public static void centeredText(GuiGraphics g, String s, float cx, float y, int color, boolean shadow) {
		g.drawString(font(), s, Math.round(cx - font().width(s) / 2f), Math.round(y), color, shadow);
	}

	public static void scaledText(GuiGraphics g, String s, float x, float y, float scale, int color, boolean shadow) {
		g.pose().pushMatrix();
		g.pose().translate(x, y);
		g.pose().scale(scale, scale);
		g.drawString(font(), s, 0, 0, color, shadow);
		g.pose().popMatrix();
	}

	public static int width(String s) {
		return font().width(s);
	}

	public static boolean hovered(double mx, double my, double x, double y, double w, double h) {
		return mx >= x && my >= y && mx < x + w && my < y + h;
	}

	public static String trim(String s, int maxWidth) {
		if (width(s) <= maxWidth) return s;
		return font().plainSubstrByWidth(s, Math.max(0, maxWidth - width("..."))) + "...";
	}
}
