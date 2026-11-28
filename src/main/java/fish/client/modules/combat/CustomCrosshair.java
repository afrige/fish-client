package fish.client.modules.combat;

import fish.client.core.Category;
import fish.client.core.FishClient;
import fish.client.core.Module;
import fish.client.settings.BooleanSetting;
import fish.client.settings.ColorSetting;
import fish.client.settings.ModeSetting;
import fish.client.settings.NumberSetting;
import fish.client.gui.render.RenderUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;

/** Replaces the vanilla crosshair (GuiMixin). */
public final class CustomCrosshair extends Module {
	public static CustomCrosshair INSTANCE;
	public final ModeSetting style = add(new ModeSetting("Style", "Crosshair shape", "Cross", "Cross", "Dot", "Circle", "Cross + Dot", "T-Shape"));
	public final ColorSetting color = add(new ColorSetting("Color", "Crosshair color", 0xFFFFFFFF));
	public final ColorSetting targetColor = add(new ColorSetting("Target Color", "Color when aiming at an entity", 0xFFFF4D5E));
	public final BooleanSetting highlightTarget = add(new BooleanSetting("Highlight Target", "Change color when aiming at a living entity", true));
	public final NumberSetting size = add(new NumberSetting("Size", "Line length", 5, 1, 15, 1, "px"));
	public final NumberSetting gap = add(new NumberSetting("Gap", "Center gap", 2, 0, 10, 1, "px"));
	public final NumberSetting thickness = add(new NumberSetting("Thickness", "Line thickness", 1, 1, 4, 1, "px"));
	public final BooleanSetting outline = add(new BooleanSetting("Outline", "Dark outline for visibility", true));
	public final BooleanSetting cooldown = add(new BooleanSetting("Attack Cooldown", "Show attack cooldown bar under the crosshair", true));

	public CustomCrosshair() {
		super("Custom Crosshair", "Customizable crosshair", Category.COMBAT);
		INSTANCE = this;
	}

	public void draw(GuiGraphics g) {
		int cx = g.guiWidth() / 2;
		int cy = g.guiHeight() / 2;
		int c = highlightTarget.on() && mc.crosshairPickEntity instanceof LivingEntity ? targetColor.argb() : color.argb();
		int s = size.intValue();
		int gp = gap.intValue();
		int t = thickness.intValue();
		int lo = -(t / 2);
		int hi = lo + t;
		switch (style.get()) {
			case "Dot" -> rect(g, cx + lo, cy + lo, cx + hi, cy + hi, c);
			case "Circle" -> {
				if (outline.on()) {
					RenderUtil.circle(g, cx, cy, s + 1, 0xA0000000);
				}
				RenderUtil.circle(g, cx, cy, s, c);
				RenderUtil.circle(g, cx, cy, Math.max(0, s - t), 0);
			}
			default -> {
				boolean top = !style.is("T-Shape");
				if (top) {
					rect(g, cx + lo, cy - gp - s, cx + hi, cy - gp, c);
				}
				rect(g, cx + lo, cy + gp + (t % 2 == 1 ? 1 : 0), cx + hi, cy + gp + s + 1, c);
				rect(g, cx - gp - s, cy + lo, cx - gp, cy + hi, c);
				rect(g, cx + gp + 1, cy + lo, cx + gp + s + 1, cy + hi, c);
				if (style.is("Cross + Dot")) {
					rect(g, cx + lo, cy + lo, cx + hi, cy + hi, c);
				}
			}
		}
		if (cooldown.on() && mc.player != null) {
			float f = mc.player.getAttackStrengthScale(0f);
			if (f < 1f) {
				int w = 16;
				int y = cy + s + gp + 4;
				g.fill(cx - w / 2, y, cx + w / 2, y + 2, 0x80000000);
				g.fill(cx - w / 2, y, cx - w / 2 + Math.round(w * f), y + 2, FishClient.get().theme().accent());
			}
		}
	}

	private void rect(GuiGraphics g, int x1, int y1, int x2, int y2, int c) {
		if (outline.on()) {
			g.fill(x1 - 1, y1 - 1, x2 + 1, y2 + 1, 0xA0000000);
		}
		g.fill(x1, y1, x2, y2, c);
	}
}
