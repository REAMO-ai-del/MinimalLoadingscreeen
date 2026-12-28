package com.minimalloadingscreen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.MessageScreen;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.gui.screen.ReconfiguringScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.util.Identifier;

/**
 * Keeps one still picture of the last frame before a loading screen opened. The
 * old screen object is not reused, so none of its buttons can fire twice.
 */
public final class LoadingBackdrop {
	private static final Identifier TEXTURE_ID = Identifier.of(MinimalLoadingScreen.MOD_ID, "backdrop");
	private static int width;
	private static int height;
	private static boolean ready;
	private static boolean pending;
	private static int generation;
	private static int idleTicks;

	/** Counters read by the in-game test to prove the hooks actually run. */
	public static int loadingScreenFrames;
	public static int overlayFrames;
	/** True while a menu is drawn under a loading overlay; keeps it unblurred. */
	public static boolean suppressBlur;

	private LoadingBackdrop() {
	}

	public static boolean isLoadingScreen(Screen screen) {
		return screen instanceof LevelLoadingScreen
				|| screen instanceof ConnectScreen
				|| screen instanceof ProgressScreen
				|| screen instanceof ReconfiguringScreen
				|| screen instanceof MessageScreen;
	}

	/** Called before the client swaps screens, while the last frame is still in the framebuffer. */
	public static void onScreenChange(MinecraftClient client, Screen next) {
		if (!MinimalLoadingScreen.config().enabled) return;
		if (next != null && !isLoadingScreen(next)) {
			release(client);
			return;
		}
		if (next == null || ready || pending || !client.isFinishedLoading()
				|| client.getOverlay() != null || isLoadingScreen(client.currentScreen)) {
			return;
		}

		pending = true;
		int requested = ++generation;
		ScreenshotRecorder.takeScreenshot(client.getFramebuffer(), image -> accept(client, image, requested));
	}

	private static void accept(MinecraftClient client, NativeImage image, int requested) {
		if (requested != generation) {
			image.close();
			return;
		}
		pending = false;
		width = image.getWidth();
		height = image.getHeight();
		// The texture owns the image and closes it when destroyed.
		client.getTextureManager().registerTexture(TEXTURE_ID,
				new NativeImageBackedTexture(() -> "MinimalLoadingScreen backdrop", image));
		ready = true;
	}

	/** Draws the snapshot stretched to the window. Returns false if there is none yet. */
	public static boolean draw(DrawContext context) {
		if (!ready) return false;
		context.drawTexture(RenderPipelines.GUI_TEXTURED, TEXTURE_ID, 0, 0, 0.0F, 0.0F,
				context.getScaledWindowWidth(), context.getScaledWindowHeight(),
				width, height, width, height);
		return true;
	}

	/** Frees the snapshot shortly after loading ends. */
	public static void tick(MinecraftClient client) {
		if (!ready && !pending) return;
		if (isLoadingScreen(client.currentScreen) || client.getOverlay() != null) {
			idleTicks = 0;
		} else if (++idleTicks >= 10) {
			release(client);
		}
	}

	private static void release(MinecraftClient client) {
		generation++;
		pending = false;
		idleTicks = 0;
		if (ready) {
			ready = false;
			client.getTextureManager().destroyTexture(TEXTURE_ID);
		}
	}
}
