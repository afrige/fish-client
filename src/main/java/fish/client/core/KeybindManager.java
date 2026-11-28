package fish.client.core;

import com.mojang.blaze3d.platform.InputConstants;
import fish.client.gui.screens.ClickGuiScreen;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/** Handles the ClickGUI key mapping and per-module toggle keys (edge-triggered, in-game only). */
public final class KeybindManager {
	private final boolean[] previous = new boolean[GLFW.GLFW_KEY_LAST + 1];
	private KeyMapping clickGuiKey;

	public void init() {
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(FishClient.MOD_ID, "main"));
		clickGuiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.fishclient.clickgui",
				InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
	}

	public KeyMapping clickGuiKey() {
		return clickGuiKey;
	}

	public boolean isClickGuiKey(int key) {
		return KeyBindingHelper.getBoundKeyOf(clickGuiKey).getValue() == key;
	}

	public void tick(Minecraft mc) {
		while (clickGuiKey.consumeClick()) {
			if (mc.screen == null) {
				mc.setScreen(new ClickGuiScreen(null));
			}
		}
		boolean active = mc.screen == null && mc.player != null;
		for (Module m : FishClient.get().modules().all()) {
			int key = m.getKeybind().key();
			if (key <= 0 || key > GLFW.GLFW_KEY_LAST) {
				continue;
			}
			boolean down = active && InputConstants.isKeyDown(mc.getWindow(), key);
			if (down && !previous[key]) {
				m.toggle();
			}
			previous[key] = down;
		}
	}
}
