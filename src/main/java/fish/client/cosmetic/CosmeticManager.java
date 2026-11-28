package fish.client.cosmetic;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public final class CosmeticManager {
	private static final CosmeticManager INSTANCE = new CosmeticManager();
	private HatStyle hat = HatStyle.NONE;
	private PetStyle pet = PetStyle.NONE;
	private int hatColor = 0xFFD4AF37;
	private int accentColor = 0xFF00D4FF;
	private int petColor = 0xFF7A5CFF;
	private boolean showOnSelf = true;
	private boolean showOnOthers = false;

	public static CosmeticManager get() { return INSTANCE; }

	public void apply(HatStyle hat, PetStyle pet, int hatColor, int accentColor, int petColor, boolean self, boolean others) {
		this.hat = hat == null ? HatStyle.NONE : hat;
		this.pet = pet == null ? PetStyle.NONE : pet;
		this.hatColor = hatColor; this.accentColor = accentColor; this.petColor = petColor;
		this.showOnSelf = self; this.showOnOthers = others;
	}

	public boolean shouldRenderFor(Player p) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return false;
		boolean self = p == mc.player;
		return self ? showOnSelf : showOnOthers;
	}

	public HatStyle hat() { return hat; }
	public PetStyle pet() { return pet; }
	public int hatColor() { return hatColor; }
	public int accentColor() { return accentColor; }
	public int petColor() { return petColor; }
}
