package com.minimalloadingscreen.mixin;

import com.minimalloadingscreen.LoadingBackdrop;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
abstract class MinecraftClientMixin {
	@Inject(method = "setScreen", at = @At("HEAD"))
	private void minimalloadingscreen$captureBackdrop(Screen screen, CallbackInfo ci) {
		LoadingBackdrop.onScreenChange((MinecraftClient) (Object) this, screen);
	}
}
