package fish.client.config;

import com.google.gson.JsonObject;
import fish.client.core.FishClient;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** Named profiles and export/import bundles stored next to the live config files. */
public final class ProfileManager {
	public static final String BUNDLE_MARKER = "fishclientBundle";

	private final ConfigManager config;
	private final Path profilesDir;
	private final Path exportsDir;
	private String active = "default";

	public ProfileManager(ConfigManager config) {
		this.config = config;
		this.profilesDir = config.dir().resolve("profiles");
		this.exportsDir = config.dir().resolve("exports");
	}

	public String active() {
		return active;
	}

	public void setActiveName(String name) {
		String s = ConfigIO.sanitizeName(name);
		active = s.isEmpty() ? "default" : s;
	}

	public Path exportsDir() {
		return exportsDir;
	}

	public List<String> list() {
		return names(profilesDir);
	}

	public List<String> exports() {
		return names(exportsDir);
	}

	private static List<String> names(Path dir) {
		List<String> out = new ArrayList<>();
		if (!Files.isDirectory(dir)) {
			return out;
		}
		try (Stream<Path> s = Files.list(dir)) {
			s.filter(p -> p.getFileName().toString().endsWith(".json"))
					.map(p -> p.getFileName().toString().replaceFirst("\\.json$", ""))
					.sorted().forEach(out::add);
		} catch (IOException e) {
			FishClient.LOGGER.warn("Could not list {}", dir, e);
		}
		return out;
	}

	public boolean save(String name) {
		String s = ConfigIO.sanitizeName(name);
		if (s.isEmpty()) {
			return false;
		}
		if (writeBundle(profilesDir.resolve(s + ".json"))) {
			active = s;
			config.markDirty();
			return true;
		}
		return false;
	}

	public boolean load(String name) {
		String s = ConfigIO.sanitizeName(name);
		if (!readBundle(profilesDir.resolve(s + ".json"))) {
			return false;
		}
		active = s;
		config.saveAll();
		return true;
	}

	public boolean delete(String name) {
		try {
			return Files.deleteIfExists(profilesDir.resolve(ConfigIO.sanitizeName(name) + ".json"));
		} catch (IOException e) {
			return false;
		}
	}

	public Path export() {
		String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
		Path p = exportsDir.resolve("fishclient-" + active + "-" + stamp + ".json");
		return writeBundle(p) ? p : null;
	}

	public boolean importExport(String fileName) {
		if (fileName.contains("/") || fileName.contains("\\") || fileName.contains("..")) {
			return false;
		}
		return readBundle(exportsDir.resolve(fileName + ".json"));
	}

	private boolean writeBundle(Path file) {
		JsonObject bundle = config.createBundle();
		bundle.addProperty(BUNDLE_MARKER, ConfigManager.CONFIG_VERSION);
		try {
			ConfigIO.writeAtomic(file, ConfigIO.GSON.toJson(bundle));
			return true;
		} catch (IOException e) {
			FishClient.LOGGER.error("Failed to write bundle {}", file, e);
			return false;
		}
	}

	private boolean readBundle(Path file) {
		if (!file.normalize().startsWith(config.dir().normalize())) {
			return false;
		}
		ConfigIO.ReadResult r = ConfigIO.read(file);
		if (r instanceof ConfigIO.Ok ok && ok.json().has(BUNDLE_MARKER)) {
			config.applyBundle(ok.json());
			return true;
		}
		return false;
	}
}
