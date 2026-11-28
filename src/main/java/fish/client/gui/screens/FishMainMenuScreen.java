package fish.client.gui.screens;

import fish.client.core.FishClient;
import fish.client.gui.render.Logo;
import fish.client.gui.render.OceanBackground;
import fish.client.gui.render.RenderUtil;
import fish.client.hud.editor.HudEditorScreen;
import fish.client.utils.Animation;
import fish.client.utils.ColorUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

public class FishMainMenuScreen extends FishScreen {
	private final List<MenuButton> buttons = new ArrayList<>();
	private float time;

	public FishMainMenuScreen() { super("Fish Client", null); }

	@Override protected int contentWidth() { return 560; }
	@Override protected int contentHeight() { return 360; }

	@Override
	protected void init() {
		super.init();
		buttons.clear();
		int bw = 210, bh = 26, gap = 7;
		int total = 6 * bh + 5 * gap;
		int x = vw / 2 - bw / 2;
		int y = vh / 2 - total / 2 + 34;
		buttons.add(new MenuButton("Singleplayer", "Your worlds", "S", x, y, bw, bh, true, () -> minecraft.setScreen(new SelectWorldScreen(this))));
		y += bh + gap;
		buttons.add(new MenuButton("Multiplayer", "Servers and realms-like play", "M", x, y, bw, bh, false, () -> minecraft.setScreen(new JoinMultiplayerScreen(this))));
		y += bh + gap;
		buttons.add(new MenuButton("Fish Client", "Modules • HUD • Cosmetics", "F", x, y, bw, bh, false, () -> minecraft.setScreen(new ClickGuiScreen(this))));
		y += bh + gap;
		buttons.add(new MenuButton("HUD Editor", "Liquid glass layout", "H", x, y, bw, bh, false, () -> minecraft.setScreen(new HudEditorScreen(this))));
		y += bh + gap;
		buttons.add(new MenuButton("Options", "Minecraft settings", "O", x, y, bw, bh, false, () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options))));
		y += bh + gap;
		buttons.add(new MenuButton("Quit", "Close game", "Q", x, y, bw, bh, false, () -> minecraft.stop()));
	}

	@Override
	protected void renderContent(GuiGraphics g, int mx, int my, float delta, float a) {
		time += delta;
		OceanBackground.render(g, vw, vh, a);
		int accent = theme().accent();
		int accent2 = theme().accent2();

		// Glass side rails
		glass(g, 16, 16, 176, vh - 16, 16, a, accent);
		glass(g, vw - 176, 16, vw - 16, vh - 16, 16, a, accent2);

		// Left rail
		RenderUtil.scaledText(g, "FISH", 30, 30, 1.35f, ColorUtil.multiplyAlpha(theme().text(), a), false);
		RenderUtil.text(g, "CLIENT v" + FishClient.DISPLAY_VERSION, 30, 46, ColorUtil.multiplyAlpha(accent, a), false);
		RenderUtil.text(g, "Fabric 1.21.11 • Java 21", 30, 62, ColorUtil.multiplyAlpha(theme().textDim(), a), false);
		drawStat(g, 30, 92, "Modules", String.valueOf(FishClient.get().modules().all().size()), a);
		long enabled = FishClient.get().modules().all().stream().filter(m -> m.isEnabled() && !m.isSettingsOnly()).count();
		drawStat(g, 30, 124, "Active", String.valueOf(enabled), a);
		drawStat(g, 30, 156, "RPC", FishClient.get().discordRpc() == null ? "Off" : FishClient.get().discordRpc().status(), a);
		RenderUtil.text(g, "QUICK KEYS", 30, 196, ColorUtil.multiplyAlpha(accent2, a), false);
		drawInfoLine(g, 30, 212, "RShift", "ClickGUI", a);
		drawInfoLine(g, 30, 230, "HUD", "Drag editor", a);
		drawInfoLine(g, 30, 248, "RPC", "Auto Discord", a);

		// Right rail
		RenderUtil.text(g, "HIGHLIGHTS", vw - 162, 30, ColorUtil.multiplyAlpha(accent, a), false);
		drawBullet(g, vw - 162, 50, "Liquid glass HUD", a);
		drawBullet(g, vw - 162, 66, "Revamped ClickGUI", a);
		drawBullet(g, vw - 162, 82, "Discord RPC fixed", a);
		drawBullet(g, vw - 162, 98, "3D cosmetics", a);
		drawBullet(g, vw - 162, 114, "Spotify HUD", a);
		drawBullet(g, vw - 162, 130, "Safe motion blur", a);
		RenderUtil.text(g, "SESSION", vw - 162, 160, ColorUtil.multiplyAlpha(accent2, a), false);
		String user = minecraft.getUser() != null ? minecraft.getUser().getName() : "Player";
		RenderUtil.text(g, RenderUtil.trim(user, 132), vw - 162, 176, ColorUtil.multiplyAlpha(theme().text(), a), false);
		RenderUtil.text(g, RenderUtil.trim(FishClient.get().compat().summary(), 132), vw - 162, 190, ColorUtil.multiplyAlpha(theme().textDim(), a), false);

		// Hero
		int heroW = 320;
		int heroX = vw / 2 - heroW / 2;
		int heroY = 24;
		RenderUtil.shadow(g, heroX, heroY + 4, heroX + heroW, heroY + 76, 18, 10, ColorUtil.multiplyAlpha(0x60000000, a));
		RenderUtil.roundedRect(g, heroX, heroY, heroX + heroW, heroY + 76, 18, ColorUtil.multiplyAlpha(0x70101824, a));
		RenderUtil.roundedGradient(g, heroX, heroY, heroX + heroW, heroY + 30, 18, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(0xFFFFFFFF, 28), a), 0);
		RenderUtil.roundedOutline(g, heroX, heroY, heroX + heroW, heroY + 76, 18, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(accent, 60), a));
		RenderUtil.horizontalGradient(g, heroX + 20, heroY, heroX + heroW - 20, heroY + 2, accent, accent2);
		Logo.icon(g, heroX + 26, heroY + 16, 42, a);
		Logo.wordmark(g, "FISH CLIENT", heroX + 78, heroY + 20, 1.9f, a, true);
		RenderUtil.text(g, "Make it yours. Play smoother.", heroX + 80, heroY + 48, ColorUtil.multiplyAlpha(theme().textDim(), a), false);

		for (MenuButton b : buttons) b.render(g, mx, my, a, time);

		String footer = "Fish Client " + FishClient.DISPLAY_VERSION + "  •  Custom UI  •  Not affiliated with Mojang";
		RenderUtil.centeredText(g, footer, vw / 2f, vh - 18, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(theme().textDim(), 170), a), false);
	}

	private void glass(GuiGraphics g, int x1, int y1, int x2, int y2, int r, float a, int accent) {
		RenderUtil.roundedRect(g, x1, y1, x2, y2, r, ColorUtil.multiplyAlpha(0x66101824, a));
		RenderUtil.roundedGradient(g, x1, y1, x2, y1 + 34, r, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(0xFFFFFFFF, 24), a), 0);
		RenderUtil.roundedOutline(g, x1, y1, x2, y2, r, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(accent, 45), a));
	}

	private void drawStat(GuiGraphics g, int x, int y, String label, String value, float a) {
		RenderUtil.roundedRect(g, x, y, x + 130, y + 26, 8, ColorUtil.multiplyAlpha(0x44101824, a));
		RenderUtil.roundedOutline(g, x, y, x + 130, y + 26, 8, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(theme().accent(), 25), a));
		RenderUtil.text(g, label, x + 8, y + 9, ColorUtil.multiplyAlpha(theme().textDim(), a), false);
		RenderUtil.text(g, RenderUtil.trim(value, 58), x + 122 - RenderUtil.width(RenderUtil.trim(value, 58)), y + 9, ColorUtil.multiplyAlpha(theme().text(), a), false);
	}

	private void drawInfoLine(GuiGraphics g, int x, int y, String key, String value, float a) {
		int kw = RenderUtil.width(key) + 8;
		RenderUtil.roundedRect(g, x, y - 2, x + kw, y + 10, 4, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(theme().accent(), 45), a));
		RenderUtil.text(g, key, x + 4, y, ColorUtil.multiplyAlpha(0xFF07131E, a), false);
		RenderUtil.text(g, value, x + kw + 6, y, ColorUtil.multiplyAlpha(theme().textDim(), a), false);
	}

	private void drawBullet(GuiGraphics g, int x, int y, String text, float a) {
		RenderUtil.roundedRect(g, x, y + 3, x + 4, y + 7, 2, ColorUtil.multiplyAlpha(theme().accent(), a));
		RenderUtil.text(g, text, x + 10, y, ColorUtil.multiplyAlpha(theme().textDim(), a), false);
	}

	@Override
	protected boolean clicked(double mx, double my, int button, boolean doubleClick) {
		if (button == 0) for (MenuButton b : buttons) if (b.click(mx, my)) return true;
		return super.clicked(mx, my, button, doubleClick);
	}

	@Override public boolean isPauseScreen() { return false; }
	@Override public boolean shouldCloseOnEsc() { return false; }

	private class MenuButton {
		final String label; final String desc; final String icon; final int x, y, w, h; final boolean primary; final Runnable action;
		final Animation hover = new Animation(0f);
		MenuButton(String label, String desc, String icon, int x, int y, int w, int h, boolean primary, Runnable action) {
			this.label = label; this.desc = desc; this.icon = icon; this.x = x; this.y = y; this.w = w; this.h = h; this.primary = primary; this.action = action;
		}
		void render(GuiGraphics g, int mx, int my, float a, float time) {
			boolean over = RenderUtil.hovered(mx, my, x, y, w, h);
			hover.setTarget(over ? 1f : 0f);
			float hv = hover.update(1.8f * theme().animationSpeed());
			int bg = primary
					? ColorUtil.lerp(ColorUtil.withAlpha(theme().accent(), 175), ColorUtil.withAlpha(theme().accent2(), 220), hv)
					: ColorUtil.lerp(ColorUtil.multiplyAlpha(0xFF101B2A, 0.80f), ColorUtil.multiplyAlpha(0xFF1A3046, 0.92f), hv);
			int border = ColorUtil.withAlpha(primary ? 0xFFFFFFFF : theme().accent(), Math.round(primary ? 40 + hv * 35 : 25 + hv * 140));
			RenderUtil.shadow(g, x, y + 2, x + w, y + h + 2, 10, 5, ColorUtil.multiplyAlpha(0x70000000, a * (0.45f + hv * 0.5f)));
			RenderUtil.roundedRect(g, x, y, x + w, y + h, 10, ColorUtil.multiplyAlpha(bg, a));
			RenderUtil.roundedGradient(g, x, y, x + w, y + Math.max(8, h / 2), 10, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(0xFFFFFFFF, primary ? 24 : 14), a), 0);
			RenderUtil.roundedOutline(g, x, y, x + w, y + h, 10, ColorUtil.multiplyAlpha(border, a));
			int iconBg = primary ? ColorUtil.multiplyAlpha(0xFF07131E, 0.18f) : ColorUtil.multiplyAlpha(ColorUtil.withAlpha(theme().accent(), 38), a);
			RenderUtil.roundedRect(g, x + 6, y + 5, x + 24, y + h - 5, 6, iconBg);
			RenderUtil.centeredText(g, icon, x + 15f, y + 9, ColorUtil.multiplyAlpha(primary ? 0xFF07131E : theme().accent(), a), false);
			int textColor = primary ? 0xFF07131E : theme().text();
			RenderUtil.text(g, label, x + 30, y + 5, ColorUtil.multiplyAlpha(textColor, a), false);
			int descColor = primary ? ColorUtil.withAlpha(0xFF07131E, 170) : theme().textDim();
			RenderUtil.text(g, desc, x + 30, y + 15, ColorUtil.multiplyAlpha(descColor, a * (0.75f + hv * 0.25f)), false);
		}
		boolean click(double mx, double my) {
			if (RenderUtil.hovered(mx, my, x, y, w, h)) {
				minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
				action.run();
				return true;
			}
			return false;
		}
	}
}
