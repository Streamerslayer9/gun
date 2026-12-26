package com.gunsmith.mixin;

import com.gunsmith.client.GunsmithClient;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The gun HUD draws its own crosshair. */
@Mixin(Gui.class)
public class GuiMixin {
	@Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
	private void gunsmith$hideCrosshair(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
		if (GunsmithClient.holdingGun()) ci.cancel();
	}
}
