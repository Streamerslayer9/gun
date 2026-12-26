package com.gunsmith;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class GunItem extends Item {
	public final GunType type;

	public GunItem(GunType type, Properties properties) {
		super(properties);
		this.type = type;
	}

	public static GunData data(ItemStack stack) {
		return stack.getOrDefault(ModContent.GUN_DATA, GunData.EMPTY);
	}

	public static void setData(ItemStack stack, GunData data) {
		stack.set(ModContent.GUN_DATA, data);
	}

	public int capacity(GunData data) {
		if (data.has(Attachment.EXTENDED_MAG)) return Math.round(type.magazine * 1.5f);
		if (data.has(Attachment.DRUM_MAG)) return type.magazine * 2;
		return type.magazine;
	}

	public int reloadTicks(GunData data) {
		float time = type.reloadTicks;
		if (data.has(Attachment.DRUM_MAG)) time *= 1.3f;
		if (data.has(Attachment.QUICK_MAG)) time *= 0.7f;
		if (data.has(Attachment.LIGHT_STOCK)) time *= 0.85f;
		return Math.round(time);
	}

	public float damage(GunData data) {
		return data.has(Attachment.LONG_BARREL) ? type.damage * 1.15f : type.damage;
	}

	public double range(GunData data) {
		return data.has(Attachment.LONG_BARREL) ? type.range * 1.15 : type.range;
	}

	public float spread(GunData data, boolean aiming) {
		float spread = type.spread;
		if (data.has(Attachment.ANGLED_GRIP)) spread *= 0.8f;
		if (data.has(Attachment.HEAVY_STOCK)) spread *= 0.8f;
		if (aiming) {
			// Shotguns keep most of their spread when aiming.
			spread *= type.category == GunType.Category.SHOTGUN ? 0.75f : 0.4f;
			if (data.has(Attachment.SCOPE)) spread *= 0.4f;
		}
		return spread;
	}

	public float recoil(GunData data) {
		float recoil = type.recoil;
		if (data.has(Attachment.COMPENSATOR)) recoil *= 0.65f;
		if (data.has(Attachment.VERTICAL_GRIP)) recoil *= 0.75f;
		if (data.has(Attachment.HEAVY_STOCK)) recoil *= 0.8f;
		return recoil;
	}

	/** Stops the item from bobbing every time the ammo count changes. */
	@Override
	public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
		return false;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
		GunData data = data(stack);
		lines.add(Component.literal("Ammo: " + data.ammo() + "/" + capacity(data) + " " + data.type().displayName)
				.withStyle(ChatFormatting.GRAY));
		lines.add(Component.literal("Damage: " + damage(data) + (type.pellets > 1 ? " x" + type.pellets : "")
				+ (type.automatic ? "  Full auto" : "  Semi auto")).withStyle(ChatFormatting.DARK_GRAY));
		for (Attachment.Slot slot : Attachment.Slot.values()) {
			Attachment part = data.part(slot);
			if (part != null) lines.add(Component.literal("+ " + part.displayName).withStyle(ChatFormatting.BLUE));
		}
	}
}
