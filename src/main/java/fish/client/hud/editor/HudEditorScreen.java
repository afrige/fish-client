package fish.client.hud.editor;

import fish.client.core.FishClient;
import fish.client.gui.components.Button;
import fish.client.gui.render.RenderUtil;
import fish.client.gui.theme.ThemeManager;
import fish.client.hud.HudManager;
import fish.client.hud.HudModule;
import fish.client.utils.ColorUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * Drag HUD elements to move them (snapping to edges and center), scroll to resize,
 * right-click to hide. The element list toggles visibility of every element.
 */
public final class HudEditorScreen extends Screen {
	private static final int SNAP = 4;
	private final Screen parent;
	private final List<Button> buttons = new ArrayList<>();
	private HudModule dragging;
	private HudModule selected;
	private double grabX;
	private double grabY;
	private boolean showList;
	private boolean snapX;
	private boolean snapY;

	public HudEditorScreen(Screen parent) {
		super(Component.literal("HUD Editor"));
		this.parent = parent;
	}

	private HudManager hud() {
		return FishClient.get().hud();
	}

	@Override
	protected void init() {
		buttons.clear();
		int cx = width / 2;
		int cy = height / 2;
		buttons.add(new Button("Elements", () -> showList = !showList).at(cx - 112, cy - 8, 70, 16));
		buttons.add(new Button("Reset", () -> hud().resetPositions()).at(cx - 38, cy - 8, 60, 16));
		buttons.add(new Button("Done", this::onClose).primary().at(cx + 26, cy - 8, 86, 16));
	}

	@Override
	public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
		g.fill(0, 0, width, height, 0x50000814);
		int grid = 0x10FFFFFF;
		for (int x = 0; x < width; x += 20) {
			g.fill(x, 0, x + 1, height, grid);
		}
		for (int y = 0; y < height; y += 20) {
			g.fill(0, y, width, y + 1, grid);
		}
	}

	@Override
	public void render(GuiGraphics g, int mx, int my, float delta) {
		ThemeManager t = FishClient.get().theme();
		if (dragging != null) {
			if (snapX) {
				g.fill(width / 2, 0, width / 2 + 1, height, ColorUtil.withAlpha(t.accent(), 160));
			}
			if (snapY) {
				g.fill(0, height / 2, width, height / 2 + 1, ColorUtil.withAlpha(t.accent(), 160));
			}
		}
		hud().renderElements(g, delta, true);
		HudModule hover = at(mx, my);
		for (HudModule h : hud().elements()) {
			if (!h.isEnabled()) {
				continue;
			}
			int x = Math.round(h.x(width));
			int y = Math.round(h.y(height));
			int w = Math.round(h.scaledWidth());
			int hh = Math.round(h.scaledHeight());
			boolean active = h == hover || h == dragging || h == selected;
			g.renderOutline(x - 1, y - 1, w + 2, hh + 2, active ? t.accent() : 0x60FFFFFF);
			if (active) {
				String label = h.getName() + "  " + Math.round(h.scale.get() * 100) + "%";
				int ly = y > 12 ? y - 11 : y + hh + 3;
				RenderUtil.roundedRect(g, x - 1, ly - 1, x + RenderUtil.width(label) + 5, ly + 10, 2, 0xD0000000);
				RenderUtil.text(g, label, x + 2, ly + 1, t.accent(), false);
			}
		}
		int cx = width / 2;
		int cy = height / 2;
		RenderUtil.roundedRect(g, cx - 118, cy - 26, cx + 118, cy + 14, t.radius(), t.background());
		RenderUtil.centeredText(g, "HUD EDITOR", cx, cy - 20, t.accent(), false);
		for (Button b : buttons) {
			b.render(g, mx, my, 1f);
		}
		RenderUtil.centeredText(g, "Drag to move \u2022 Scroll to resize \u2022 Right-click to hide \u2022 R resets selected", cx, cy - 40, 0xC0FFFFFF, true);
		if (showList) {
			renderList(g, mx, my, t);
		}
		FishClient.get().notifications().render(g);
	}

	private int listX() {
		return width / 2 - 100;
	}

	private int listY() {
		return height / 2 + 34;
	}

	private void renderList(GuiGraphics g, int mx, int my, ThemeManager t) {
		List<HudModule> all = hud().elements();
		int cols = 2;
		int rows = (all.size() + 1) / cols;
		int x = listX();
		int y = listY();
		RenderUtil.roundedRect(g, x - 6, y - 6, x + 206, y + rows * 14 + 4, t.radius(), t.background());
		for (int i = 0; i < all.size(); i++) {
			HudModule h = all.get(i);
			int ex = x + (i % cols) * 102;
			int ey = y + (i / cols) * 14;
			boolean over = RenderUtil.hovered(mx, my, ex, ey, 100, 13);
			RenderUtil.roundedRect(g, ex, ey, ex + 100, ey + 13, 3, over ? t.panelLight() : t.panel());
			RenderUtil.roundedRect(g, ex + 3, ey + 3, ex + 10, ey + 10, 2, h.isEnabled() ? t.accent() : 0xFF2A3A4E);
			RenderUtil.text(g, RenderUtil.trim(h.getName(), 84), ex + 14, ey + 3, h.isEnabled() ? t.text() : t.textDim(), false);
		}
	}

	private HudModule at(double mx, double my) {
		List<HudModule> all = hud().elements();
		for (int i = all.size() - 1; i >= 0; i--) {
			HudModule h = all.get(i);
			if (h.isEnabled() && RenderUtil.hovered(mx, my, h.x(width), h.y(height), h.scaledWidth(), h.scaledHeight())) {
				return h;
			}
		}
		return null;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
		double mx = e.x();
		double my = e.y();
		for (Button b : buttons) {
			if (b.click(mx, my)) {
				return true;
			}
		}
		if (showList) {
			List<HudModule> all = hud().elements();
			for (int i = 0; i < all.size(); i++) {
				int ex = listX() + (i % 2) * 102;
				int ey = listY() + (i / 2) * 14;
				if (RenderUtil.hovered(mx, my, ex, ey, 100, 13)) {
					all.get(i).toggle();
					return true;
				}
			}
		}
		HudModule h = at(mx, my);
		if (h != null) {
			if (e.button() == 1) {
				h.setEnabled(false);
				return true;
			}
			dragging = h;
			selected = h;
			grabX = mx - h.x(width);
			grabY = my - h.y(height);
			return true;
		}
		selected = null;
		return super.mouseClicked(e, dbl);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
		if (dragging == null) {
			return super.mouseDragged(e, dx, dy);
		}
		float w = dragging.scaledWidth();
		float h = dragging.scaledHeight();
		float nx = (float) (e.x() - grabX);
		float ny = (float) (e.y() - grabY);
		snapX = Math.abs(nx + w / 2 - width / 2f) < SNAP;
		snapY = Math.abs(ny + h / 2 - height / 2f) < SNAP;
		if (snapX) {
			nx = width / 2f - w / 2;
		}
		if (snapY) {
			ny = height / 2f - h / 2;
		}
		if (nx < SNAP) {
			nx = 2;
		} else if (nx + w > width - SNAP) {
			nx = width - w - 2;
		}
		if (ny < SNAP) {
			ny = 2;
		} else if (ny + h > height - SNAP) {
			ny = height - h - 2;
		}
		dragging.moveTo(nx, ny, width, height);
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent e) {
		dragging = null;
		snapX = false;
		snapY = false;
		return super.mouseReleased(e);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double h, double v) {
		HudModule m = at(mx, my);
		if (m != null) {
			float x = m.x(width);
			float y = m.y(height);
			m.scale.set(m.scale.get() + Math.signum(v) * 0.05);
			m.moveTo(x, y, width, height);
			return true;
		}
		return false;
	}

	@Override
	public boolean keyPressed(KeyEvent e) {
		if (selected != null && e.key() == GLFW.GLFW_KEY_R) {
			selected.resetPosition();
			selected.scale.reset();
			return true;
		}
		return super.keyPressed(e);
	}

	@Override
	public void onClose() {
		FishClient.get().config().saveAll();
		minecraft.setScreen(parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
