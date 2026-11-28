package fish.client.modules.render;

import fish.client.core.Category;
import fish.client.core.Module;
import fish.client.settings.NumberSetting;

public final class MotionBlur extends Module {
	public static MotionBlur INSTANCE;
	public final NumberSetting strength = add(new NumberSetting("Strength", "Motion blur strength (frame trail)", 0.55, 0.05, 0.92, 0.01));

	public MotionBlur() {
		super("Motion Blur", "Smooth frame-trail motion blur", Category.RENDER);
		INSTANCE = this;
	}

	@Override public String getSuffix() { return Math.round(strength.floatValue() * 100) + "%"; }
}
