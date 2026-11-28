package fish.client.config;

import com.google.gson.JsonObject;
import fish.client.core.FishClient;
import fish.client.settings.SettingManager;
import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Persists all Fish Client state as a set of JSON sections in {@code config/fishclient/}.
 * Serialization happens on the client thread; disk writes run on one background IO thread.
 */
public final class ConfigManager {
	public static final int CONFIG_VERSION = 1;
	private static final int AUTOSAVE_TICKS = 100;

	private final Path dir;
	private final Map<String, Section> sections = new LinkedHashMap<>();
	private final ExecutorService io = Executors.newSingleThreadExecutor(r -> {
		Thread t = new Thread(r, "FishClient-ConfigIO");
		t.setDaemon(true);
		return t;
	});
	private int ticks;
	private boolean loading;

	public ConfigManager(Path dir) {
		this.dir = dir;
	}

	public Path dir() {
		return dir;
	}

	public void register(String name, Supplier<JsonObject> writer, Consumer<JsonObject> reader) {
		sections.put(name, new Section(writer, reader));
	}

	public Iterable<String> sectionNames() {
		return sections.keySet();
	}

	public void loadAll() {
		loading = true;
		try {
			for (Map.Entry<String, Section> e : sections.entrySet()) {
				Path file = dir.resolve(e.getKey() + ".json");
				ConfigIO.ReadResult result = ConfigIO.read(file);
				if (result instanceof ConfigIO.Ok ok) {
					apply(e.getKey(), e.getValue(), ok.json());
				} else if (result instanceof ConfigIO.Corrupt c) {
					FishClient.LOGGER.warn("Config {} was corrupted ({}); backed up to {} and defaults used", file, c.reason(), c.backup());
					FishClient.get().notifications().warning("Config recovered",
							e.getKey() + ".json was invalid and has been reset");
				}
			}
		} finally {
			loading = false;
		}
		SettingManager.consumeDirty();
		saveAll();
	}

	private void apply(String name, Section section, JsonObject json) {
		try {
			section.reader.accept(json);
		} catch (RuntimeException ex) {
			FishClient.LOGGER.error("Failed to apply config section {}", name, ex);
		}
	}

	/** Applies a full bundle (profile/import) of sections. */
	public void applyBundle(JsonObject bundle) {
		loading = true;
		try {
			for (Map.Entry<String, Section> e : sections.entrySet()) {
				if (bundle.has(e.getKey()) && bundle.get(e.getKey()).isJsonObject()) {
					apply(e.getKey(), e.getValue(), bundle.getAsJsonObject(e.getKey()));
				}
			}
		} finally {
			loading = false;
		}
		saveAll();
	}

	public JsonObject createBundle() {
		JsonObject bundle = new JsonObject();
		for (Map.Entry<String, Section> e : sections.entrySet()) {
			bundle.add(e.getKey(), e.getValue().writer.get());
		}
		return bundle;
	}

	public void tick() {
		if (++ticks >= AUTOSAVE_TICKS) {
			ticks = 0;
			if (SettingManager.consumeDirty()) {
				saveAll();
			}
		}
	}

	public void markDirty() {
		if (!loading) {
			SettingManager.markDirty();
		}
	}

	public void saveAll() {
		Map<Path, String> pending = new LinkedHashMap<>();
		for (Map.Entry<String, Section> e : sections.entrySet()) {
			try {
				JsonObject json = e.getValue().writer.get();
				json.addProperty("configVersion", CONFIG_VERSION);
				pending.put(dir.resolve(e.getKey() + ".json"), ConfigIO.GSON.toJson(json));
			} catch (RuntimeException ex) {
				FishClient.LOGGER.error("Failed to serialize config section {}", e.getKey(), ex);
			}
		}
		io.execute(() -> pending.forEach((path, text) -> {
			try {
				ConfigIO.writeAtomic(path, text);
			} catch (IOException ex) {
				FishClient.LOGGER.error("Failed to write {}", path, ex);
			}
		}));
	}

	/** Saves synchronously; used on shutdown. */
	public void shutdown() {
		saveAll();
		io.shutdown();
		try {
			io.awaitTermination(3, TimeUnit.SECONDS);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	private record Section(Supplier<JsonObject> writer, Consumer<JsonObject> reader) {
	}
}
