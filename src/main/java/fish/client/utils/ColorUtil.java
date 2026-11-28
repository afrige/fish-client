package fish.client.utils;

public final class ColorUtil {
	private ColorUtil() {
	}

	public static int alpha(int c) {
		return (c >>> 24) & 0xFF;
	}

	public static int withAlpha(int c, int a) {
		return (Math.max(0, Math.min(255, a)) << 24) | (c & 0xFFFFFF);
	}

	public static int multiplyAlpha(int c, float f) {
		return withAlpha(c, Math.round(alpha(c) * Math.max(0f, Math.min(1f, f))));
	}

	public static int lerp(int a, int b, float t) {
		t = Math.max(0f, Math.min(1f, t));
		int aa = (a >>> 24) & 0xFF, ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
		int ba = (b >>> 24) & 0xFF, br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
		return (Math.round(aa + (ba - aa) * t) << 24) | (Math.round(ar + (br - ar) * t) << 16)
				| (Math.round(ag + (bg - ag) * t) << 8) | Math.round(ab + (bb - ab) * t);
	}

	public static int fromHsv(float h, float s, float v, int alpha) {
		int rgb = java.awt.Color.HSBtoRGB(h, s, v) & 0xFFFFFF;
		return (alpha << 24) | rgb;
	}

	public static float[] toHsv(int c) {
		return java.awt.Color.RGBtoHSB((c >> 16) & 0xFF, (c >> 8) & 0xFF, c & 0xFF, null);
	}

	/** Green -> yellow -> red for a health fraction (1 = full). */
	public static int health(float fraction) {
		fraction = Math.max(0f, Math.min(1f, fraction));
		return fraction > 0.5f ? lerp(0xFFFFE14D, 0xFF4DFF88, (fraction - 0.5f) * 2f) : lerp(0xFFFF4D4D, 0xFFFFE14D, fraction * 2f);
	}
}
