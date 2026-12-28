package com.minimalloadingscreen;

/**
 * Eases the drawn value toward the real one. It never goes past the real value,
 * so the bar cannot show progress that has not happened.
 */
public final class ProgressSmoother {
	private Object source;
	private float shown;
	private long lastNanos;

	public float update(Object newSource, float real, long nowNanos) {
		float target = Math.max(0.0F, Math.min(1.0F, real));
		boolean restart = newSource != source || target < shown - 0.01F;
		float seconds = restart ? 0.0F : Math.min(0.25F, (nowNanos - lastNanos) / 1.0e9F);
		if (restart) {
			source = newSource;
			shown = 0.0F;
			seconds = 1.0F / 60.0F;
		}
		lastNanos = nowNanos;
		if (target >= 1.0F) {
			shown = 1.0F;
		} else if (target > shown) {
			shown += (target - shown) * (float) (1.0 - Math.exp(-12.0 * seconds));
		}
		return shown;
	}

	public void reset() {
		source = null;
		shown = 0.0F;
	}
}
