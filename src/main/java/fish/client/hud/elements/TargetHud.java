package fish.client.hud.elements;

import fish.client.core.FishClient;
import fish.client.gui.render.RenderUtil;
import fish.client.hud.HudAnchor;
import fish.client.hud.HudModule;
import fish.client.settings.NumberSetting;
import fish.client.utils.Animation;
import fish.client.utils.ColorUtil;
import fish.client.utils.TargetTracker;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;

/** Information about the entity you last attacked or are looking at. */
public final class TargetHud extends HudModule {
	public final NumberSetting timeout = add(new NumberSetting("Timeout", "Seconds to keep showing after losing the target", 3, 0.5, 10, 0.5, "s"));
	private final Animation health = new Animation(1f);
	private LivingEntity last;

	public TargetHud() {
		super("Target HUD", "Shows health, distance and armor of your current target", true, HudAnchor.CENTER, 60, 30);
	}

	@Override
	public boolean shouldRender() {
		return TargetTracker.get(Math.round(timeout.get() * 1000)) != null;
	}

	@Override
	public int width() {
		return 130;
	}

	@Override
	public int height() {
		return 40;
	}

	@Override
	public void draw(GuiGraphics g, float partialTick, boolean editor) {
		LivingEntity t = TargetTracker.get(Math.round(timeout.get() * 1000));
		if (t == null && editor) {
			t = mc.player;
		}
		panel(g, width(), height());
		if (t == null) {
			return;
		}
		if (t != last) {
			health.snap(t.getHealth() / t.getMaxHealth());
			last = t;
		}
		if (t instanceof AbstractClientPlayer p) {
			PlayerFaceRenderer.draw(g, p.getSkin(), 4, 4, 32);
		} else {
			RenderUtil.roundedRect(g, 4, 4, 36, 36, 4, ColorUtil.withAlpha(accent(), 60));
			RenderUtil.centeredText(g, t.getName().getString().substring(0, 1), 20, 16, textColor.argb(), true);
		}
		text(g, RenderUtil.trim(t.getName().getString(), 88), 40, 4, textColor.argb());
		float max = t.getMaxHealth();
		float hp = t.getHealth() + t.getAbsorptionAmount();
		health.setTarget(Math.min(1f, t.getHealth() / max));
		float h = health.update(1.2f);
		RenderUtil.roundedRect(g, 40, 15, 126, 20, 2, 0xFF1A2433);
		RenderUtil.roundedRect(g, 40, 15, 40 + Math.max(2, Math.round(86 * h)), 20, 2, ColorUtil.health(h));
		double dist = mc.player == null ? 0 : mc.player.distanceTo(t);
		String info = String.format(Locale.ROOT, "%.1f \u2764  %.1fm  %d armor", hp / 2f, dist, t.getArmorValue());
		RenderUtil.scaledText(g, info, 40, 25, 0.85f, FishClient.get().theme().textDim(), false);
	}
}
