package fish.client.gui.components;

import fish.client.gui.render.RenderUtil;
import fish.client.gui.theme.ThemeManager;
import fish.client.settings.TextSetting;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

public final class TextComponent extends SettingComponent<TextSetting> {
	private boolean focused;
	private String buffer = "";

	public TextComponent(TextSetting s) {
		super(s);
	}

	@Override
	public int height() {
		return 30;
	}

	@Override
	protected void draw(GuiGraphics g, int mx, int my, ThemeManager t) {
		label(g, t);
		int by = y + 15;
		RenderUtil.roundedRect(g, x, by, x + width, by + 13, 3, focused ? 0xFF15283F : 0xFF101E30);
		if (focused) {
			RenderUtil.roundedOutline(g, x, by, x + width, by + 13, 3, t.accent());
		}
		String shown = focused ? buffer : setting.get();
		String trimmed = shown;
		while (RenderUtil.width(trimmed) > width - 10 && !trimmed.isEmpty()) {
			trimmed = trimmed.substring(1);
		}
		boolean caret = focused && (System.currentTimeMillis() / 500) % 2 == 0;
		RenderUtil.text(g, trimmed + (caret ? "_" : ""), x + 4, by + 3, t.text(), false);
	}

	@Override
	protected boolean onClick(double mx, double my, int button) {
		if (!focused) {
			focused = true;
			buffer = setting.get();
		}
		return true;
	}

	@Override
	public boolean key(int key, boolean ctrl) {
		if (!focused) {
			return false;
		}
		switch (key) {
			case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> {
				setting.set(buffer);
				focused = false;
			}
			case GLFW.GLFW_KEY_ESCAPE -> focused = false;
			case GLFW.GLFW_KEY_BACKSPACE -> {
				if (!buffer.isEmpty()) {
					buffer = ctrl ? "" : buffer.substring(0, buffer.length() - 1);
				}
			}
			default -> {
			}
		}
		return true;
	}

	@Override
	public boolean character(String s) {
		if (!focused) {
			return false;
		}
		if (buffer.length() + s.length() <= setting.getMaxLength()) {
			buffer += s;
		}
		return true;
	}

	@Override
	public boolean capturesKeyboard() {
		return focused;
	}

	@Override
	public void unfocus() {
		if (focused) {
			setting.set(buffer);
		}
		focused = false;
	}
}
