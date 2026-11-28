package fish.client.hud.elements;

import fish.client.core.FishClient;
import fish.client.core.Module;
import fish.client.gui.render.RenderUtil;
import fish.client.hud.HudAnchor;
import fish.client.hud.HudModule;
import fish.client.settings.BooleanSetting;
import fish.client.settings.ModeSetting;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

/** List of enabled modules. */
public final class ArrayListHud extends HudModule {
	public final ModeSetting sort = add(new ModeSetting("Sort", "Ordering", "Length", "Length", "Alphabetical"));
	public final BooleanSetting includeHud = add(new BooleanSetting("Include HUD", "List enabled HUD elements too", false));
	public final BooleanSetting rainbow = add(new BooleanSetting("Gradient", "Theme gradient text", true));
	private final List<String> lines = new ArrayList<>();

	public ArrayListHud() {
		super("Active Modules", "Shows enabled modules", true, HudAnchor.BOTTOM_LEFT, 4, 4);
	}

	private List<String> collect() {
		lines.clear();
		for (Module m : FishClient.get().modules().all()) {
			if (!m.isEnabled() || m.isHidden() || m.isSettingsOnly() || (!includeHud.on() && m instanceof HudModule)) {
				continue;
			}
			String s = m.getSuffix();
			lines.add(s == null ? m.getName() : m.getName() + " \u00A77" + s);
		}
		lines.sort(sort.is("Length") ? Comparator.comparingInt(RenderUtil::width).reversed() : Comparator.naturalOrder());
		return lines;
	}

	@Override
	public int width() {
		int w = 60;
		for (String s : collect()) {
			w = Math.max(w, RenderUtil.width(s) + 8);
		}
		return w;
	}

	@Override
	public int height() {
		return Math.max(12, collect().size() * 11 + 2);
	}

	@Override
	public void draw(GuiGraphics g, float partialTick, boolean editor) {
		List<String> list = collect();
		if (list.isEmpty() && editor) {
			text(g, "Active Modules", 2, 2, textColor.argb());
			return;
		}
		int y = 1;
		for (int i = 0; i < list.size(); i++) {
			String s = list.get(i);
			int w = RenderUtil.width(s) + 6;
			if (background.on()) {
				g.fill(0, y - 1, w, y + 10, fish.client.utils.ColorUtil.multiplyAlpha(0xFF000000, backgroundOpacity.floatValue()));
				g.fill(0, y - 1, 1, y + 10, accent());
			}
			int col = rainbow.on() ? FishClient.get().theme().accentGradient((float) i / Math.max(1, list.size() - 1)) : textColor.argb();
			text(g, s, 3, y, col);
			y += 11;
		}
	}
}
