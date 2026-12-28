package com.minimalloadingscreen.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.minimalloadingscreen.InteractionPolicy;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.gui.screen.Overlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Vanilla ignores the mouse while an overlay exists. If a future change moves
 * that check, require = 0 leaves vanilla's blocking in place instead of crashing.
 */
@Mixin(Mouse.class)
abstract class MouseMixin {
	@WrapOperation(method = {"onMouseButton", "onMouseScroll"},
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;getOverlay()Lnet/minecraft/client/gui/screen/Overlay;"),
			require = 0)
	private Overlay minimalloadingscreen$passThrough(MinecraftClient client, Operation<Overlay> original) {
		return InteractionPolicy.allows(client) ? null : original.call(client);
	}
}
