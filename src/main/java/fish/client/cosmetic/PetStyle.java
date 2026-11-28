package fish.client.cosmetic;

public enum PetStyle {
	NONE("None"),
	CRYPTO_ORB("Crypto Orb"),
	CUBE_PET("Cube Pet"),
	MINI_GHOST("Mini Ghost"),
	CRYSTAL("Crystal"),
	DRONE("Drone"),
	SHARK("Mini Shark");

	public final String label;
	PetStyle(String label) { this.label = label; }
}
