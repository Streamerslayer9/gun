package com.gunsmith;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.ResourceLocation;

public class Gunsmith implements ModInitializer {
	public static final String MOD_ID = "gunsmith";

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModContent.register();
		PayloadTypeRegistry.playC2S().register(GunActionPayload.TYPE, GunActionPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(GunActionPayload.TYPE,
				(payload, context) -> GunLogic.handle(context.player(), payload.action()));
		ServerTickEvents.END_SERVER_TICK.register(GunLogic::tick);
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> GunLogic.forget(handler.player.getUUID()));
	}
}
