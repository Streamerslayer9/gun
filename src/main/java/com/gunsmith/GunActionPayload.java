package com.gunsmith;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server request. The server validates everything; no damage or positions are sent. */
public record GunActionPayload(int action) implements CustomPacketPayload {
	public static final int FIRE_HIP = 0;
	public static final int FIRE_AIMED = 1;
	public static final int RELOAD = 2;
	public static final int SWITCH_AMMO = 3;
	public static final int CYCLE_RETICLE = 4;

	public static final Type<GunActionPayload> TYPE = new Type<>(Gunsmith.id("gun_action"));
	public static final StreamCodec<RegistryFriendlyByteBuf, GunActionPayload> CODEC =
			StreamCodec.composite(ByteBufCodecs.VAR_INT, GunActionPayload::action, GunActionPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
