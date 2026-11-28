package fish.client.gui.components;

import com.mojang.blaze3d.platform.InputConstants;
import fish.client.gui.render.RenderUtil;
import fish.client.gui.theme.ThemeManager;
import fish.client.settings.KeybindSetting;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

public final class KeybindComponent extends SettingComponent<KeybindSetting> {
	private boolean listening;

	public KeybindComponent(KeybindSetting s) {
		super(s);
	}

	public static String keyName(int key) {
		if (key <= 0) {
			return "None";
		}
		return InputConstants.Type.KEYSYM.getOrCreate(key).getDisplayName().getString();
	}

	@Override
	protected void draw(GuiGraphics g, int mx, int my, ThemeManager t) {
		label(g, t);
		String v = listening ? "Press a key..." : keyName(setting.key());
		int bw = RenderUtil.width(v) + 10;
		RenderUtil.roundedRect(g, x + width - bw, y + 2, x + width, y + 14, 3, listening ? t.accent() : 0xFF1A2B40);
		RenderUtil.text(g, v, x + width - bw + 5, y + 4, listening ? 0xFF001018 : t.text(), false);
	}

	@Override
	protected boolean onClick(double mx, double my, int button) {
		if (button == 1) {
			setting.set(KeybindSetting.NONE);
			listening = false;
		} else {
			listening = !listening;
		}
		return true;
	}

	@Override
	public boolean key(int key, boolean ctrl) {
		if (!listening) {
			return false;
		}
		if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_BACKSPACE || key == GLFW.GLFW_KEY_DELETE) {
			setting.set(KeybindSetting.NONE);
		} else {
			setting.set(key);
		}
		listening = false;
		return true;
	}

	@Override
	public boolean capturesKeyboard() {
		return listening;
	}

	@Override
	public void unfocus() {
		listening = false;
	}
}
