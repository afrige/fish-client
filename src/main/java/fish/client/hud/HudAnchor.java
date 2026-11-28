package fish.client.hud;

public enum HudAnchor {
	TOP_LEFT(0, 0), TOP_CENTER(1, 0), TOP_RIGHT(2, 0),
	MIDDLE_LEFT(0, 1), CENTER(1, 1), MIDDLE_RIGHT(2, 1),
	BOTTOM_LEFT(0, 2), BOTTOM_CENTER(1, 2), BOTTOM_RIGHT(2, 2);

	public final int col;
	public final int row;

	HudAnchor(int col, int row) {
		this.col = col;
		this.row = row;
	}

	public static HudAnchor of(int col, int row) {
		for (HudAnchor a : values()) {
			if (a.col == col && a.row == row) {
				return a;
			}
		}
		return TOP_LEFT;
	}

	/** Absolute x of an element of width {@code w} at anchor offset {@code offset}. */
	public float resolveX(float offset, float w, float screenW) {
		return switch (col) {
			case 0 -> offset;
			case 1 -> (screenW - w) / 2f + offset;
			default -> screenW - w - offset;
		};
	}

	public float resolveY(float offset, float h, float screenH) {
		return switch (row) {
			case 0 -> offset;
			case 1 -> (screenH - h) / 2f + offset;
			default -> screenH - h - offset;
		};
	}

	/** Picks the anchor for a box by which third of the screen its center lies in. */
	public static HudAnchor nearest(float x, float y, float w, float h, float screenW, float screenH) {
		float cx = x + w / 2f;
		float cy = y + h / 2f;
		int col = cx < screenW / 3f ? 0 : cx > screenW * 2f / 3f ? 2 : 1;
		int row = cy < screenH / 3f ? 0 : cy > screenH * 2f / 3f ? 2 : 1;
		return of(col, row);
	}

	public float offsetX(float x, float w, float screenW) {
		return switch (col) {
			case 0 -> x;
			case 1 -> x - (screenW - w) / 2f;
			default -> screenW - w - x;
		};
	}

	public float offsetY(float y, float h, float screenH) {
		return switch (row) {
			case 0 -> y;
			case 1 -> y - (screenH - h) / 2f;
			default -> screenH - h - y;
		};
	}
}
