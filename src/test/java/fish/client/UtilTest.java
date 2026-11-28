package fish.client;

import static org.junit.jupiter.api.Assertions.*;

import fish.client.hud.HudAnchor;
import fish.client.utils.ColorUtil;
import fish.client.utils.CpsTracker;
import org.junit.jupiter.api.Test;

class UtilTest {
	@Test
	void colorMath() {
		assertEquals(0x80, ColorUtil.alpha(0x80FFFFFF));
		assertEquals(0x40123456, ColorUtil.withAlpha(0xFF123456, 0x40));
		assertEquals(0xFF000000, ColorUtil.lerp(0xFF000000, 0xFFFFFFFF, 0f));
		assertEquals(0xFFFFFFFF, ColorUtil.lerp(0xFF000000, 0xFFFFFFFF, 1f));
		int c = ColorUtil.fromHsv(0.5f, 1f, 1f, 255);
		float[] hsv = ColorUtil.toHsv(c);
		assertEquals(0.5f, hsv[0], 0.01f);
	}

	@Test
	void cpsCountsOnlyLastSecond() {
		CpsTracker t = new CpsTracker();
		for (int i = 0; i < 5; i++) {
			t.click(1000 + i * 100);
		}
		assertEquals(5, t.cps(1500));
		assertEquals(2, t.cps(2250));
		assertEquals(0, t.cps(5000));
	}

	@Test
	void anchorsRoundTrip() {
		for (HudAnchor a : HudAnchor.values()) {
			float ox = a.offsetX(300, 50, 800);
			float oy = a.offsetY(200, 20, 600);
			assertEquals(300, a.resolveX(ox, 50, 800), 0.01);
			assertEquals(200, a.resolveY(oy, 20, 600), 0.01);
		}
		assertEquals(HudAnchor.BOTTOM_RIGHT, HudAnchor.nearest(780, 580, 10, 10, 800, 600));
		assertEquals(HudAnchor.TOP_LEFT, HudAnchor.nearest(2, 2, 10, 10, 800, 600));
	}
}
