package fish.client.hud.elements;

import fish.client.hud.HudAnchor;
import fish.client.settings.BooleanSetting;
import java.util.Locale;

public final class SessionTimeHud extends TextHud {
	public SessionTimeHud() { super("Session Time", "Time since game started", false, HudAnchor.TOP_RIGHT, 4, 98); }
	private static final long START = System.currentTimeMillis();
	@Override protected String label() { return "Session"; }
	@Override protected String value() {
		long s = (System.currentTimeMillis() - START) / 1000;
		long h = s / 3600, m = (s % 3600) / 60, sec = s % 60;
		return h > 0 ? String.format(Locale.ROOT, "%d:%02d:%02d", h, m, sec) : String.format(Locale.ROOT, "%02d:%02d", m, sec);
	}
}
