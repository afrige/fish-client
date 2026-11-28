package fish.client.settings;

import com.google.gson.JsonElement;
import java.util.function.BooleanSupplier;

public abstract class Setting<T> {
	private final String name;
	private final String description;
	private final T defaultValue;
	protected T value;
	private BooleanSupplier visibility = () -> true;
	private Runnable onChange;

	protected Setting(String name, String description, T defaultValue) {
		this.name = name;
		this.description = description;
		this.defaultValue = defaultValue;
		this.value = defaultValue;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public T get() {
		return value;
	}

	public T getDefault() {
		return defaultValue;
	}

	public void set(T newValue) {
		T sanitized = sanitize(newValue);
		if (sanitized == null || sanitized.equals(value)) {
			return;
		}
		value = sanitized;
		SettingManager.markDirty();
		if (onChange != null) {
			onChange.run();
		}
	}

	public void reset() {
		set(defaultValue);
	}

	public boolean isDefault() {
		return value.equals(defaultValue);
	}

	protected T sanitize(T v) {
		return v;
	}

	public boolean isVisible() {
		return visibility.getAsBoolean();
	}

	@SuppressWarnings("unchecked")
	public <S extends Setting<T>> S visibleWhen(BooleanSupplier supplier) {
		this.visibility = supplier;
		return (S) this;
	}

	@SuppressWarnings("unchecked")
	public <S extends Setting<T>> S onChange(Runnable runnable) {
		this.onChange = runnable;
		return (S) this;
	}

	public abstract JsonElement toJson();

	/** Loads a value; invalid input is ignored and the current value is kept. */
	public abstract void fromJson(JsonElement element);
}
