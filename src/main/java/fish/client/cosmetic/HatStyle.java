package fish.client.cosmetic;

public enum HatStyle {
	NONE("None"),
	CHINESE_CONE("Chinese Cone"),
	CROWN("Crown"),
	HALO("Halo"),
	TOP_HAT("Top Hat"),
	HORNS("Devil Horns"),
	CAP("Fish Cap"),
	ANTENNA("Antenna");

	public final String label;
	HatStyle(String label) { this.label = label; }
}
