package fish.client.gui.screens;

import fish.client.config.ProfileManager;
import fish.client.core.FishClient;
import fish.client.gui.components.Button;
import fish.client.gui.components.TextField;
import fish.client.gui.render.RenderUtil;
import fish.client.gui.theme.ThemeManager;
import fish.client.utils.ColorUtil;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.util.Util;

/** Profile management: save/load/delete, export/import, reset to defaults. */
public final class ProfilesScreen extends FishScreen {
	private static final int W = 420;
	private static final int H = 300;
	private int px;
	private int py;
	private final TextField name = new TextField("Profile name", 32);
	private final Button save = new Button("Save as profile", this::save).primary();
	private final Button export = new Button("Export current", this::export);
	private final Button openFolder = new Button("Open folder", () -> Util.getPlatform().openPath(FishClient.get().config().dir()));
	private final Button reset = new Button("Reset everything", this::reset);
	private final Button back = new Button("Back", this::onClose);
	private List<String> profiles = List.of();
	private List<String> exports = List.of();
	private boolean confirmReset;
	private String status = "";

	public ProfilesScreen(Screen parent) {
		super("Profiles", parent);
	}

	private ProfileManager pm() {
		return FishClient.get().profiles();
	}

	@Override
	protected void layout() {
		px = (vw - W) / 2;
		py = (vh - H) / 2;
		name.x = px + 14;
		name.y = py + 34;
		name.w = 250;
		save.at(px + 272, py + 34, 134, 16);
		export.at(px + 14, py + H - 24, 96, 16);
		openFolder.at(px + 114, py + H - 24, 86, 16);
		reset.at(px + 204, py + H - 24, 120, 16);
		back.at(px + W - 64, py + H - 24, 50, 16);
		refresh();
	}

	private void refresh() {
		profiles = pm().list();
		exports = pm().exports();
	}

	@Override
	protected void renderContent(GuiGraphics g, int mx, int my, float delta, float a) {
		ThemeManager t = theme();
		RenderUtil.shadow(g, px, py, px + W, py + H, t.radius(), 8, ColorUtil.multiplyAlpha(0xC0000000, a));
		RenderUtil.roundedRect(g, px, py, px + W, py + H, t.radius(), ColorUtil.multiplyAlpha(t.background(), a));
		RenderUtil.horizontalGradient(g, px + t.radius(), py, px + W - t.radius(), py + 2, t.accent(), t.accent2());
		RenderUtil.scaledText(g, "Profiles", px + 14, py + 12, 1.4f, t.text(), false);
		String active = "Active: " + pm().active();
		RenderUtil.text(g, active, px + W - 14 - RenderUtil.width(active), py + 15, t.accent(), false);
		name.render(g, mx, my);
		save.render(g, mx, my, a);
		int y = py + 58;
		RenderUtil.text(g, "Saved profiles", px + 14, y, t.textDim(), false);
		RenderUtil.text(g, "Exports (config/fishclient/exports)", px + 214, y, t.textDim(), false);
		y += 12;
		rows(g, mx, my, t, profiles, px + 14, y, true);
		rows(g, mx, my, t, exports, px + 214, y, false);
		export.render(g, mx, my, a);
		openFolder.render(g, mx, my, a);
		reset.label = confirmReset ? "Click again to confirm" : "Reset everything";
		reset.render(g, mx, my, a);
		back.render(g, mx, my, a);
		if (!status.isEmpty()) {
			RenderUtil.text(g, RenderUtil.trim(status, W - 28), px + 14, py + H - 38, t.accent(), false);
		}
	}

	private void rows(GuiGraphics g, int mx, int my, ThemeManager t, List<String> items, int x, int y, boolean profile) {
		if (items.isEmpty()) {
			RenderUtil.text(g, profile ? "No profiles yet" : "No exports yet", x + 4, y + 4, t.textDim(), false);
		}
		for (int i = 0; i < items.size() && i < 14; i++) {
			int ry = y + i * 15;
			boolean over = RenderUtil.hovered(mx, my, x, ry, 192, 14);
			RenderUtil.roundedRect(g, x, ry, x + 192, ry + 14, 3, over ? t.panelLight() : t.panel());
			RenderUtil.text(g, RenderUtil.trim(items.get(i), profile ? 110 : 140), x + 4, ry + 3, t.text(), false);
			if (profile) {
				RenderUtil.text(g, "Load", x + 130, ry + 3, t.accent(), false);
				RenderUtil.text(g, "\u2716", x + 180, ry + 3, 0xFFFF4D5E, false);
			} else {
				RenderUtil.text(g, "Import", x + 156, ry + 3, t.accent(), false);
			}
		}
	}

	private void save() {
		status = pm().save(name.text) ? "Saved profile '" + pm().active() + "'" : "Enter a valid name (letters, digits, - and _)";
		refresh();
	}

	private void export() {
		Path p = pm().export();
		status = p != null ? "Exported to " + p.getFileName() : "Export failed (see log)";
		refresh();
	}

	private void reset() {
		if (!confirmReset) {
			confirmReset = true;
			return;
		}
		confirmReset = false;
		FishClient.get().resetAll();
		status = "All modules, HUD, keybinds and theme restored to defaults";
	}

	@Override
	protected boolean clicked(double mx, double my, int button, boolean dbl) {
		name.click(mx, my);
		if (save.click(mx, my) || export.click(mx, my) || openFolder.click(mx, my) || back.click(mx, my)) {
			return true;
		}
		if (reset.click(mx, my)) {
			return true;
		}
		confirmReset = false;
		int y = py + 70;
		for (int i = 0; i < profiles.size() && i < 14; i++) {
			int ry = y + i * 15;
			if (RenderUtil.hovered(mx, my, px + 14 + 175, ry, 17, 14)) {
				pm().delete(profiles.get(i));
				status = "Deleted '" + profiles.get(i) + "'";
				refresh();
				return true;
			}
			if (RenderUtil.hovered(mx, my, px + 14, ry, 175, 14)) {
				status = pm().load(profiles.get(i)) ? "Loaded '" + profiles.get(i) + "'" : "Could not load profile (invalid file)";
				return true;
			}
		}
		for (int i = 0; i < exports.size() && i < 14; i++) {
			if (RenderUtil.hovered(mx, my, px + 214, y + i * 15, 192, 14)) {
				status = pm().importExport(exports.get(i)) ? "Imported " + exports.get(i) : "Import failed (invalid file)";
				return true;
			}
		}
		return false;
	}

	@Override
	protected boolean keyDown(int key, KeyEvent e) {
		return name.key(key, e.hasControlDown());
	}

	@Override
	protected boolean typed(String s) {
		return name.character(s);
	}
}
