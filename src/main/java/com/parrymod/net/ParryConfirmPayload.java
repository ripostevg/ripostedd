package com.parrymod.net;

import com.parrymod.ParryMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Клиент → сервер: «я нажал клавишу парирования в окне». */
public record ParryConfirmPayload() implements CustomPayload {
	public static final Id<ParryConfirmPayload> ID = new Id<>(Identifier.of(ParryMod.MOD_ID, "parry_confirm"));
	public static final PacketCodec<RegistryByteBuf, ParryConfirmPayload> CODEC = PacketCodec.unit(new ParryConfirmPayload());

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
