package com.parrymod.net;

import com.parrymod.ParryMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Клиент → сервер: «я открыл окно парирования». */
public record ParryStartPayload() implements CustomPayload {
	public static final Id<ParryStartPayload> ID = new Id<>(Identifier.of(ParryMod.MOD_ID, "parry_start"));
	public static final PacketCodec<RegistryByteBuf, ParryStartPayload> CODEC = PacketCodec.unit(new ParryStartPayload());

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
