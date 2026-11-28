package fish.client.gui.components;

import fish.client.core.FishClient;
import fish.client.gui.render.RenderUtil;
import fish.client.gui.theme.ThemeManager;
import fish.client.settings.Setting;
import fish.client.utils.Animation;
import fish.client.utils.ColorUtil;
import net.minecraft.client.gui.GuiGraphics;

/** Base widget for a single setting row inside an expanded module card. */
public abstract class SettingComponent<S extends Setting<?>> {
	public static final int ROW = 16;
	protected final S setting;
	protected int x;
	protected int y;
	protected int width;
	protected final Animation hover = new Animation(0f);

	protected SettingComponent(S setting) {
		this.setting = setting;
	}

	public S setting() {
		return setting;
	}

	public void layout(int x, int y, int width) {
		this.x = x;
		this.y = y;
		this.width = width;
	}

	public int height() {
		return ROW;
	}

	public final void render(GuiGraphics g, int mx, int my) {
		ThemeManager t = theme();
		boolean over = RenderUtil.hovered(mx, my, x, y, width, height());
		hover.setTarget(over ? 1f : 0f);
		float h = hover.update(1.5f * t.animationSpeed());
		if (h > 0.01f) {
			RenderUtil.roundedRect(g, x - 3, y, x + width + 3, y + height(), 3, ColorUtil.withAlpha(0xFFFFFF, Math.round(10 * h)));
		}
		draw(g, mx, my, t);
		if (!setting.isDefault()) {
			int rx = resetX();
			boolean ro = RenderUtil.hovered(mx, my, rx - 1, y + 3, 9, 10);
			RenderUtil.text(g, "\u21BA", rx, y + 4, ro ? t.accent() : ColorUtil.withAlpha(t.textDim(), 160), false);
		}
	}

	/** x of the small reset icon, just right of the label. */
	protected int resetX() {
		return x + RenderUtil.width(setting.getName()) + 4;
	}

	protected abstract void draw(GuiGraphics g, int mx, int my, ThemeManager t);

	public final boolean click(double mx, double my, int button) {
		if (!setting.isDefault() && RenderUtil.hovered(mx, my, resetX() - 1, y + 3, 9, 10)) {
			setting.reset();
			return true;
		}
		if (!RenderUtil.hovered(mx, my, x, y, width, height())) {
			return false;
		}
		return onClick(mx, my, button);
	}

	protected abstract boolean onClick(double mx, double my, int button);

	public void drag(double mx, double my) {
	}

	public void release() {
	}

	public boolean key(int key, boolean ctrl) {
		return false;
	}

	public boolean character(String s) {
		return false;
	}

	/** True while the component captures keyboard input (text, keybind listening). */
	public boolean capturesKeyboard() {
		return false;
	}

	public void unfocus() {
	}

	protected static ThemeManager theme() {
		return FishClient.get().theme();
	}

	protected void label(GuiGraphics g, ThemeManager t) {
		RenderUtil.text(g, setting.getName(), x, y + 4, t.text(), false);
	}
}
