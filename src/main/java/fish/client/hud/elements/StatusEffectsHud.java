package fish.client.hud.elements;

import fish.client.gui.render.RenderUtil;
import fish.client.hud.HudAnchor;
import fish.client.hud.HudModule;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.effect.MobEffectInstance;

public final class StatusEffectsHud extends HudModule {
	private final List<MobEffectInstance> effects = new ArrayList<>();

	public StatusEffectsHud() {
		super("Status Effects", "Active potion effects with remaining time", false, HudAnchor.MIDDLE_RIGHT, 4, 0);
	}

	private List<MobEffectInstance> collect() {
		effects.clear();
		if (mc.player != null) {
			effects.addAll(mc.player.getActiveEffects());
		}
		return effects;
	}

	private static String label(MobEffectInstance e) {
		String name = e.getEffect().value().getDisplayName().getString();
		if (e.getAmplifier() > 0) {
			name += " " + (e.getAmplifier() + 1);
		}
		if (e.isInfiniteDuration()) {
			return name + " \u221E";
		}
		int s = e.getDuration() / 20;
		return name + " " + s / 60 + ":" + String.format("%02d", s % 60);
	}

	@Override
	public int width() {
		int w = 80;
		for (MobEffectInstance e : collect()) {
			w = Math.max(w, RenderUtil.width(label(e)) + 22);
		}
		return w;
	}

	@Override
	public int height() {
		return Math.max(14, collect().size() * 14 + 2);
	}

	@Override
	public void draw(GuiGraphics g, float partialTick, boolean editor) {
		List<MobEffectInstance> list = collect();
		panel(g, width(), height());
		if (list.isEmpty()) {
			if (editor) {
				text(g, "No effects", 4, 3, textColor.argb());
			}
			return;
		}
		int y = 1;
		for (MobEffectInstance e : List.copyOf(list)) {
			g.blitSprite(RenderPipelines.GUI_TEXTURED, Gui.getMobEffectSprite(e.getEffect()), 2, y, 12, 12);
			boolean ending = !e.isInfiniteDuration() && e.getDuration() < 200;
			text(g, label(e), 18, y + 2, ending ? 0xFFFFB020 : textColor.argb());
			y += 14;
		}
	}
}
