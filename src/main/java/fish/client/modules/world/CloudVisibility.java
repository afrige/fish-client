package fish.client.modules.world;

import fish.client.core.Category;
import fish.client.core.Module;

/** Hides clouds regardless of the video setting (CloudRendererMixin). */
public final class CloudVisibility extends Module {
	public static CloudVisibility INSTANCE;

	public CloudVisibility() {
		super("Hide Clouds", "Hides clouds", Category.WORLD);
		INSTANCE = this;
	}

	public static boolean hidden() {
		return INSTANCE != null && INSTANCE.isEnabled();
	}
}
