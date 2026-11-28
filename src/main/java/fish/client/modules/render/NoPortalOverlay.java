package fish.client.modules.render;

import fish.client.core.Category;
import fish.client.core.Module;

public final class NoPortalOverlay extends Module {
	public static NoPortalOverlay INSTANCE;
	public NoPortalOverlay() { super("No Portal Overlay", "Hides nether portal overlay", Category.RENDER); INSTANCE = this; }
	public static boolean active() { return INSTANCE != null && INSTANCE.isEnabled(); }
}
