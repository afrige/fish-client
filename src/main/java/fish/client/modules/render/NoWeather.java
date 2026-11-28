package fish.client.modules.render;

import fish.client.core.Category;
import fish.client.core.Module;
import fish.client.event.Events;

public final class NoWeather extends Module {
	public static NoWeather INSTANCE;
	public NoWeather() { super("No Weather", "Hides rain and snow rendering client-side", Category.RENDER); INSTANCE = this; }
	public static boolean active() { return INSTANCE != null && INSTANCE.isEnabled(); }
}
