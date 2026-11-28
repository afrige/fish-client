package fish.client.core;

public enum Category {
	COMBAT("Combat", "\u2694"),
	MOVEMENT("Movement", "\u27A4"),
	RENDER("Render", "\u25C9"),
	PLAYER("Player", "\u263A"),
	WORLD("World", "\u2601"),
	MISC("Misc", "\u2726"),
	PERFORMANCE("Performance", "\u26A1"),
	HUD("HUD", "\u25A3");

	public final String displayName;
	public final String icon;

	Category(String displayName, String icon) {
		this.displayName = displayName;
		this.icon = icon;
	}
}
