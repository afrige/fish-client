package fish.client.utils;

/** Frame-rate independent exponential animation towards a target value. */
public final class Animation {
	private float value;
	private float target;
	private long last = System.nanoTime();

	public Animation(float initial) {
		this.value = initial;
		this.target = initial;
	}

	public void setTarget(float target) {
		this.target = target;
	}

	public void snap(float v) {
		value = v;
		target = v;
	}

	/** @param speed roughly "1/seconds"; higher is faster */
	public float update(float speed) {
		long now = System.nanoTime();
		float dt = Math.min(0.1f, (now - last) / 1_000_000_000f);
		last = now;
		float k = 1f - (float) Math.exp(-speed * 10f * dt);
		value += (target - value) * k;
		if (Math.abs(target - value) < 0.001f) {
			value = target;
		}
		return value;
	}

	public float get() {
		return value;
	}

	public float target() {
		return target;
	}

	public static float easeOutCubic(float t) {
		float f = 1f - Math.max(0f, Math.min(1f, t));
		return 1f - f * f * f;
	}
}
