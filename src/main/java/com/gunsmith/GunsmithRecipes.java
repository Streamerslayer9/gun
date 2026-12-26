package com.gunsmith;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Every Gunsmith Table recipe. Edit the costs here. */
public final class GunsmithRecipes {
	public enum Group { GUNS, AMMO, PARTS }

	public record Cost(Item item, int count) {}

	public record Recipe(Group group, Item result, int count, List<Cost> costs) {}

	public static final List<Recipe> ALL = new ArrayList<>();

	static {
		gun(GunType.P9, 8, 0, 2, 0);
		gun(GunType.MAGNUM, 14, 2, 2, 0);
		gun(GunType.WASP, 16, 0, 6, 0);
		gun(GunType.VECTOR, 18, 2, 6, 0);
		gun(GunType.RANGER, 24, 4, 6, 0);
		gun(GunType.BULWARK, 28, 4, 8, 1);
		gun(GunType.PUMP, 20, 0, 4, 0);
		gun(GunType.AUTO_SHOTGUN, 28, 4, 8, 1);
		gun(GunType.HAMMER, 40, 6, 12, 1);
		gun(GunType.REAPER, 48, 8, 16, 2);

		ammo(AmmoType.STANDARD, 24, new Cost(Items.COPPER_INGOT, 2), new Cost(Items.GUNPOWDER, 1));
		ammo(AmmoType.INCENDIARY, 16, new Cost(Items.COPPER_INGOT, 2), new Cost(Items.GUNPOWDER, 1), new Cost(Items.BLAZE_POWDER, 1));
		ammo(AmmoType.ARMOR_PIERCING, 16, new Cost(Items.IRON_INGOT, 3), new Cost(Items.GUNPOWDER, 2));
		ammo(AmmoType.EXPLOSIVE, 8, new Cost(Items.IRON_INGOT, 2), new Cost(Items.GUNPOWDER, 4));

		part(Attachment.EXTENDED_MAG, new Cost(Items.IRON_INGOT, 4));
		part(Attachment.DRUM_MAG, new Cost(Items.IRON_INGOT, 10), new Cost(Items.REDSTONE, 2));
		part(Attachment.QUICK_MAG, new Cost(Items.IRON_INGOT, 3), new Cost(Items.LEATHER, 2));
		part(Attachment.RED_DOT, new Cost(Items.IRON_INGOT, 2), new Cost(Items.GLASS_PANE, 1), new Cost(Items.REDSTONE, 1));
		part(Attachment.HOLO, new Cost(Items.IRON_INGOT, 3), new Cost(Items.GLASS_PANE, 2), new Cost(Items.REDSTONE, 3));
		part(Attachment.SCOPE, new Cost(Items.IRON_INGOT, 4), new Cost(Items.SPYGLASS, 1));
		part(Attachment.SUPPRESSOR, new Cost(Items.IRON_INGOT, 5), new Cost(Items.WHITE_WOOL, 2));
		part(Attachment.LONG_BARREL, new Cost(Items.IRON_INGOT, 6));
		part(Attachment.COMPENSATOR, new Cost(Items.IRON_INGOT, 4), new Cost(Items.COPPER_INGOT, 2));
		part(Attachment.VERTICAL_GRIP, new Cost(Items.IRON_INGOT, 2), new Cost(Items.LEATHER, 1));
		part(Attachment.ANGLED_GRIP, new Cost(Items.IRON_INGOT, 2), new Cost(Items.STICK, 2));
		part(Attachment.LIGHT_STOCK, new Cost(Items.IRON_INGOT, 3), new Cost(Items.OAK_PLANKS, 2));
		part(Attachment.HEAVY_STOCK, new Cost(Items.IRON_INGOT, 6), new Cost(Items.OAK_PLANKS, 4));
	}

	private static void gun(GunType type, int iron, int gold, int planks, int diamond) {
		List<Cost> costs = new ArrayList<>();
		costs.add(new Cost(Items.IRON_INGOT, iron));
		if (gold > 0) costs.add(new Cost(Items.GOLD_INGOT, gold));
		if (planks > 0) costs.add(new Cost(Items.OAK_PLANKS, planks));
		if (diamond > 0) costs.add(new Cost(Items.DIAMOND, diamond));
		ALL.add(new Recipe(Group.GUNS, ModContent.GUNS.get(type), 1, costs));
	}

	private static void ammo(AmmoType type, int count, Cost... costs) {
		ALL.add(new Recipe(Group.AMMO, ModContent.AMMO.get(type), count, List.of(costs)));
	}

	private static void part(Attachment attachment, Cost... costs) {
		ALL.add(new Recipe(Group.PARTS, ModContent.ATTACHMENTS.get(attachment), 1, List.of(costs)));
	}
}
