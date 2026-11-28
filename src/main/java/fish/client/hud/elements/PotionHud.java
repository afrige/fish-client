package fish.client.hud.elements;

import fish.client.hud.HudAnchor;
import fish.client.hud.HudModule;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;
import java.util.ArrayList;
import java.util.List;

public final class PotionHud extends HudModule {
	public PotionHud() {
		super("Potions", "Shows active potion effects", false, HudAnchor.TOP_RIGHT, 4, 110);
	}

	private List<String> lines() {
		List<String> out = new ArrayList<>();
		if (mc.player == null) { out.add("No effects"); return out; }
		for (MobEffectInstance e : mc.player.getActiveEffects()) {
			String name = e.getEffect().value().getDisplayName().getString();
			int sec = e.getDuration() / 20;
			out.add(name + " " + (e.getAmplifier() + 1) + " - " + sec + "s");
			if (out.size() >= 5) break;
		}
		if (out.isEmpty()) out.add("No effects");
		return out;
	}

	@Override public int width() { int w=50; for(String l:lines()) w=Math.max(w, fish.client.gui.render.RenderUtil.width(l)+8); return w; }
	@Override public int height() { return Math.max(14, lines().size()*10+4); }
	@Override public void draw(GuiGraphics g, float partialTick, boolean editor) {
		List<String> ls = lines();
		panel(g, width(), height());
		for (int i=0;i<ls.size();i++) text(g, ls.get(i), 4, 3+i*10, i==0 ? accent() : textColor.argb());
	}
}
