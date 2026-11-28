package fish.client.gui.screens;

import fish.client.core.Category;
import fish.client.core.FishClient;
import fish.client.core.Module;
import fish.client.gui.components.Button;
import fish.client.gui.components.ModuleCard;
import fish.client.gui.components.TextField;
import fish.client.gui.render.Logo;
import fish.client.gui.render.RenderUtil;
import fish.client.gui.theme.ThemeManager;
import fish.client.hud.editor.HudEditorScreen;
import fish.client.utils.Animation;
import fish.client.utils.ColorUtil;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;

public class ClickGuiScreen extends FishScreen {
	private static final int W = 620;
	private static final int H = 390;
	private static final int SIDEBAR = 148;
	private static Category lastCategory = Category.RENDER;

	private final Map<Module, ModuleCard> cards = new IdentityHashMap<>();
	private final Animation categoryIndicator = new Animation(0f);
	private final Animation scrollAnim = new Animation(0f);
	private final TextField search = new TextField("Search modules...", 48);
	private final List<Button> footer = new ArrayList<>();
	private Category category = lastCategory;
	private float scroll;
	private int px, py;
	private ModuleCard dragging;

	public ClickGuiScreen(Screen parent) {
		super("Fish Client", parent);
		for (Module m : FishClient.get().modules().all()) cards.put(m, new ModuleCard(m));
		categoryIndicator.snap(category.ordinal());
		footer.add(new Button("HUD Editor", () -> minecraft.setScreen(new HudEditorScreen(this))));
		footer.add(new Button("Fish Boost", () -> minecraft.setScreen(new FishBoostScreen(this))).primary());
		footer.add(new Button("Profiles", () -> minecraft.setScreen(new ProfilesScreen(this))));
	}

	@Override protected int contentWidth() { return W; }
	@Override protected int contentHeight() { return H; }

	@Override
	protected void layout() {
		px = (vw - W) / 2;
		py = (vh - H) / 2;
		search.x = px + W - 206;
		search.y = py + 18;
		search.w = 190;
		int by = py + H - 3 * 24 - 14;
		for (Button b : footer) { b.at(px + 12, by, SIDEBAR - 24, 20); by += 24; }
	}

	private List<ModuleCard> visibleCards() {
		List<ModuleCard> out = new ArrayList<>();
		List<Module> mods = search.text.isBlank() ? FishClient.get().modules().inCategory(category) : FishClient.get().modules().search(search.text);
		for (Module m : mods) { ModuleCard c = cards.get(m); if (c != null) out.add(c); }
		return out;
	}

	@Override
	protected void renderContent(GuiGraphics g, int mx, int my, float delta, float a) {
		ThemeManager t = theme();
		int r = Math.max(10, t.radius() + 2);
		int bg = ColorUtil.multiplyAlpha(ColorUtil.lerp(t.background(), 0xFF030913, 0.35f), a);
		int side = ColorUtil.multiplyAlpha(ColorUtil.lerp(t.panel(), 0xFF081625, 0.55f), a);
		RenderUtil.shadow(g, px, py + 4, px + W, py + H + 4, r, 18, ColorUtil.multiplyAlpha(0xC8000000, a));
		RenderUtil.roundedRect(g, px - 1, py - 1, px + W + 1, py + H + 1, r + 1, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(t.accent(), 45), a));
		RenderUtil.roundedRect(g, px, py, px + W, py + H, r, bg);
		RenderUtil.roundedRect(g, px, py, px + SIDEBAR, py + H, r, side);
		g.fill(px + SIDEBAR - r, py, px + SIDEBAR, py + H, side);
		RenderUtil.horizontalGradient(g, px + r, py, px + W - r, py + 2, t.accent(), t.accent2());
		// subtle top glow
		RenderUtil.roundedRect(g, px + SIDEBAR + 8, py + 8, px + W - 8, py + 52, 10, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(t.accent(), 10), a));
		g.fill(px + SIDEBAR, py + 56, px + W, py + 57, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(t.accent(), 30), a));

		// Brand
		RenderUtil.roundedRect(g, px + 10, py + 10, px + SIDEBAR - 10, py + 44, 10, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(t.accent(), 16), a));
		Logo.icon(g, px + 16, py + 15, 22, a);
		Logo.wordmark(g, "FISH", px + 42, py + 15, 1.15f, a, true);
		RenderUtil.text(g, "CLIENT " + FishClient.DISPLAY_VERSION, px + 42, py + 28, ColorUtil.multiplyAlpha(t.textDim(), a), false);

		// Categories
		int cy = py + 60;
		categoryIndicator.setTarget(category.ordinal());
		float ind = categoryIndicator.update(1.8f * t.animationSpeed());
		if (search.text.isBlank()) {
			int iy = Math.round(cy + ind * 26);
			RenderUtil.roundedRect(g, px + 10, iy, px + SIDEBAR - 10, iy + 24, 8, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(t.accent(), 60), a));
			g.fill(px + 10, iy + 6, px + 12, iy + 18, ColorUtil.multiplyAlpha(t.accent(), a));
		}
		for (Category c : Category.values()) {
			boolean sel = c == category && search.text.isBlank();
			boolean over = RenderUtil.hovered(mx, my, px + 10, cy, SIDEBAR - 20, 24);
			int col = sel ? 0xFF07131E : over ? t.text() : t.textDim();
			RenderUtil.text(g, c.icon, px + 18, cy + 8, sel ? 0xFF07131E : (over ? t.accent() : t.textDim()), false);
			RenderUtil.text(g, c.displayName, px + 34, cy + 8, col, false);
			int count = countEnabled(c);
			if (count > 0) {
				String n = String.valueOf(count);
				int nw = RenderUtil.width(n);
				int bx1 = px + SIDEBAR - 18 - nw, bx2 = px + SIDEBAR - 12;
				RenderUtil.roundedRect(g, bx1, cy + 5, bx2, cy + 19, 6, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(sel ? 0xFF07131E : t.accent(), sel ? 50 : 30), a));
				RenderUtil.text(g, n, px + SIDEBAR - 15 - nw, cy + 8, ColorUtil.multiplyAlpha(sel ? 0xFF07131E : t.accent(), a), false);
			}
			cy += 26;
		}

		for (Button b : footer) b.render(g, mx, my, a);

		// Main header
		String title = search.text.isBlank() ? category.displayName : "Search";
		RenderUtil.scaledText(g, title, px + SIDEBAR + 18, py + 16, 1.7f, ColorUtil.multiplyAlpha(t.text(), a), false);
		String sub = search.text.isBlank() ? countEnabled(category) + " enabled  •  " + FishClient.get().modules().inCategory(category).size() + " modules" : visibleCards().size() + " results found";
		RenderUtil.text(g, sub, px + SIDEBAR + 18, py + 36, ColorUtil.multiplyAlpha(t.textDim(), a), false);
		search.render(g, mx, my);

		// List
		int top = py + 62;
		int bottom = py + H - 14;
		int left = px + SIDEBAR + 14;
		int listW = W - SIDEBAR - 28;
		List<ModuleCard> list = visibleCards();
		int total = 0;
		for (ModuleCard c : list) total += c.height() + 6;
		float maxScroll = Math.max(0, total - (bottom - top));
		scroll = Math.max(0, Math.min(maxScroll, scroll));
		scrollAnim.setTarget(scroll);
		float sc = scrollAnim.update(2.2f * t.animationSpeed());
		g.enableScissor(left - 2, top, left + listW + 2, bottom);
		int y = Math.round(top - sc);
		for (ModuleCard c : list) { c.render(g, left, y, listW - 10, mx, my, t, top, bottom); y += c.height() + 6; }
		if (list.isEmpty()) {
			RenderUtil.centeredText(g, search.text.isBlank() ? "No modules in this category" : "No modules match your search", left + listW / 2f, top + 40, ColorUtil.multiplyAlpha(t.textDim(), a), false);
		}
		g.disableScissor();

		if (maxScroll > 0) {
			int trackH = bottom - top;
			int thumbH = Math.max(28, Math.round(trackH * (trackH / (float) Math.max(1, total))));
			int thumbY = top + Math.round((trackH - thumbH) * (sc / maxScroll));
			RenderUtil.roundedRect(g, left + listW - 4, top, left + listW - 1, bottom, 1, ColorUtil.multiplyAlpha(0x18FFFFFF, a));
			RenderUtil.roundedRect(g, left + listW - 4, thumbY, left + listW - 1, thumbY + thumbH, 1, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(t.accent(), 180), a));
		}

		String hint = "LMB toggle  •  RMB settings  •  Ctrl+F search  •  RShift close";
		RenderUtil.centeredText(g, hint, px + W / 2f, py + H + 8, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(t.textDim(), 180), a), false);
	}

	private int countEnabled(Category c) {
		int n = 0;
		for (Module m : FishClient.get().modules().inCategory(c)) if (m.isEnabled() && !m.isSettingsOnly()) n++;
		return n;
	}

	@Override
	protected boolean clicked(double mx, double my, int button, boolean dbl) {
		if (search.click(mx, my)) return true;
		int cy = py + 60;
		for (Category c : Category.values()) {
			if (RenderUtil.hovered(mx, my, px + 10, cy, SIDEBAR - 20, 24)) { category = c; lastCategory = c; search.text = ""; scroll = 0; return true; }
			cy += 26;
		}
		for (Button b : footer) if (b.click(mx, my)) return true;
		if (my >= py + 62 && my < py + H - 14) {
			for (ModuleCard c : visibleCards()) if (c.click(mx, my, button)) { dragging = c; return true; }
		}
		return false;
	}

	@Override protected boolean dragged(double mx, double my, int button) { if (dragging != null) { dragging.drag(mx, my); return true; } return false; }
	@Override protected boolean released(double mx, double my, int button) { if (dragging != null) { dragging.release(); dragging = null; } return false; }
	@Override protected boolean scrolled(double mx, double my, double amount) { scroll -= (float) amount * 28; return true; }

	@Override
	protected boolean keyDown(int key, KeyEvent e) {
		for (ModuleCard c : cards.values()) if (c.capturesKeyboard()) return c.key(key, e.hasControlDown());
		if (search.focused) return search.key(key, e.hasControlDown());
		if (FishClient.get().keybinds().isClickGuiKey(key)) { onClose(); return true; }
		if (key == GLFW.GLFW_KEY_F && e.hasControlDown()) { search.focused = true; return true; }
		return false;
	}

	@Override
	protected boolean typed(String s) {
		for (ModuleCard c : cards.values()) if (c.capturesKeyboard()) return c.character(s);
		if (search.focused) { scroll = 0; return search.character(s); }
		return false;
	}

	@Override
	public void removed() { for (ModuleCard c : cards.values()) c.unfocus(); FishClient.get().config().saveAll(); }
}
