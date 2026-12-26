package com.gunsmith.client;

import com.gunsmith.Attachment;
import com.gunsmith.GunActionPayload;
import com.gunsmith.GunData;
import com.gunsmith.GunItem;
import com.gunsmith.Gunsmith;
import com.gunsmith.ModContent;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.ItemProperties;
import org.lwjgl.glfw.GLFW;

public class GunsmithClient implements ClientModInitializer {
	public static boolean aiming;
	private static boolean triggerWasDown;
	private static int cooldown;

	@Override
	public void onInitializeClient() {
		KeyMapping reload = key("reload", GLFW.GLFW_KEY_R);
		KeyMapping ammo = key("switch_ammo", GLFW.GLFW_KEY_V);
		KeyMapping reticle = key("cycle_reticle", GLFW.GLFW_KEY_B);

		MenuScreens.register(ModContent.GUNSMITH_MENU, GunsmithScreen::new);
		HudRenderCallback.EVENT.register(GunHud::render);
		ModelLoadingPlugin.register(context -> context.addModels(GunRenderer.partModels()));

		GunRenderer renderer = new GunRenderer();
		ModContent.GUNS.values().forEach(gun -> {
			BuiltinItemRendererRegistry.INSTANCE.register(gun, renderer);
			ItemProperties.register(gun, Gunsmith.id("aiming"), (stack, level, entity, seed) -> {
				LocalPlayer player = Minecraft.getInstance().player;
				return aiming && entity == player && player != null && stack == player.getMainHandItem() ? 1f : 0f;
			});
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (reload.consumeClick()) send(client, GunActionPayload.RELOAD);
			while (ammo.consumeClick()) send(client, GunActionPayload.SWITCH_AMMO);
			while (reticle.consumeClick()) send(client, GunActionPayload.CYCLE_RETICLE);
			tickTrigger(client);
		});
	}

	private static KeyMapping key(String name, int code) {
		return KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.gunsmith." + name, InputConstants.Type.KEYSYM, code, "category.gunsmith"));
	}

	public static boolean holdingGun() {
		LocalPlayer player = Minecraft.getInstance().player;
		return player != null && !player.isSpectator() && player.getMainHandItem().getItem() instanceof GunItem;
	}

	private static void send(Minecraft client, int action) {
		if (client.screen == null && holdingGun()) ClientPlayNetworking.send(new GunActionPayload(action));
	}

	private static void tickTrigger(Minecraft client) {
		boolean active = client.screen == null && holdingGun();
		aiming = active && client.options.keyUse.isDown();
		boolean trigger = active && client.options.keyAttack.isDown();
		if (cooldown > 0) cooldown--;

		if (trigger && cooldown == 0) {
			LocalPlayer player = client.player;
			GunItem gun = (GunItem) player.getMainHandItem().getItem();
			if (gun.type.automatic || !triggerWasDown) {
				GunData data = GunItem.data(player.getMainHandItem());
				send(client, aiming ? GunActionPayload.FIRE_AIMED : GunActionPayload.FIRE_HIP);
				cooldown = gun.type.fireDelay;
				if (data.ammo() > 0 && !player.getCooldowns().isOnCooldown(gun)) {
					float kick = gun.recoil(data) * (aiming ? 0.6f : 1f);
					player.setXRot(Math.max(-90f, player.getXRot() - kick));
					player.setYRot(player.getYRot() + (player.getRandom().nextFloat() - 0.5f) * kick * 0.6f);
				}
			}
		}
		triggerWasDown = trigger;
	}

	/** Field of view divisor for the current aim state. */
	public static double zoom() {
		if (!aiming || !holdingGun()) return 1.0;
		GunData data = GunItem.data(Minecraft.getInstance().player.getMainHandItem());
		if (data.has(Attachment.SCOPE)) return 4.0;
		if (data.has(Attachment.HOLO)) return 1.6;
		if (data.has(Attachment.RED_DOT)) return 1.35;
		return 1.2;
	}
}
