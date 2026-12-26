package com.gunsmith;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Immutable per-stack gun state, stored as an item data component. */
public record GunData(int ammo, String ammoType, Map<String, String> parts, int reticle) {
	public static final GunData EMPTY = new GunData(0, AmmoType.STANDARD.id, Map.of(), 0);

	public static final Codec<GunData> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.INT.fieldOf("ammo").forGetter(GunData::ammo),
			Codec.STRING.fieldOf("ammo_type").forGetter(GunData::ammoType),
			Codec.unboundedMap(Codec.STRING, Codec.STRING).fieldOf("parts").forGetter(GunData::parts),
			Codec.INT.fieldOf("reticle").forGetter(GunData::reticle)
	).apply(i, GunData::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, GunData> STREAM_CODEC =
			ByteBufCodecs.fromCodecWithRegistries(CODEC);

	public GunData {
		parts = Map.copyOf(parts);
	}

	public AmmoType type() {
		return AmmoType.byId(ammoType);
	}

	public Attachment part(Attachment.Slot slot) {
		String id = parts.get(slot.key());
		return id == null ? null : Attachment.byId(id);
	}

	public boolean has(Attachment attachment) {
		return part(attachment.slot) == attachment;
	}

	public GunData withAmmo(int newAmmo) {
		return new GunData(newAmmo, ammoType, parts, reticle);
	}

	public GunData withType(AmmoType type) {
		return new GunData(0, type.id, parts, reticle);
	}

	public GunData withReticle(int newReticle) {
		return new GunData(ammo, ammoType, parts, newReticle);
	}

	public GunData withPart(Attachment.Slot slot, Attachment attachment) {
		Map<String, String> copy = new HashMap<>(parts);
		if (attachment == null) copy.remove(slot.key());
		else copy.put(slot.key(), attachment.id);
		return new GunData(ammo, ammoType, copy, reticle);
	}
}
