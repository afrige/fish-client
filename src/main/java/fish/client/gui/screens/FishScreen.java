package fish.client.gui.screens;

import fish.client.core.FishClient;
import fish.client.gui.render.OceanBackground;
import fish.client.gui.theme.ThemeManager;
import fish.client.utils.Animation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * Base for Fish Client screens: applies the interface scale, an open animation and the
 * themed background, and translates mouse coordinates into the scaled space.
 */
public abstract class FishScreen extends Screen {
	protected final Screen parent;
	protected final Animation open = new Animation(0f);
	protected float scale = 1f;
	/** Virtual (scaled) screen size. */
	protected int vw;
	protected int vh;

	/** Virtual size of the screen's main panel; used to fit it on small windows and large GUI scales. */
	protected int contentWidth() {
		return 520;
	}

	protected int contentHeight() {
		return 340;
	}

	protected FishScreen(String title, Screen parent) {
		super(Component.literal(title));
		this.parent = parent;
	}

	protected ThemeManager theme() {
		return FishClient.get().theme();
	}

	@Override
	protected void init() {
		scale = Math.min(theme().interfaceScale(), Math.min(width / (contentWidth() + 16f), height / (contentHeight() + 16f)));
		scale = Math.max(0.25f, scale);
		vw = Math.round(width / scale);
		vh = Math.round(height / scale);
		open.setTarget(1f);
		layout();
	}

	protected void layout() {
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
		float a = open.get();
		if (minecraft.level == null) {
			OceanBackground.render(g, width, height, 1f);
		} else {
			g.fillGradient(0, 0, width, height, fish.client.utils.ColorUtil.multiplyAlpha(0xB0020810, a),
					fish.client.utils.ColorUtil.multiplyAlpha(0xD0000000, a));
		}
	}

	@Override
	public final void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		float a = open.update(1.4f * theme().animationSpeed());
		g.pose().pushMatrix();
		float s = scale * (0.94f + 0.06f * a);
		g.pose().translate(width / 2f, height / 2f);
		g.pose().scale(s, s);
		g.pose().translate(-vw / 2f, -vh / 2f);
		renderContent(g, toVirtualX(mouseX), toVirtualY(mouseY), delta, a);
		g.pose().popMatrix();
		FishClient.get().notifications().render(g);
	}

	protected int toVirtualX(double x) {
		return (int) Math.floor((x - width / 2.0) / scale + vw / 2.0);
	}

	protected int toVirtualY(double y) {
		return (int) Math.floor((y - height / 2.0) / scale + vh / 2.0);
	}

	protected abstract void renderContent(GuiGraphics g, int mx, int my, float delta, float alpha);

	protected boolean clicked(double mx, double my, int button, boolean doubleClick) {
		return false;
	}

	protected boolean released(double mx, double my, int button) {
		return false;
	}

	protected boolean dragged(double mx, double my, int button) {
		return false;
	}

	protected boolean scrolled(double mx, double my, double amount) {
		return false;
	}

	protected boolean keyDown(int key, KeyEvent event) {
		return false;
	}

	protected boolean typed(String s) {
		return false;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
		return clicked(toVirtualX(e.x()), toVirtualY(e.y()), e.button(), doubleClick) || super.mouseClicked(e, doubleClick);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent e) {
		return released(toVirtualX(e.x()), toVirtualY(e.y()), e.button()) || super.mouseReleased(e);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
		return dragged(toVirtualX(e.x()), toVirtualY(e.y()), e.button()) || super.mouseDragged(e, dx, dy);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double h, double v) {
		return scrolled(toVirtualX(x), toVirtualY(y), v) || super.mouseScrolled(x, y, h, v);
	}

	@Override
	public boolean keyPressed(KeyEvent e) {
		return keyDown(e.key(), e) || super.keyPressed(e);
	}

	@Override
	public boolean charTyped(CharacterEvent e) {
		return typed(e.codepointAsString()) || super.charTyped(e);
	}

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
