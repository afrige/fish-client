package fish.client.performance;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

/** Detects installed optimization mods so Fish Boost can avoid duplicating their work. */
public final class ModCompat {
	public record KnownMod(String id, String name, String role) {
	}

	public static final List<KnownMod> KNOWN = List.of(
			new KnownMod("sodium", "Sodium", "Rendering engine replacement (chunk rendering, culling)"),
			new KnownMod("lithium", "Lithium", "Game logic / server tick optimizations"),
			new KnownMod("ferritecore", "FerriteCore", "Memory usage reduction"),
			new KnownMod("immediatelyfast", "ImmediatelyFast", "Immediate-mode rendering (HUD, text, entities)"),
			new KnownMod("entityculling", "EntityCulling", "Skips rendering of hidden entities / block entities"),
			new KnownMod("modernfix", "ModernFix", "Startup time and memory improvements"),
			new KnownMod("iris", "Iris", "Shader support"));

	public record Detected(KnownMod mod, String version) {
	}

	private final List<Detected> detected = new ArrayList<>();

	public void detect() {
		detected.clear();
		for (KnownMod m : KNOWN) {
			FabricLoader.getInstance().getModContainer(m.id()).map(ModContainer::getMetadata)
					.ifPresent(meta -> detected.add(new Detected(m, meta.getVersion().getFriendlyString())));
		}
	}

	public List<Detected> detected() {
		return detected;
	}

	public boolean has(String id) {
		for (Detected d : detected) {
			if (d.mod().id().equals(id)) {
				return true;
			}
		}
		return false;
	}

	public int modCount() {
		return FabricLoader.getInstance().getAllMods().size();
	}

	public String summary() {
		if (detected.isEmpty()) return modCount() + " mods loaded";
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < detected.size(); i++) {
			if (i > 0) sb.append(", ");
			sb.append(detected.get(i).mod().name());
		}
		return sb + " detected";
	}
}
