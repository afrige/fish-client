package fish.client.modules.cosmetic;

import fish.client.core.Category;
import fish.client.core.Module;
import fish.client.cosmetic.CosmeticManager;
import fish.client.cosmetic.HatStyle;
import fish.client.cosmetic.PetStyle;
import fish.client.settings.BooleanSetting;
import fish.client.settings.ColorSetting;
import fish.client.settings.ModeSetting;

public final class CosmeticsModule extends Module {
	public final ModeSetting hat = add(new ModeSetting("Hat", "3D hat cosmetic", "Chinese Cone", "None", "Chinese Cone", "Crown", "Halo", "Top Hat"));
	public final ModeSetting pet = add(new ModeSetting("Pet", "3D crypto/pet cosmetic", "Crypto Orb", "None", "Crypto Orb", "Cube Pet", "Mini Ghost"));
	public final ColorSetting hatColor = add(new ColorSetting("Hat Color", "Primary hat color", 0xFFD4AF37));
	public final ColorSetting accentColor = add(new ColorSetting("Accent Color", "Accent/detail color", 0xFF00D4FF));
	public final ColorSetting petColor = add(new ColorSetting("Pet Color", "Primary pet color", 0xFF7A5CFF));
	public final BooleanSetting self = add(new BooleanSetting("Show On Self", "Render cosmetics on your player", true));
	public final BooleanSetting others = add(new BooleanSetting("Show On Others", "Render cosmetics on other players (client-side)", false));

	public CosmeticsModule() {
		super("Cosmetics", "3D hats and crypto pets (visual only)", Category.RENDER);
		Runnable sync = this::sync;
		for (var s : getSettings()) s.onChange(sync);
		sync();
	}

	@Override protected void onEnable() { sync(); }
	@Override protected void onDisable() { CosmeticManager.get().apply(HatStyle.NONE, PetStyle.NONE, hatColor.argb(), accentColor.argb(), petColor.argb(), false, false); }

	private void sync() {
		if (!isEnabled()) { onDisable(); return; }
		CosmeticManager.get().apply(parseHat(hat.get()), parsePet(pet.get()), hatColor.argb(), accentColor.argb(), petColor.argb(), self.on(), others.on());
	}

	private static HatStyle parseHat(String s) { for (HatStyle h : HatStyle.values()) if (h.label.equals(s)) return h; return HatStyle.NONE; }
	private static PetStyle parsePet(String s) { for (PetStyle p : PetStyle.values()) if (p.label.equals(s)) return p; return PetStyle.NONE; }
}
