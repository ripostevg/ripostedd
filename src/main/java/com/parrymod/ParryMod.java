package com.parrymod;

import com.parrymod.net.ParryConfirmPayload;
import com.parrymod.net.ParryStartPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class ParryMod implements ModInitializer {
	public static final String MOD_ID = "parrymod";

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.playC2S().register(ParryStartPayload.ID, ParryStartPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(ParryConfirmPayload.ID, ParryConfirmPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(ParryStartPayload.ID,
				(payload, context) -> ParryManager.start(context.player()));
		ServerPlayNetworking.registerGlobalReceiver(ParryConfirmPayload.ID,
				(payload, context) -> ParryManager.confirm(context.player()));

		ServerLivingEntityEvents.ALLOW_DAMAGE.register(ParryManager::allowDamage);

		ServerPlayConnectionEvents.DISCONNECT.register(
				(handler, server) -> ParryManager.remove(handler.getPlayer().getUuid()));
	}
}
