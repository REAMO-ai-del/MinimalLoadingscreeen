package com.minimalloadingscreen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.option.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screen.option.ChatOptionsScreen;
import net.minecraft.client.gui.screen.option.ControlsOptionsScreen;
import net.minecraft.client.gui.screen.option.CreditsAndAttributionScreen;
import net.minecraft.client.gui.screen.option.MouseOptionsScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.option.SkinOptionsScreen;
import net.minecraft.client.gui.screen.option.SoundOptionsScreen;

/**
 * Decides when mouse input may pass through a resource reload. This is an allow
 * list: nothing that can start a world, connection or second reload is on it.
 */
public final class InteractionPolicy {
	private InteractionPolicy() {
	}

	public static boolean allows(MinecraftClient client) {
		ModConfig config = MinimalLoadingScreen.config();
		if (!config.enabled || !config.backgroundInteraction) return false;
		// Only in-game reloads, never the first startup load, never with a world open.
		if (!(client.getOverlay() instanceof ReloadOverlay overlay) || !overlay.minimalloadingscreen$isReload()) return false;
		if (client.world != null || client.isDemo()) return false;

		Screen screen = client.currentScreen;
		return screen instanceof TitleScreen
				|| screen instanceof OptionsScreen
				|| screen instanceof AccessibilityOptionsScreen
				|| screen instanceof ChatOptionsScreen
				|| screen instanceof ControlsOptionsScreen
				|| screen instanceof CreditsAndAttributionScreen
				|| screen instanceof MouseOptionsScreen
				|| screen instanceof SkinOptionsScreen
				|| screen instanceof SoundOptionsScreen;
	}
}
