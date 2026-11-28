package fish.client.gui.theme;

import fish.client.utils.ColorUtil;

/** Holds the active palette plus interface-wide style values. Updated by the Theme module. */
public final class ThemeManager {
	private Theme theme = Theme.OCEAN_BLUE;
	private float opacity = 0.92f;
	private int radius = 6;
	private float animationSpeed = 1f;
	private float interfaceScale = 1f;

	public Theme theme() {
		return theme;
	}

	public void apply(Theme theme, float opacity, int radius, float animationSpeed, float interfaceScale) {
		this.theme = theme;
		this.opacity = opacity;
		this.radius = radius;
		this.animationSpeed = animationSpeed;
		this.interfaceScale = interfaceScale;
	}

	public int accent() {
		return theme.accent();
	}

	public int accent2() {
		return theme.accent2();
	}

	public int text() {
		return theme.text();
	}

	public int textDim() {
		return theme.textDim();
	}

	public int background() {
		return ColorUtil.multiplyAlpha(theme.background(), opacity);
	}

	public int panel() {
		return ColorUtil.multiplyAlpha(theme.panel(), opacity);
	}

	public int panelLight() {
		return ColorUtil.multiplyAlpha(ColorUtil.lerp(theme.panel(), 0xFFFFFFFF, 0.06f), opacity);
	}

	public int accentGradient(float t) {
		return ColorUtil.lerp(theme.accent(), theme.accent2(), t);
	}

	public float opacity() {
		return opacity;
	}

	public int radius() {
		return radius;
	}

	public float animationSpeed() {
		return animationSpeed;
	}

	public float interfaceScale() {
		return interfaceScale;
	}
}
