package fish.client.notifications;

import fish.client.utils.Animation;

public final class Notification {
	public enum Type {
		INFO(0xFF00B4FF, "i"), SUCCESS(0xFF3DDC84, "\u2714"), WARNING(0xFFFFB020, "!"), ERROR(0xFFFF4D5E, "\u2716"), MODULE_ON(0xFF3DDC84, "\u25CF"), MODULE_OFF(0xFFFF4D5E, "\u25CB");

		public final int color;
		public final String icon;

		Type(int color, String icon) {
			this.color = color;
			this.icon = icon;
		}
	}

	final String title;
	final String message;
	final Type type;
	final long durationMs;
	final long created = System.currentTimeMillis();
	final Animation slide = new Animation(0f);
	final Animation y = new Animation(-1f);

	Notification(String title, String message, Type type, long durationMs) {
		this.title = title;
		this.message = message;
		this.type = type;
		this.durationMs = durationMs;
	}

	long age() {
		return System.currentTimeMillis() - created;
	}

	boolean expired() {
		return age() > durationMs;
	}
}
