package fish.client.gui.components;

import fish.client.core.Module;
import fish.client.gui.render.RenderUtil;
import fish.client.gui.theme.ThemeManager;
import fish.client.settings.Setting;
import fish.client.utils.Animation;
import fish.client.utils.ColorUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

/** A module row in the ClickGUI with toggle switch and expandable settings. */
public final class ModuleCard {
	public static final int HEADER = 30;
	private static final int PAD = 8;

	private final Module module;
	private final List<SettingComponent<?>> components = new ArrayList<>();
	private final Animation expand = new Animation(0f);
	private final Animation toggle;
	private final Animation hover = new Animation(0f);
	private final Button resetButton;
	private boolean expanded;
	private int x;
	private int y;
	private int w;

	public ModuleCard(Module module) {
		this.module = module;
		this.toggle = new Animation(module.isEnabled() ? 1f : 0f);
		for (Setting<?> s : module.getSettings()) {
			components.add(Components.create(s));
		}
		if (!module.isSettingsOnly()) {
			components.add(Components.create(module.getKeybind()));
		}
		resetButton = new Button("Reset to defaults", module::resetSettings);
	}

	public Module module() {
		return module;
	}

	private int settingsHeight() {
		int h = 0;
		for (SettingComponent<?> c : components) {
			if (c.setting().isVisible()) {
				h += c.height() + 2;
			}
		}
		return h + 22 + PAD;
	}

	public int height() {
		return HEADER + Math.round(expand.get() * settingsHeight());
	}

	public void render(GuiGraphics g, int x, int y, int w, int mx, int my, ThemeManager t, int clipTop, int clipBottom) {
		this.x = x;
		this.y = y;
		this.w = w;
		expand.setTarget(expanded ? 1f : 0f);
		float e = expand.update(1.6f * t.animationSpeed());
		int h = height();
		if (y > clipBottom || y + h < clipTop) {
			layoutComponents();
			return;
		}
		boolean over = RenderUtil.hovered(mx, my, x, y, w, HEADER) && my >= clipTop && my < clipBottom;
		hover.setTarget(over ? 1f : 0f);
		float hv = hover.update(1.6f * t.animationSpeed());
		int r = t.radius();
		int base = ColorUtil.lerp(t.panelLight(), ColorUtil.lerp(t.panelLight(), t.accent(), 0.10f), hv);
		if (module.isEnabled() && !module.isSettingsOnly()) base = ColorUtil.lerp(base, ColorUtil.withAlpha(t.accent(), 38), 0.45f);
		RenderUtil.roundedRect(g, x, y, x + w, y + h, r, base);
		if (hv > 0.01f) RenderUtil.roundedOutline(g, x, y, x + w, y + h, r, ColorUtil.withAlpha(t.accent(), Math.round(45 + hv * 90)));
		toggle.setTarget(module.isEnabled() ? 1f : 0f);
		float tg = toggle.update(1.6f * t.animationSpeed());
		if (tg > 0.01f) {
			RenderUtil.roundedRect(g, x, y + 4, x + 3, y + HEADER - 4, 1, ColorUtil.multiplyAlpha(t.accent(), tg));
		}
		RenderUtil.text(g, module.getName(), x + 10, y + 6, ColorUtil.lerp(t.text(), t.accent(), tg * 0.55f), false);
		int switchSpace = module.isSettingsOnly() ? 16 : 44;
		RenderUtil.text(g, RenderUtil.trim(module.getDescription(), w - 20 - switchSpace), x + 10, y + 17, ColorUtil.withAlpha(t.textDim(), 220), false);
		if (!module.isSettingsOnly()) {
			BooleanComponent.Switch.draw(g, x + w - 44, y + 10, tg, t);
		}
		String arrow = expanded ? "\u25B4" : "\u25BE";
		RenderUtil.text(g, arrow, x + w - 14, y + 11, hv > 0.5f ? t.accent() : t.textDim(), false);
		if (e > 0.01f) {
			g.enableScissor(x, Math.max(y + HEADER, clipTop), x + w, Math.min(y + h, clipBottom));
			g.fill(x + 8, y + HEADER, x + w - 8, y + HEADER + 1, ColorUtil.withAlpha(t.accent(), 50));
			layoutComponents();
			for (SettingComponent<?> c : components) {
				if (c.setting().isVisible()) {
					c.render(g, mx, my);
				}
			}
			resetButton.render(g, mx, my, 1f);
			g.disableScissor();
		}
	}

	private void layoutComponents() {
		int cy = y + HEADER + 4;
		for (SettingComponent<?> c : components) {
			if (c.setting().isVisible()) {
				c.layout(x + 12, cy, w - 24);
				cy += c.height() + 2;
			}
		}
		resetButton.at(x + 12, cy + 2, 96, 14);
	}

	public boolean click(double mx, double my, int button) {
		if (RenderUtil.hovered(mx, my, x, y, w, HEADER)) {
			boolean onSwitch = mx >= x + w - 48 && mx < x + w - 20;
			if (button == 0 && onSwitch && !module.isSettingsOnly()) {
				module.toggle();
			} else if (button == 1 || mx >= x + w - 20 || module.isSettingsOnly()) {
				expanded = !expanded;
				if (!expanded) {
					unfocus();
				}
			} else if (button == 0) {
				module.toggle();
			}
			return true;
		}
		if (!expanded || expand.get() < 0.9f) {
			return false;
		}
		boolean handled = false;
		for (SettingComponent<?> c : components) {
			if (!c.setting().isVisible()) {
				continue;
			}
			if (!handled && c.click(mx, my, button)) {
				handled = true;
			} else {
				c.unfocus();
			}
		}
		if (!handled && button == 0 && resetButton.click(mx, my)) {
			handled = true;
		}
		return handled;
	}

	public void drag(double mx, double my) {
		for (SettingComponent<?> c : components) {
			c.drag(mx, my);
		}
	}

	public void release() {
		for (SettingComponent<?> c : components) {
			c.release();
		}
	}

	public boolean key(int key, boolean ctrl) {
		for (SettingComponent<?> c : components) {
			if (c.capturesKeyboard() && c.key(key, ctrl)) {
				return true;
			}
		}
		return false;
	}

	public boolean character(String s) {
		for (SettingComponent<?> c : components) {
			if (c.capturesKeyboard() && c.character(s)) {
				return true;
			}
		}
		return false;
	}

	public boolean capturesKeyboard() {
		for (SettingComponent<?> c : components) {
			if (c.capturesKeyboard()) {
				return true;
			}
		}
		return false;
	}

	public void unfocus() {
		for (SettingComponent<?> c : components) {
			c.unfocus();
		}
	}
}
