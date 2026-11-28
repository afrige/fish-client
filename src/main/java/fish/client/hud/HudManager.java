package fish.client.hud;

import fish.client.core.Category;
import fish.client.core.FishClient;
import fish.client.core.Module;
import fish.client.core.ModuleManager;
import fish.client.event.Events;
import fish.client.hud.editor.HudEditorScreen;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class HudManager {
	private final ModuleManager modules;
	private List<HudModule> cache;

	public HudManager(ModuleManager modules) {
		this.modules = modules;
	}

	public List<HudModule> elements() {
		if (cache == null) {
			List<HudModule> list = new ArrayList<>();
			for (Module m : modules.inCategory(Category.HUD)) {
				if (m instanceof HudModule h) {
					list.add(h);
				}
			}
			cache = List.copyOf(list);
		}
		return cache;
	}

	public void render(GuiGraphics g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		float partial = delta.getGameTimeDeltaPartialTick(false);
		boolean editor = mc.screen instanceof HudEditorScreen;
		if (!editor && !mc.options.hideGui) {
			renderElements(g, partial, false);
		}
		Events.HudRender e = Events.HudRender.INSTANCE;
		if (FishClient.get().events().hasListeners(Events.HudRender.class)) {
			e.graphics = g;
			e.partialTick = partial;
			FishClient.get().events().post(e);
			e.graphics = null;
		}
		FishClient.get().notifications().render(g);
	}

	public void renderElements(GuiGraphics g, float partial, boolean editor) {
		int sw = g.guiWidth();
		int sh = g.guiHeight();
		for (HudModule h : elements()) {
			if (!h.isEnabled() || (!editor && !h.shouldRender())) {
				continue;
			}
			renderOne(g, h, sw, sh, partial, editor);
		}
	}

	public void renderOne(GuiGraphics g, HudModule h, int sw, int sh, float partial, boolean editor) {
		float s = h.scale.floatValue();
		g.pose().pushMatrix();
		g.pose().translate(h.x(sw), h.y(sh));
		g.pose().scale(s, s);
		try {
			h.draw(g, partial, editor);
		} catch (RuntimeException ex) {
			FishClient.LOGGER.error("HUD element {} failed to render; disabling", h.getName(), ex);
			h.setEnabled(false, false);
		} finally {
			g.pose().popMatrix();
		}
	}

	public void resetPositions() {
		for (HudModule h : elements()) {
			h.resetPosition();
		}
		fish.client.settings.SettingManager.markDirty();
	}
}
