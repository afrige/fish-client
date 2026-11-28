package fish.client.notifications;

import fish.client.core.FishClient;
import fish.client.core.Module;
import fish.client.gui.render.RenderUtil;
import fish.client.gui.theme.ThemeManager;
import fish.client.utils.ColorUtil;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

/** Queue of toast notifications rendered on top of the HUD and Fish Client screens. */
public final class NotificationManager {
	private static final int MAX_VISIBLE = 5;
	private static final int WIDTH = 170;
	private static final int HEIGHT = 30;

	private final List<Notification> active = new ArrayList<>();
	private boolean enabled = true;
	private boolean moduleToggles = true;
	private long duration = 2500;
	private String position = "Bottom Right";

	public void configure(boolean enabled, boolean moduleToggles, long duration, String position) {
		this.enabled = enabled;
		this.moduleToggles = moduleToggles;
		this.duration = duration;
		this.position = position;
	}

	public void push(String title, String message, Notification.Type type) {
		if (!enabled) {
			return;
		}
		synchronized (active) {
			active.add(new Notification(title, message, type, type == Notification.Type.ERROR || type == Notification.Type.WARNING ? duration * 2 : duration));
			while (active.size() > MAX_VISIBLE * 2) {
				active.remove(0);
			}
		}
	}

	public void info(String title, String message) {
		push(title, message, Notification.Type.INFO);
	}

	public void success(String title, String message) {
		push(title, message, Notification.Type.SUCCESS);
	}

	public void warning(String title, String message) {
		push(title, message, Notification.Type.WARNING);
	}

	public void error(String title, String message) {
		push(title, message, Notification.Type.ERROR);
	}

	public void moduleToggled(Module m) {
		if (moduleToggles) {
			push(m.getName(), m.isEnabled() ? "Enabled" : "Disabled", m.isEnabled() ? Notification.Type.MODULE_ON : Notification.Type.MODULE_OFF);
		}
	}

	public void render(GuiGraphics g) {
		if (active.isEmpty()) {
			return;
		}
		ThemeManager theme = FishClient.get().theme();
		int sw = g.guiWidth();
		int sh = g.guiHeight();
		boolean right = position.endsWith("Right");
		boolean bottom = position.startsWith("Bottom");
		synchronized (active) {
			int index = 0;
			Iterator<Notification> it = active.iterator();
			while (it.hasNext()) {
				Notification n = it.next();
				boolean leaving = n.expired();
				n.slide.setTarget(leaving ? 0f : 1f);
				float s = n.slide.update(1.2f * theme.animationSpeed());
				if (leaving && s <= 0.01f) {
					it.remove();
					continue;
				}
				if (index >= MAX_VISIBLE) {
					continue;
				}
				if (n.y.get() < 0) {
					n.y.snap(index);
				}
				n.y.setTarget(index);
				float slot = n.y.update(1.2f);
				int x = right ? Math.round(sw - (WIDTH + 6) * s) : Math.round(-WIDTH + (WIDTH + 6) * s);
				int y = bottom ? Math.round(sh - 6 - HEIGHT - slot * (HEIGHT + 4)) : Math.round(6 + slot * (HEIGHT + 4));
				draw(g, n, x, y, s, theme);
				index++;
			}
		}
	}

	private void draw(GuiGraphics g, Notification n, int x, int y, float alpha, ThemeManager theme) {
		int r = theme.radius();
		RenderUtil.shadow(g, x, y, x + WIDTH, y + HEIGHT, r, 4, ColorUtil.multiplyAlpha(0x90000000, alpha));
		RenderUtil.roundedRect(g, x, y, x + WIDTH, y + HEIGHT, r, ColorUtil.multiplyAlpha(theme.panel(), alpha));
		RenderUtil.roundedRect(g, x + 4, y + 7, x + 20, y + 23, 8, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(n.type.color, 60), alpha));
		RenderUtil.centeredText(g, n.type.icon, x + 12, y + 11, ColorUtil.multiplyAlpha(n.type.color, alpha), false);
		RenderUtil.text(g, RenderUtil.trim(n.title, WIDTH - 32), x + 26, y + 5, ColorUtil.multiplyAlpha(theme.text(), alpha), false);
		RenderUtil.text(g, RenderUtil.trim(n.message, WIDTH - 32), x + 26, y + 17, ColorUtil.multiplyAlpha(theme.textDim(), alpha), false);
		float progress = 1f - Math.min(1f, n.age() / (float) n.durationMs);
		g.fill(x + r, y + HEIGHT - 2, x + r + Math.round((WIDTH - 2 * r) * progress), y + HEIGHT - 1, ColorUtil.multiplyAlpha(n.type.color, alpha));
	}
}
