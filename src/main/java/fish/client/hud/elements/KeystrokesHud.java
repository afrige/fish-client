package fish.client.hud.elements;

import fish.client.core.FishClient;
import fish.client.gui.render.RenderUtil;
import fish.client.hud.HudAnchor;
import fish.client.hud.HudModule;
import fish.client.settings.BooleanSetting;
import fish.client.utils.Animation;
import fish.client.utils.ColorUtil;
import fish.client.utils.CpsTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;

public final class KeystrokesHud extends HudModule {
	private static final int K = 22;
	private static final int GAP = 2;
	public final BooleanSetting mouse = add(new BooleanSetting("Mouse Buttons", "Show LMB/RMB with CPS", true));
	public final BooleanSetting space = add(new BooleanSetting("Space Bar", "Show the jump key", true));
	private final Animation[] anims = {new Animation(0), new Animation(0), new Animation(0), new Animation(0), new Animation(0), new Animation(0), new Animation(0)};

	public KeystrokesHud() {
		super("Keystrokes", "Shows movement keys and mouse buttons as you press them", true, HudAnchor.BOTTOM_RIGHT, 4, 4);
		background.set(false);
	}

	@Override
	public int width() {
		return K * 3 + GAP * 2;
	}

	@Override
	public int height() {
		return K * 2 + GAP + (mouse.on() ? K + GAP : 0) + (space.on() ? 12 + GAP : 0);
	}

	@Override
	public void draw(GuiGraphics g, float partialTick, boolean editor) {
		var o = mc.options;
		key(g, 0, o.keyUp, K + GAP, 0, K, K, null);
		key(g, 1, o.keyLeft, 0, K + GAP, K, K, null);
		key(g, 2, o.keyDown, K + GAP, K + GAP, K, K, null);
		key(g, 3, o.keyRight, (K + GAP) * 2, K + GAP, K, K, null);
		int y = (K + GAP) * 2;
		if (mouse.on()) {
			int w = (width() - GAP) / 2;
			long now = System.currentTimeMillis();
			key(g, 4, o.keyAttack, 0, y, w, K, CpsTracker.LEFT.cps(now) + " CPS");
			key(g, 5, o.keyUse, w + GAP, y, w, K, CpsTracker.RIGHT.cps(now) + " CPS");
			y += K + GAP;
		}
		if (space.on()) {
			key(g, 6, o.keyJump, 0, y, width(), 12, null);
		}
	}

	private void key(GuiGraphics g, int i, KeyMapping km, int x, int y, int w, int h, String sub) {
		anims[i].setTarget(km.isDown() ? 1f : 0f);
		float p = anims[i].update(2.5f);
		int bg = ColorUtil.lerp(ColorUtil.multiplyAlpha(0xFF000000, Math.max(0.35f, backgroundOpacity.floatValue())), FishClient.get().theme().accent(), p);
		RenderUtil.roundedRect(g, x, y, x + w, y + h, 3, bg);
		String name = i == 6 ? "\u2501\u2501\u2501" : i == 4 ? "LMB" : i == 5 ? "RMB" : km.getTranslatedKeyMessage().getString();
		int col = ColorUtil.lerp(textColor.argb(), 0xFF02121C, p);
		if (sub == null) {
			RenderUtil.centeredText(g, RenderUtil.trim(name, w - 2), x + w / 2f, y + (h - 8) / 2f, col, textShadow.on() && p < 0.5f);
		} else {
			RenderUtil.centeredText(g, name, x + w / 2f, y + 3, col, false);
			RenderUtil.scaledText(g, sub, x + w / 2f - RenderUtil.width(sub) * 0.35f, y + 13, 0.7f, col, false);
		}
	}
}
