package fish.client.modules.render;

import fish.client.core.Category;
import fish.client.core.Module;

public final class NoPumpkinOverlay extends Module {
	public static NoPumpkinOverlay INSTANCE;
	public NoPumpkinOverlay() { super("No Pumpkin", "Hides pumpkin overlay", Category.RENDER); INSTANCE = this; }
	public static boolean active() { return INSTANCE != null && INSTANCE.isEnabled(); }
}
