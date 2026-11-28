package fish.client.event;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Minimal synchronous event bus. Listeners are stored per event type in copy-on-write arrays so
 * posting never allocates and listeners may unsubscribe during dispatch.
 */
public final class EventManager {
	private final Map<Class<?>, Consumer<?>[]> listeners = new IdentityHashMap<>();

	public synchronized <E> void subscribe(Class<E> type, Consumer<? super E> listener) {
		Consumer<?>[] current = listeners.get(type);
		List<Consumer<?>> list = current == null ? new ArrayList<>() : new ArrayList<>(List.of(current));
		if (!list.contains(listener)) {
			list.add(listener);
		}
		listeners.put(type, list.toArray(new Consumer<?>[0]));
	}

	public synchronized <E> void unsubscribe(Class<E> type, Consumer<? super E> listener) {
		Consumer<?>[] current = listeners.get(type);
		if (current == null) {
			return;
		}
		List<Consumer<?>> list = new ArrayList<>(List.of(current));
		list.remove(listener);
		if (list.isEmpty()) {
			listeners.remove(type);
		} else {
			listeners.put(type, list.toArray(new Consumer<?>[0]));
		}
	}

	public boolean hasListeners(Class<?> type) {
		return listeners.get(type) != null;
	}

	public int listenerCount(Class<?> type) {
		Consumer<?>[] current = listeners.get(type);
		return current == null ? 0 : current.length;
	}

	@SuppressWarnings("unchecked")
	public <E> E post(E event) {
		Consumer<?>[] current = listeners.get(event.getClass());
		if (current != null) {
			for (Consumer<?> c : current) {
				((Consumer<E>) c).accept(event);
			}
		}
		return event;
	}
}
