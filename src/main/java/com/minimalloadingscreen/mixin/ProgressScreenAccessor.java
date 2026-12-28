package com.minimalloadingscreen.mixin;

import net.minecraft.client.gui.screen.ProgressScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ProgressScreen.class)
public interface ProgressScreenAccessor {
	@Accessor("progress")
	int minimalloadingscreen$percent();
}
