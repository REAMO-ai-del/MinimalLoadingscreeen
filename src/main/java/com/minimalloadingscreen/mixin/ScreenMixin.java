package com.minimalloadingscreen.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.minimalloadingscreen.BarRenderer;
import com.minimalloadingscreen.LoadingBackdrop;
import com.minimalloadingscreen.MinimalLoadingScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.world.ClientChunkLoadProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** World loading, saving, disconnecting and server connection screens. */
@Mixin(Screen.class)
abstract class ScreenMixin {
	@Shadow protected abstract void renderPanoramaBackground(DrawContext context, float delta);

	@WrapMethod(method = "renderWithTooltip")
	private void minimalloadingscreen$render(DrawContext context, int mouseX, int mouseY, float delta,
			Operation<Void> original) {
		Screen self = (Screen) (Object) this;
		if (!MinimalLoadingScreen.config().enabled || !LoadingBackdrop.isLoadingScreen(self)) {
			original.call(context, mouseX, mouseY, delta);
			return;
		}

		if (!LoadingBackdrop.draw(context) && MinecraftClient.getInstance().world == null) {
			renderPanoramaBackground(context, delta);
		}
		context.createNewRootLayer();
		// Keep vanilla's own safe buttons, such as Cancel or Disconnect.
		for (Element child : self.children()) {
			if (child instanceof PressableWidget button) {
				button.render(context, mouseX, mouseY, delta);
			}
		}

		float progress = BarRenderer.UNKNOWN;
		Object source = self;
		if (self instanceof LevelLoadingScreen) {
			ClientChunkLoadProgress chunks = ((LevelLoadingScreenAccessor) self).minimalloadingscreen$chunkProgress();
			if (chunks != null && chunks.hasProgress()) {
				progress = chunks.getLoadProgress();
				source = chunks;
			}
		} else if (self instanceof ProgressScreen) {
			int percent = ((ProgressScreenAccessor) self).minimalloadingscreen$percent();
			if (percent > 0) progress = percent / 100.0F;
		}

		LoadingBackdrop.loadingScreenFrames++;
		BarRenderer.draw(context, source, progress);
	}

	@Inject(method = "applyBlur", at = @At("HEAD"), cancellable = true)
	private void minimalloadingscreen$noBlur(DrawContext context, CallbackInfo ci) {
		if (LoadingBackdrop.suppressBlur) ci.cancel();
	}
}
