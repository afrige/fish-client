package fish.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Pure file helpers (no Minecraft dependencies) so they can be unit tested. */
public final class ConfigIO {
	public static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

	private ConfigIO() {
	}

	public sealed interface ReadResult permits Missing, Ok, Corrupt {
	}

	public record Missing() implements ReadResult {
	}

	public record Ok(JsonObject json) implements ReadResult {
	}

	/** File was unreadable; it was moved to {@code backup} (may be null if the move failed). */
	public record Corrupt(Path backup, String reason) implements ReadResult {
	}

	public static ReadResult read(Path file) {
		if (!Files.isRegularFile(file)) {
			return new Missing();
		}
		String reason;
		try {
			String text = Files.readString(file, StandardCharsets.UTF_8);
			JsonElement e = JsonParser.parseString(text);
			if (e != null && e.isJsonObject()) {
				return new Ok(e.getAsJsonObject());
			}
			reason = "root is not a JSON object";
		} catch (IOException | RuntimeException ex) {
			reason = ex.getClass().getSimpleName() + ": " + ex.getMessage();
		}
		Path backup = file.resolveSibling(file.getFileName() + ".corrupt-" + System.currentTimeMillis());
		try {
			Files.move(file, backup, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException ex) {
			backup = null;
		}
		return new Corrupt(backup, reason);
	}

	public static void writeAtomic(Path file, String content) throws IOException {
		Files.createDirectories(file.getParent());
		Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
		Files.writeString(tmp, content, StandardCharsets.UTF_8);
		try {
			Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		} catch (AtomicMoveNotSupportedException e) {
			Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
		}
	}

	public static String sanitizeName(String name) {
		if (name == null) {
			return "";
		}
		String s = name.trim().replaceAll("[^A-Za-z0-9 _-]", "").replace(' ', '_');
		return s.length() > 32 ? s.substring(0, 32) : s;
	}
}

