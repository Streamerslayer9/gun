package com.gunsmith;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The table has no storage of its own. It crafts from the player's inventory and
 * modifies the held gun through menu buttons, so nothing can be lost or duplicated.
 */
public class GunsmithMenu extends AbstractContainerMenu {
	public static final int INSTALL_BASE = 80;
	public static final int REMOVE_BASE = 110;

	private final ContainerLevelAccess access;

	public GunsmithMenu(int id, Inventory inventory) {
		this(id, inventory, ContainerLevelAccess.NULL);
	}

	public GunsmithMenu(int id, Inventory inventory, ContainerLevelAccess access) {
		super(ModContent.GUNSMITH_MENU, id);
		this.access = access;
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				addSlot(new Slot(inventory, col + row * 9 + 9, 48 + col * 18, 154 + row * 18));
			}
		}
		for (int col = 0; col < 9; col++) {
			addSlot(new Slot(inventory, col, 48 + col * 18, 212));
		}
	}

	@Override
	public boolean clickMenuButton(Player player, int button) {
		if (!(player instanceof ServerPlayer serverPlayer) || button < 0) return false;
		if (button < GunsmithRecipes.ALL.size()) return craft(serverPlayer, GunsmithRecipes.ALL.get(button));
		int install = button - INSTALL_BASE;
		if (install >= 0 && install < Attachment.values().length) {
			Attachment attachment = Attachment.values()[install];
			return modify(serverPlayer, attachment.slot, attachment);
		}
		int remove = button - REMOVE_BASE;
		if (remove >= 0 && remove < Attachment.Slot.values().length) {
			return modify(serverPlayer, Attachment.Slot.values()[remove], null);
		}
		return false;
	}

	private boolean craft(ServerPlayer player, GunsmithRecipes.Recipe recipe) {
		if (!player.isCreative()) {
			for (GunsmithRecipes.Cost cost : recipe.costs()) {
				if (GunLogic.count(player, cost.item()) < cost.count()) return false;
			}
			for (GunsmithRecipes.Cost cost : recipe.costs()) {
				GunLogic.take(player, cost.item(), cost.count());
			}
		}
		player.getInventory().placeItemBackInInventory(new ItemStack(recipe.result(), recipe.count()));
		click(player);
		broadcastChanges();
		return true;
	}

	/** Installs the attachment in the slot, or empties the slot when it is null. */
	private boolean modify(ServerPlayer player, Attachment.Slot slot, Attachment attachment) {
		ItemStack stack = player.getMainHandItem();
		if (!(stack.getItem() instanceof GunItem gun)) return false;
		GunData data = GunItem.data(stack);
		Attachment old = data.part(slot);
		if (old == attachment) return false;
		if (attachment != null) {
			if (!attachment.fits(gun.type)) return false;
			if (!player.isCreative() && GunLogic.take(player, ModContent.ATTACHMENTS.get(attachment), 1) != 1) return false;
		}
		GunData updated = data.withPart(slot, attachment);
		int excess = updated.ammo() - gun.capacity(updated);
		if (excess > 0) {
			updated = updated.withAmmo(gun.capacity(updated));
			GunLogic.giveAmmo(player, updated.type(), excess);
		}
		GunItem.setData(stack, updated);
		if (old != null && !player.isCreative()) {
			player.getInventory().placeItemBackInInventory(new ItemStack(ModContent.ATTACHMENTS.get(old)));
		}
		click(player);
		broadcastChanges();
		return true;
	}

	private void click(ServerPlayer player) {
		player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.7f, 1.2f);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = slots.get(index);
		if (!slot.hasItem()) return ItemStack.EMPTY;
		ItemStack stack = slot.getItem();
		ItemStack original = stack.copy();
		boolean moved = index < 27 ? moveItemStackTo(stack, 27, 36, false) : moveItemStackTo(stack, 0, 27, false);
		if (!moved) return ItemStack.EMPTY;
		if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
		else slot.setChanged();
		return original;
	}

	@Override
	public boolean stillValid(Player player) {
		return stillValid(access, player, ModContent.GUNSMITH_TABLE);
	}
}
