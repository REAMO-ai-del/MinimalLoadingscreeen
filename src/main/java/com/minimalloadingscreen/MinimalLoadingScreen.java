package com.minimalloadingscreen;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;

public final class MinimalLoadingScreen implements ClientModInitializer {
	public static final String MOD_ID = "minimalloadingscreen";

	private static ModConfig config = new ModConfig();

	@Override
	public void onInitializeClient() {
		config = ModConfig.load(FabricLoader.getInstance().getConfigDir().resolve(MOD_ID + ".properties"));
		ClientTickEvents.END_CLIENT_TICK.register(LoadingBackdrop::tick);
	}

	public static ModConfig config() {
		return config;
	}
}
