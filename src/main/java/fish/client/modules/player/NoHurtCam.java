package fish.client.modules.player;

import fish.client.core.Category;
import fish.client.core.Module;
import fish.client.settings.NumberSetting;

/** Scales the camera shake when taking damage (handled in GameRendererMixin). */
public final class NoHurtCam extends Module {
	public static NoHurtCam INSTANCE;
	public final NumberSetting strength = add(new NumberSetting("Strength", "Remaining hurt shake", 0, 0, 100, 5, "%"));

	public NoHurtCam() {
		super("No Hurt Cam", "Reduces or removes the camera shake when damaged", Category.PLAYER);
		INSTANCE = this;
	}
}
