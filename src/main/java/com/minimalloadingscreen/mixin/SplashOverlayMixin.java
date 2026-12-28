package com.minimalloadingscreen.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.minimalloadingscreen.BarRenderer;
import com.minimalloadingscreen.LoadingBackdrop;
import com.minimalloadingscreen.MinimalLoadingScreen;
import com.minimalloadingscreen.ReloadOverlay;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.resource.ResourceReload;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Startup and resource-pack reloads. Vanilla's render method still runs, because
 * it also finishes the reload, but it draws into a context that is thrown away.
 */
@Mixin(SplashOverlay.class)
abstract class SplashOverlayMixin implements ReloadOverlay {
	@Shadow @Final private MinecraftClient client;
	@Shadow @Final private ResourceReload reload;
	@Shadow @Final private boolean reloading;

	@Override
	public boolean minimalloadingscreen$isReload() {
		return reloading;
	}

	@WrapMethod(method = "render")
	private void minimalloadingscreen$render(DrawContext context, int mouseX, int mouseY, float delta,
			Operation<Void> original) {
		if (!MinimalLoadingScreen.config().enabled) {
			original.call(context, mouseX, mouseY, delta);
			return;
		}

		DrawContext discarded = new DrawContext(client, new GuiRenderState(), mouseX, mouseY);
		original.call(discarded, mouseX, mouseY, delta);

		boolean complete = reload.isComplete();
		Screen screen = client.currentScreen;
		// Menus cannot be drawn during the first load until fonts and textures exist.
		if (screen != null && (reloading || complete)) {
			LoadingBackdrop.suppressBlur = true;
			try {
				screen.renderWithTooltip(context, mouseX, mouseY, delta);
			} finally {
				LoadingBackdrop.suppressBlur = false;
			}
		} else if (!reloading) {
			// First startup: no earlier screen exists yet.
			context.fill(0, 0, context.getScaledWindowWidth(), context.getScaledWindowHeight(), 0xFF000000);
		}

		LoadingBackdrop.overlayFrames++;
		BarRenderer.draw(context, reload, complete ? 1.0F : reload.getProgress());
	}
}
