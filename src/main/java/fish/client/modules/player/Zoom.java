package fish.client.modules.player;

import fish.client.core.Category;
import fish.client.core.Module;
import fish.client.event.Events;
import fish.client.settings.BooleanSetting;
import fish.client.settings.KeybindSetting;
import fish.client.settings.NumberSetting;
import fish.client.utils.Animation;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

/** Hold the zoom key to zoom (FOV scaling applied in GameRendererMixin). */
public final class Zoom extends Module {
	public static Zoom INSTANCE;
	public final KeybindSetting zoomKey = add(new KeybindSetting("Zoom Key", "Hold to zoom", GLFW.GLFW_KEY_C));
	public final NumberSetting factor = add(new NumberSetting("Factor", "Zoom amount", 4, 1.5, 10, 0.5, "x"));
	public final BooleanSetting smooth = add(new BooleanSetting("Smooth", "Animate zoom", true));
	public final BooleanSetting cinematic = add(new BooleanSetting("Smooth Camera", "Use cinematic camera while zoomed", false));
	private final Animation anim = new Animation(1f);
	private boolean zooming;
	private boolean prevSmooth;

	public Zoom() {
		super("Zoom", "Hold a key to zoom in", Category.PLAYER, true);
		setHidden(true);
		INSTANCE = this;
		listen(Events.Tick.class, e -> {
			boolean down = mc.screen == null && zoomKey.key() > 0 && InputConstants.isKeyDown(mc.getWindow(), zoomKey.key());
			if (down != zooming) {
				zooming = down;
				if (cinematic.on()) {
					if (down) {
						prevSmooth = mc.options.smoothCamera;
						mc.options.smoothCamera = true;
					} else {
						mc.options.smoothCamera = prevSmooth;
					}
				}
			}
		});
	}

	public float fovMultiplier() {
		if (!isEnabled()) {
			return 1f;
		}
		anim.setTarget(zooming ? 1f / factor.floatValue() : 1f);
		if (!smooth.on()) {
			anim.snap(anim.target());
		}
		return anim.update(2.5f);
	}
}
