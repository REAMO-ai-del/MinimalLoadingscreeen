package com.minimalloadingscreen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class BarRenderer {
	/** Pass as progress when the game exposes no percentage. */
	public static final float UNKNOWN = -1.0F;
	private static final ProgressSmoother SMOOTHER = new ProgressSmoother();

	private BarRenderer() {
	}

	public static void draw(DrawContext context, Object source, float progress) {
		ModConfig config = MinimalLoadingScreen.config();
		if (!config.progressBar) return;

		MinecraftClient client = MinecraftClient.getInstance();
		int width = client.getWindow().getFramebufferWidth();
		int height = client.getWindow().getFramebufferHeight();
		float toRealPixels = 1.0F / (float) client.getWindow().getScaleFactor();
		long now = System.nanoTime();

		context.createNewRootLayer();
		context.getMatrices().pushMatrix();
		context.getMatrices().scale(toRealPixels, toRealPixels);

		int top = height - config.barHeight;
		context.fill(0, top, width, height, config.trackColor);

		if (progress < 0.0F) {
			// Indeterminate: a sliding segment that claims no percentage.
			SMOOTHER.reset();
			int segment = width / 4;
			float phase = (now % 1_600_000_000L) / 1_600_000_000.0F;
			int left = Math.round(phase * (width + segment)) - segment;
			gradient(context, config, Math.max(0, left), Math.min(width, left + segment), left, segment, top, height);
		} else {
			int filled = Math.round(SMOOTHER.update(source, progress, now) * width);
			gradient(context, config, 0, filled, 0, width, top, height);
		}

		context.getMatrices().popMatrix();
	}

	/** Horizontal gradient drawn as at most 160 solid slices. */
	private static void gradient(DrawContext context, ModConfig config, int from, int to,
			int origin, int span, int top, int bottom) {
		int step = Math.max(1, span / 160);
		for (int x = from; x < to; x += step) {
			int end = Math.min(to, x + step);
			float t = (x - origin) / (float) Math.max(1, span - 1);
			context.fill(x, top, end, bottom, Colors.lerp(config.startColor, config.endColor, t));
		}
	}
}
