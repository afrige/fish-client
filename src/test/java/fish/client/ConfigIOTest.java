package fish.client;

import static org.junit.jupiter.api.Assertions.*;

import fish.client.config.ConfigIO;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigIOTest {
	@TempDir
	Path dir;

	@Test
	void missingFile() {
		assertInstanceOf(ConfigIO.Missing.class, ConfigIO.read(dir.resolve("none.json")));
	}

	@Test
	void atomicWriteAndRead() throws Exception {
		Path f = dir.resolve("a.json");
		ConfigIO.writeAtomic(f, "{\"x\": 1}");
		ConfigIO.ReadResult r = ConfigIO.read(f);
		assertInstanceOf(ConfigIO.Ok.class, r);
		assertEquals(1, ((ConfigIO.Ok) r).json().get("x").getAsInt());
		assertFalse(Files.exists(dir.resolve("a.json.tmp")));
	}

	@Test
	void corruptFileIsBackedUpNotThrown() throws Exception {
		Path f = dir.resolve("bad.json");
		Files.writeString(f, "{ this is not json");
		ConfigIO.ReadResult r = ConfigIO.read(f);
		assertInstanceOf(ConfigIO.Corrupt.class, r);
		Path backup = ((ConfigIO.Corrupt) r).backup();
		assertNotNull(backup);
		assertTrue(Files.exists(backup));
		assertFalse(Files.exists(f));
	}

	@Test
	void nonObjectJsonIsCorrupt() throws Exception {
		Path f = dir.resolve("arr.json");
		Files.writeString(f, "[1,2,3]");
		assertInstanceOf(ConfigIO.Corrupt.class, ConfigIO.read(f));
	}

	@Test
	void sanitizeRejectsTraversal() {
		assertEquals("", ConfigIO.sanitizeName("../../"));
		String s = ConfigIO.sanitizeName("../etc/passwd");
		assertFalse(s.contains("/"));
		assertFalse(s.contains(".."));
		assertEquals("My_Profile-1", ConfigIO.sanitizeName("My_Profile-1"));
	}
}
