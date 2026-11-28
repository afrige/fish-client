package fish.client.core;

import fish.client.settings.KeybindSetting;
import fish.client.settings.Setting;
import fish.client.settings.SettingManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;

/**
 * Base class for all features. Event listeners registered through {@link #listen} are only
 * subscribed while the module is enabled, so disabled modules cost nothing per frame.
 */
public abstract class Module {
	protected static final Minecraft mc = Minecraft.getInstance();

	private final String name;
	private final String description;
	private final Category category;
	private final boolean enabledByDefault;
	private final List<Setting<?>> settings = new ArrayList<>();
	private final List<Listener<?>> listeners = new ArrayList<>();
	private final KeybindSetting keybind;
	private boolean enabled;
	private boolean hidden;
	private boolean settingsOnly;

	protected Module(String name, String description, Category category) {
		this(name, description, category, false);
	}

	protected Module(String name, String description, Category category, boolean enabledByDefault) {
		this.name = name;
		this.description = description;
		this.category = category;
		this.enabledByDefault = enabledByDefault;
		this.keybind = new KeybindSetting("Keybind", "Key that toggles this module", KeybindSetting.NONE);
	}

	protected <S extends Setting<?>> S add(S setting) {
		settings.add(setting);
		return setting;
	}

	protected <E> void listen(Class<E> type, Consumer<E> handler) {
		Listener<E> l = new Listener<>(type, handler);
		listeners.add(l);
		if (enabled) {
			FishClient.get().events().subscribe(type, handler);
		}
	}

	public final void toggle() {
		if (settingsOnly) {
			return;
		}
		setEnabled(!enabled);
	}

	public final void setEnabled(boolean state) {
		setEnabled(state, true);
	}

	public final void setEnabled(boolean state, boolean notify) {
		if (state == enabled) {
			return;
		}
		enabled = state;
		if (state) {
			for (Listener<?> l : listeners) {
				l.subscribe();
			}
			safe(this::onEnable);
		} else {
			for (Listener<?> l : listeners) {
				l.unsubscribe();
			}
			safe(this::onDisable);
		}
		SettingManager.markDirty();
		if (notify && !hidden) {
			FishClient.get().notifications().moduleToggled(this);
		}
	}

	private void safe(Runnable r) {
		try {
			r.run();
		} catch (RuntimeException e) {
			FishClient.LOGGER.error("Module {} failed during state change", name, e);
		}
	}

	protected void onEnable() {
	}

	protected void onDisable() {
	}

	/** Called when a world is unloaded or the player disconnects. */
	public void onWorldLeave() {
	}

	public void resetSettings() {
		for (Setting<?> s : settings) {
			s.reset();
		}
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public Category getCategory() {
		return category;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public boolean isEnabledByDefault() {
		return enabledByDefault;
	}

	public List<Setting<?>> getSettings() {
		return Collections.unmodifiableList(settings);
	}

	public KeybindSetting getKeybind() {
		return keybind;
	}

	/** Extra info shown next to the name in the active-modules HUD. */
	public String getSuffix() {
		return null;
	}

	/** Name of the config file (without extension) this module is persisted in. */
	public String configFile() {
		return category == Category.HUD ? "hud" : "modules";
	}

	/** Settings-only modules are always enabled and show no toggle (e.g. Theme). */
	public boolean isSettingsOnly() {
		return settingsOnly;
	}

	protected void setSettingsOnly() {
		this.settingsOnly = true;
		this.hidden = true;
	}

	public boolean isHidden() {
		return hidden;
	}

	protected void setHidden(boolean hidden) {
		this.hidden = hidden;
	}

	public boolean inGame() {
		return mc.player != null && mc.level != null;
	}

	private static final class Listener<E> {
		final Class<E> type;
		final Consumer<E> handler;

		Listener(Class<E> type, Consumer<E> handler) {
			this.type = type;
			this.handler = handler;
		}

		void subscribe() {
			FishClient.get().events().subscribe(type, handler);
		}

		void unsubscribe() {
			FishClient.get().events().unsubscribe(type, handler);
		}
	}
}
