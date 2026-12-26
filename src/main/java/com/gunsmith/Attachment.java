package com.gunsmith;

import java.util.Locale;

public enum Attachment {
	EXTENDED_MAG("extended_mag", "Extended Magazine", Slot.MAGAZINE, "+50% capacity"),
	DRUM_MAG("drum_mag", "Drum Magazine", Slot.MAGAZINE, "+100% capacity, slower reload"),
	QUICK_MAG("quick_mag", "Quickdraw Magazine", Slot.MAGAZINE, "30% faster reload"),
	RED_DOT("red_dot", "Red Dot Sight", Slot.SIGHT, "Light zoom"),
	HOLO("holo_sight", "Holographic Sight", Slot.SIGHT, "Medium zoom"),
	SCOPE("scope", "4x Scope", Slot.SIGHT, "4x zoom, tighter aim"),
	SUPPRESSOR("suppressor", "Suppressor", Slot.BARREL, "Quiet shots"),
	LONG_BARREL("long_barrel", "Long Barrel", Slot.BARREL, "+15% damage and range"),
	COMPENSATOR("compensator", "Compensator", Slot.BARREL, "-35% recoil"),
	VERTICAL_GRIP("vertical_grip", "Vertical Grip", Slot.GRIP, "-25% recoil"),
	ANGLED_GRIP("angled_grip", "Angled Grip", Slot.GRIP, "-20% spread"),
	LIGHT_STOCK("light_stock", "Light Stock", Slot.STOCK, "15% faster reload"),
	HEAVY_STOCK("heavy_stock", "Heavy Stock", Slot.STOCK, "-20% spread and recoil");

	public enum Slot {
		MAGAZINE, SIGHT, BARREL, GRIP, STOCK;

		public String key() {
			return name().toLowerCase(Locale.ROOT);
		}
	}

	public final String id;
	public final String displayName;
	public final Slot slot;
	public final String description;

	Attachment(String id, String displayName, Slot slot, String description) {
		this.id = id;
		this.displayName = displayName;
		this.slot = slot;
		this.description = description;
	}

	public boolean fits(GunType gun) {
		boolean pistol = gun.category == GunType.Category.PISTOL;
		boolean shotgun = gun.category == GunType.Category.SHOTGUN;
		return switch (this) {
			case DRUM_MAG -> !pistol;
			case SCOPE -> !pistol && !shotgun;
			case VERTICAL_GRIP, ANGLED_GRIP, LIGHT_STOCK, HEAVY_STOCK -> !pistol;
			default -> true;
		};
	}

	public static Attachment byId(String id) {
		for (Attachment a : values()) {
			if (a.id.equals(id)) return a;
		}
		return null;
	}
}
