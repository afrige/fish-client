package fish.client.modules.render;

import fish.client.core.Category;
import fish.client.core.Module;

public final class NoFireOverlay extends Module {
	public static NoFireOverlay INSTANCE;
	public NoFireOverlay() { super("No Fire Overlay", "Hides fire overlay on screen", Category.RENDER); INSTANCE = this; }
	public static boolean active() { return INSTANCE != null && INSTANCE.isEnabled(); }
}
