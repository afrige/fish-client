package fish.client;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import fish.client.settings.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class SettingsTest {
	@Test
	void numberClampsAndQuantizes() {
		NumberSetting n = new NumberSetting("N", "", 5, 0, 10, 0.5);
		n.set(12.0);
		assertEquals(10.0, n.get());
		n.set(-3.0);
		assertEquals(0.0, n.get());
		n.set(3.26);
		assertEquals(3.5, n.get(), 1e-9);
		n.reset();
		assertTrue(n.isDefault());
	}

	@Test
	void modeRejectsUnknown() {
		ModeSetting m = new ModeSetting("M", "", "A", "A", "B");
		m.set("C");
		assertEquals("A", m.get());
		m.set("B");
		assertEquals("B", m.get());
	}

	@Test
	void colorParsing() {
		assertEquals(0xFF112233, ColorSetting.parse("#112233"));
		assertEquals(0x80112233, ColorSetting.parse("#80112233"));
		assertNull(ColorSetting.parse("nonsense"));
		assertNull(ColorSetting.parse("#12345"));
	}

	@Test
	void textMaxLength() {
		TextSetting t = new TextSetting("T", "", "", 4);
		t.set("abcdefg");
		assertTrue(t.get().length() <= 4);
	}

	@Test
	void roundTripAndInvalidEntriesIgnored() {
		BooleanSetting b = new BooleanSetting("B", "", false);
		NumberSetting n = new NumberSetting("N", "", 1, 0, 10, 1);
		List<Setting<?>> list = List.of(b, n);
		b.set(true);
		n.set(7.0);
		JsonObject json = SettingManager.write(list);
		b.set(false);
		n.set(2.0);
		SettingManager.read(list, json);
		assertTrue(b.get());
		assertEquals(7.0, n.get());
		JsonObject bad = new JsonObject();
		bad.add("N", new JsonPrimitive("not a number"));
		bad.add("B", new JsonObject());
		SettingManager.read(list, bad);
		assertTrue(b.get());
		assertEquals(7.0, n.get());
	}
}
