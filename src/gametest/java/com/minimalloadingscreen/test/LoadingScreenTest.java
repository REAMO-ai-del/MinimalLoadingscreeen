package com.minimalloadingscreen.test;

import com.minimalloadingscreen.LoadingBackdrop;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.client.gui.screen.TitleScreen;

/** Runs the real game: resource reload, world creation, loading screen and disconnect. */
public class LoadingScreenTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		context.waitForScreen(TitleScreen.class);
		context.takeScreenshot("1-title");

		context.runOnClient(client -> client.reloadResources());
		context.waitFor(client -> client.getOverlay() instanceof SplashOverlay);
		context.waitTick();
		context.takeScreenshot("2-resource-reload");
		context.waitFor(client -> client.getOverlay() == null, 2400);
		check(LoadingBackdrop.overlayFrames > 0, "overlay hook never ran");

		context.setScreen(() -> new ProgressScreen(false));
		context.waitTicks(10);
		context.takeScreenshot("3-loading-screen-over-title");
		context.setScreen(TitleScreen::new);
		context.waitTicks(20);

		int before = LoadingBackdrop.loadingScreenFrames;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getClientWorld().waitForChunksRender();
			context.takeScreenshot("4-in-world");
		}
		check(LoadingBackdrop.loadingScreenFrames > before, "loading screen hook never ran");
		context.takeScreenshot("5-after-disconnect");
	}

	private static void check(boolean condition, String message) {
		if (!condition) throw new AssertionError(message);
	}
}
