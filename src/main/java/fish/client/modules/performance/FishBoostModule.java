package fish.client.modules.performance;

import fish.client.core.Category;
import fish.client.core.Module;
import fish.client.settings.BooleanSetting;

/** Settings for the Fish Boost dashboard. Opening the dashboard is done from the ClickGUI footer. */
public final class FishBoostModule extends Module {
	public final BooleanSetting preserveRenderDistance = add(new BooleanSetting("Preserve Render Distance",
			"Optimize My Game never lowers your render distance", false));

	public FishBoostModule() {
		super("Fish Boost", "Performance dashboard, presets and Optimize My Game (open via the Fish Boost button)", Category.PERFORMANCE, true);
		setSettingsOnly();
	}

	@Override
	public String configFile() {
		return "performance";
	}
}
