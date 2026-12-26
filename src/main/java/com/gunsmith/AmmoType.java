package com.gunsmith;

public enum AmmoType {
	STANDARD("standard_ammo", "Standard Rounds", 0xFFE0C060),
	INCENDIARY("incendiary_ammo", "Fire Rounds", 0xFFFF7020),
	ARMOR_PIERCING("ap_ammo", "Armor-Piercing Rounds", 0xFF60C0FF),
	EXPLOSIVE("explosive_ammo", "Explosive Rounds", 0xFFFF4040);

	public final String id;
	public final String displayName;
	public final int color;

	AmmoType(String id, String displayName, int color) {
		this.id = id;
		this.displayName = displayName;
		this.color = color;
	}

	public static AmmoType byId(String id) {
		for (AmmoType type : values()) {
			if (type.id.equals(id)) return type;
		}
		return STANDARD;
	}
}
