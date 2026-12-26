package com.gunsmith;

/** All ten guns and their base stats. Delays and reload times are in ticks (20 = 1 second). */
public enum GunType {
	// id, name, class, damage (per pellet), fireDelay, magazine, reload, spread(deg), pellets, range, recoil(deg), automatic
	P9("p9_pistol", "P9 Pistol", Category.PISTOL, 5f, 5, 15, 26, 1.6f, 1, 48, 1.6f, false),
	MAGNUM("magnum", ".50 Magnum", Category.PISTOL, 11f, 14, 7, 40, 1.0f, 1, 64, 5.0f, false),
	WASP("wasp_smg", "Wasp SMG", Category.SMG, 3.5f, 2, 30, 34, 3.2f, 1, 40, 0.8f, true),
	VECTOR("viper_smg", "Viper SMG", Category.SMG, 3f, 1, 25, 36, 4.0f, 1, 36, 0.6f, true),
	RANGER("ranger_ar", "Ranger AR", Category.AR, 5.5f, 3, 30, 44, 1.6f, 1, 96, 1.1f, true),
	BULWARK("bulwark_ar", "Bulwark AR", Category.AR, 7f, 4, 25, 48, 1.4f, 1, 112, 1.7f, true),
	PUMP("breacher_shotgun", "Breacher Pump Shotgun", Category.SHOTGUN, 3f, 18, 6, 55, 6.5f, 8, 28, 6.0f, false),
	AUTO_SHOTGUN("riot_shotgun", "Riot Auto Shotgun", Category.SHOTGUN, 2.5f, 7, 8, 60, 7.5f, 7, 24, 3.5f, true),
	HAMMER("hammer_lmg", "Hammer LMG", Category.LMG, 5.5f, 3, 75, 90, 2.8f, 1, 96, 1.0f, true),
	REAPER("reaper_lmg", "Reaper LMG", Category.LMG, 6.5f, 4, 100, 110, 3.0f, 1, 112, 1.3f, true);

	public enum Category { PISTOL, SMG, AR, SHOTGUN, LMG }

	public final String id;
	public final String displayName;
	public final Category category;
	public final float damage;
	public final int fireDelay;
	public final int magazine;
	public final int reloadTicks;
	public final float spread;
	public final int pellets;
	public final int range;
	public final float recoil;
	public final boolean automatic;

	GunType(String id, String displayName, Category category, float damage, int fireDelay, int magazine,
			int reloadTicks, float spread, int pellets, int range, float recoil, boolean automatic) {
		this.id = id;
		this.displayName = displayName;
		this.category = category;
		this.damage = damage;
		this.fireDelay = fireDelay;
		this.magazine = magazine;
		this.reloadTicks = reloadTicks;
		this.spread = spread;
		this.pellets = pellets;
		this.range = range;
		this.recoil = recoil;
		this.automatic = automatic;
	}
}
