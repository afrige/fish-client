package fish.client;

import static org.junit.jupiter.api.Assertions.*;

import fish.client.event.EventManager;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;

class EventManagerTest {
	record Ping(int v) {
	}

	@Test
	void subscribePostUnsubscribe() {
		EventManager bus = new EventManager();
		AtomicInteger sum = new AtomicInteger();
		Consumer<Ping> l = p -> sum.addAndGet(p.v());
		assertFalse(bus.hasListeners(Ping.class));
		bus.subscribe(Ping.class, l);
		bus.post(new Ping(3));
		assertEquals(3, sum.get());
		bus.unsubscribe(Ping.class, l);
		bus.post(new Ping(3));
		assertEquals(3, sum.get());
		assertEquals(0, bus.listenerCount(Ping.class));
	}

	@Test
	void unsubscribeDuringDispatchIsSafe() {
		EventManager bus = new EventManager();
		AtomicInteger calls = new AtomicInteger();
		Consumer<Ping>[] holder = new Consumer[1];
		holder[0] = p -> {
			calls.incrementAndGet();
			bus.unsubscribe(Ping.class, holder[0]);
		};
		bus.subscribe(Ping.class, holder[0]);
		bus.subscribe(Ping.class, p -> calls.incrementAndGet());
		bus.post(new Ping(1));
		assertEquals(2, calls.get());
		bus.post(new Ping(1));
		assertEquals(3, calls.get());
	}
}
