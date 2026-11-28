package fish.client.gui.components;

import fish.client.core.FishClient;
import fish.client.gui.render.RenderUtil;
import fish.client.gui.theme.ThemeManager;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

/** Lightweight single-line text input. */
public final class TextField {
	public int x;
	public int y;
	public int w;
	public int h = 16;
	public String text = "";
	public boolean focused;
	private final String placeholder;
	private final int maxLength;

	public TextField(String placeholder, int maxLength) {
		this.placeholder = placeholder;
		this.maxLength = maxLength;
	}

	public void render(GuiGraphics g, int mx, int my) {
		ThemeManager t = FishClient.get().theme();
		RenderUtil.roundedRect(g, x, y, x + w, y + h, Math.min(t.radius(), 6), focused ? 0xFF132539 : 0xFF0D1B2B);
		RenderUtil.roundedOutline(g, x, y, x + w, y + h, Math.min(t.radius(), 6), focused ? t.accent() : 0xFF1E3248);
		String s = text.isEmpty() && !focused ? placeholder : text;
		while (RenderUtil.width(s) > w - 14 && !s.isEmpty()) {
			s = s.substring(1);
		}
		boolean caret = focused && (System.currentTimeMillis() / 500) % 2 == 0;
		RenderUtil.text(g, s + (caret ? "_" : ""), x + 6, y + (h - 8) / 2f, text.isEmpty() && !focused ? t.textDim() : t.text(), false);
	}

	public boolean click(double mx, double my) {
		focused = RenderUtil.hovered(mx, my, x, y, w, h);
		return focused;
	}

	public boolean key(int key, boolean ctrl) {
		if (!focused) {
			return false;
		}
		if (key == GLFW.GLFW_KEY_BACKSPACE && !text.isEmpty()) {
			text = ctrl ? "" : text.substring(0, text.length() - 1);
			return true;
		}
		if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_ENTER) {
			focused = false;
			return true;
		}
		return key != GLFW.GLFW_KEY_RIGHT_SHIFT && key != GLFW.GLFW_KEY_LEFT_SHIFT;
	}

	public boolean character(String s) {
		if (!focused) {
			return false;
		}
		if (text.length() < maxLength) {
			text += s;
		}
		return true;
	}
}
