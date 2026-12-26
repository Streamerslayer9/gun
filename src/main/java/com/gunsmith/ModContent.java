package com.gunsmith;

import java.util.EnumMap;
import java.util.Map;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModContent {
	// The component must be registered before the gun items that use it.
	public static final DataComponentType<GunData> GUN_DATA = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE, Gunsmith.id("gun_data"),
			DataComponentType.<GunData>builder().persistent(GunData.CODEC).networkSynchronized(GunData.STREAM_CODEC).build());

	public static final Map<GunType, GunItem> GUNS = new EnumMap<>(GunType.class);
	public static final Map<AmmoType, Item> AMMO = new EnumMap<>(AmmoType.class);
	public static final Map<Attachment, Item> ATTACHMENTS = new EnumMap<>(Attachment.class);

	static {
		for (GunType type : GunType.values()) {
			GUNS.put(type, item(type.id, new GunItem(type,
					new Item.Properties().stacksTo(1).component(GUN_DATA, GunData.EMPTY))));
		}
		for (AmmoType type : AmmoType.values()) {
			AMMO.put(type, item(type.id, new Item(new Item.Properties())));
		}
		for (Attachment attachment : Attachment.values()) {
			ATTACHMENTS.put(attachment, item(attachment.id, new Item(new Item.Properties().stacksTo(16))));
		}
	}

	public static final Block GUNSMITH_TABLE = Registry.register(BuiltInRegistries.BLOCK, Gunsmith.id("gunsmith_table"),
			new GunsmithTableBlock(BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.METAL).noOcclusion()));
	public static final Item GUNSMITH_TABLE_ITEM = item("gunsmith_table", new BlockItem(GUNSMITH_TABLE, new Item.Properties()));

	public static final MenuType<GunsmithMenu> GUNSMITH_MENU = Registry.register(BuiltInRegistries.MENU,
			Gunsmith.id("gunsmith"), new MenuType<>(GunsmithMenu::new, FeatureFlags.VANILLA_FLAGS));

	public static final ResourceKey<DamageType> BULLET = ResourceKey.create(Registries.DAMAGE_TYPE, Gunsmith.id("bullet"));
	public static final ResourceKey<DamageType> PIERCING = ResourceKey.create(Registries.DAMAGE_TYPE, Gunsmith.id("piercing_bullet"));

	private static <T extends Item> T item(String name, T item) {
		return Registry.register(BuiltInRegistries.ITEM, Gunsmith.id(name), item);
	}

	public static void register() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Gunsmith.id("main"), FabricItemGroup.builder()
				.title(Component.translatable("itemGroup.gunsmith"))
				.icon(() -> new ItemStack(GUNS.get(GunType.RANGER)))
				.displayItems((params, output) -> {
					output.accept(GUNSMITH_TABLE_ITEM);
					GUNS.values().forEach(output::accept);
					AMMO.values().forEach(output::accept);
					ATTACHMENTS.values().forEach(output::accept);
				})
				.build());
	}
}
