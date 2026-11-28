package fish.client.performance;

import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.OptionInstance;

/**
 * A real game option Fish Boost can read and change. Values are serialized as strings so
 * snapshots can be persisted for undo.
 */
public final class Tunable<T> {
	private final String id;
	private final String label;
	private final Supplier<OptionInstance<T>> option;
	private final Function<String, T> parser;
	private final Function<T, String> display;

	public Tunable(String id, String label, Supplier<OptionInstance<T>> option, Function<String, T> parser, Function<T, String> display) {
		this.id = id;
		this.label = label;
		this.option = option;
		this.parser = parser;
		this.display = display;
	}

	public String id() {
		return id;
	}

	public String label() {
		return label;
	}

	public T get() {
		return option.get().get();
	}

	public String getRaw() {
		T v = get();
		return v instanceof Enum<?> e ? e.name() : String.valueOf(v);
	}

	public String display(String raw) {
		try {
			return display.apply(parser.apply(raw));
		} catch (RuntimeException e) {
			return raw;
		}
	}

	public String displayCurrent() {
		return display.apply(get());
	}

	/** Sets the option; returns false if the value is invalid or rejected by the option. */
	public boolean setRaw(String raw) {
		try {
			T value = parser.apply(raw);
			option.get().set(value);
			return getRaw().equals(raw);
		} catch (RuntimeException e) {
			return false;
		}
	}
}
