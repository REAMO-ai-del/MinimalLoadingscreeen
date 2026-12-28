package com.minimalloadingscreen;

/** ARGB color math. */
public final class Colors {
	private Colors() {
	}

	public static int lerp(int from, int to, float t) {
		float k = Math.max(0.0F, Math.min(1.0F, t));
		int result = 0;
		for (int shift = 0; shift <= 24; shift += 8) {
			int a = (from >>> shift) & 0xFF;
			int b = (to >>> shift) & 0xFF;
			result |= Math.round(a + (b - a) * k) << shift;
		}
		return result;
	}
}
