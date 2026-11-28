package fish.client.hud;

import com.google.gson.JsonObject;
import fish.client.core.Category;
import fish.client.core.FishClient;
import fish.client.core.Module;
import fish.client.core.ModuleManager;
import fish.client.gui.render.RenderUtil;
import fish.client.gui.theme.ThemeManager;
import fish.client.settings.BooleanSetting;
import fish.client.settings.ColorSetting;
import fish.client.settings.NumberSetting;
import fish.client.settings.SettingManager;
import fish.client.utils.ColorUtil;
import net.minecraft.client.gui.GuiGraphics;

/** A draggable HUD element positioned relative to one of nine screen anchors. */
public abstract class HudModule extends Module implements ModuleManager.Persistable {
	private final HudAnchor defaultAnchor;
	private final float defaultOffsetX;
	private final float defaultOffsetY;
	private HudAnchor anchor;
	private float offsetX;
	private float offsetY;

	public final NumberSetting scale = add(new NumberSetting("Scale", "Size of this element", 1.0, 0.5, 2.5, 0.05, "x"));
	public final BooleanSetting background = add(new BooleanSetting("Background", "Draw a panel behind the element", true));
	public final BooleanSetting liquidGlass = add(new BooleanSetting("Liquid Glass", "Use smooth liquid-glass panel style", true).visibleWhen(background::on));
	public final NumberSetting backgroundOpacity = add(new NumberSetting("Background Opacity", "Panel opacity", 0.55, 0, 1, 0.05)
			.visibleWhen(background::on));
	public final ColorSetting textColor = add(new ColorSetting("Text Color", "Primary text color", 0xFFEAF6FF));
	public final BooleanSetting textShadow = add(new BooleanSetting("Text Shadow", "Draw shadow under text", false));

	protected HudModule(String name, String description, boolean enabledByDefault, HudAnchor anchor, float offsetX, float offsetY) {
		super(name, description, Category.HUD, enabledByDefault);
		this.defaultAnchor = anchor;
		this.defaultOffsetX = offsetX;
		this.defaultOffsetY = offsetY;
		resetPosition();
	}

	/** Unscaled width of the element. */
	public abstract int width();

	public abstract int height();

	/** Draws at the local origin (0,0); the manager applies translation and scale. */
	public abstract void draw(GuiGraphics g, float partialTick, boolean editor);

	/** Whether the element has content to show right now (editor always shows it). */
	public boolean shouldRender() {
		return true;
	}

	public void resetPosition() {
		anchor = defaultAnchor;
		offsetX = defaultOffsetX;
		offsetY = defaultOffsetY;
	}

	public float scaledWidth() {
		return width() * scale.floatValue();
	}

	public float scaledHeight() {
		return height() * scale.floatValue();
	}

	public float x(float screenW) {
		return clamp(anchor.resolveX(offsetX, scaledWidth(), screenW), screenW - scaledWidth());
	}

	public float y(float screenH) {
		return clamp(anchor.resolveY(offsetY, scaledHeight(), screenH), screenH - scaledHeight());
	}

	private static float clamp(float v, float max) {
		return Math.max(0, Math.min(Math.max(0, max), v));
	}

	public void moveTo(float x, float y, float screenW, float screenH) {
		float w = scaledWidth();
		float h = scaledHeight();
		x = clamp(x, screenW - w);
		y = clamp(y, screenH - h);
		anchor = HudAnchor.nearest(x, y, w, h, screenW, screenH);
		offsetX = anchor.offsetX(x, w, screenW);
		offsetY = anchor.offsetY(y, h, screenH);
		SettingManager.markDirty();
	}

	protected void panel(GuiGraphics g, int w, int h) {
		if (!background.on()) return;
		ThemeManager t = FishClient.get().theme();
		int r = Math.min(8, Math.min(w, h) / 3);
		float op = backgroundOpacity.floatValue();
		if (liquidGlass.on()) {
			RenderUtil.shadow(g, 0, 1, w, h, r, 6, ColorUtil.multiplyAlpha(0x70000000, op * 0.55f));
			int base = ColorUtil.multiplyAlpha(0xFF0C1622, op);
			RenderUtil.roundedRect(g, 0, 0, w, h, r, base);
			RenderUtil.roundedGradient(g, 0, 0, w, Math.max(1, h / 2), r, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(0xFFFFFFFF, 28), op), 0);
			RenderUtil.roundedOutline(g, 0, 0, w, h, r, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(t.accent(), 55), op));
			RenderUtil.roundedRect(g, 1, 1, w - 1, 2, 1, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(0xFFFFFFFF, 55), op));
			RenderUtil.horizontalGradient(g, 3, h - 1, w - 3, h, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(t.accent(), 0), op), ColorUtil.multiplyAlpha(ColorUtil.withAlpha(t.accent2(), 90), op));
		} else {
			RenderUtil.roundedRect(g, 0, 0, w, h, r, ColorUtil.multiplyAlpha(ColorUtil.withAlpha(t.theme().background(), 255), op));
		}
	}

	protected int accent() {
		return FishClient.get().theme().accent();
	}

	protected void text(GuiGraphics g, String s, int x, int y, int color) {
		RenderUtil.text(g, s, x, y, color, textShadow.on());
	}

	@Override
	public void writeExtra(JsonObject o) {
		JsonObject p = new JsonObject();
		p.addProperty("anchor", anchor.name());
		p.addProperty("x", offsetX);
		p.addProperty("y", offsetY);
		o.add("position", p);
	}

	@Override
	public void readExtra(JsonObject o) {
		if (!o.has("position") || !o.get("position").isJsonObject()) {
			return;
		}
		JsonObject p = o.getAsJsonObject("position");
		try {
			HudAnchor a = HudAnchor.valueOf(p.get("anchor").getAsString());
			float x = p.get("x").getAsFloat();
			float y = p.get("y").getAsFloat();
			if (Float.isFinite(x) && Float.isFinite(y)) {
				anchor = a;
				offsetX = Math.max(-4000, Math.min(4000, x));
				offsetY = Math.max(-4000, Math.min(4000, y));
			}
		} catch (RuntimeException ignored) {
			resetPosition();
		}
	}
}
