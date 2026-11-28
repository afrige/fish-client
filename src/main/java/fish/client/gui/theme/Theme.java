package fish.client.gui.theme;

/** Immutable resolved palette. */
public record Theme(String name, int accent, int accent2, int background, int panel, int text, int textDim) {
	public static final Theme OCEAN_BLUE = new Theme("Ocean Blue", 0xFF00B4FF, 0xFF00F0D8, 0xFF050E1A, 0xFF0B1B2E, 0xFFEAF6FF, 0xFF7F9BB5);
	public static final Theme MIDNIGHT = new Theme("Midnight", 0xFF6C7BFF, 0xFFB06CFF, 0xFF04050A, 0xFF0D0F1C, 0xFFEDEBFF, 0xFF8A88A8);
	public static final Theme DEEP_SEA = new Theme("Deep Sea", 0xFF00E0B8, 0xFF0077FF, 0xFF020910, 0xFF061826, 0xFFE0FFF8, 0xFF6F9890);
	public static final Theme ARCTIC = new Theme("Arctic", 0xFF7FDBFF, 0xFFE6FBFF, 0xFF0D1824, 0xFF16293B, 0xFFFFFFFF, 0xFF9AB4C8);
}
