package com.gunsmith.mixin;

import com.gunsmith.client.GunsmithClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Left click fires the gun instead of punching or mining. */
@Mixin(Minecraft.class)
public class MinecraftMixin {
	@Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
	private void gunsmith$noPunch(CallbackInfoReturnable<Boolean> cir) {
		if (GunsmithClient.holdingGun()) cir.setReturnValue(false);
	}

	@Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
	private void gunsmith$noMining(boolean leftClick, CallbackInfo ci) {
		if (GunsmithClient.holdingGun()) ci.cancel();
	}
}
