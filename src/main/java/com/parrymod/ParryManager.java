package com.parrymod;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Серверная логика парирования. Сервер — единственный, кто решает, отменять ли урон. */
public final class ParryManager {
	private static final class State {
		long windowEnd = -1;
		long cooldownEnd = 0;
		boolean confirmed = false;
	}

	private static final Map<UUID, State> STATES = new HashMap<>();

	private ParryManager() {}

	private static State state(ServerPlayerEntity player) {
		return STATES.computeIfAbsent(player.getUuid(), id -> new State());
	}

	private static long now(ServerPlayerEntity player) {
		return player.getServer().getTicks();
	}

	/** Игрок открыл окно (зажал ЛКМ+ПКМ). */
	public static void start(ServerPlayerEntity player) {
		State s = state(player);
		long now = now(player);
		if (now < s.cooldownEnd) return; // ещё перезаряжается
		s.windowEnd = now + ParryConfig.WINDOW_TICKS + ParryConfig.LATENCY_TOLERANCE_TICKS;
		s.cooldownEnd = now + ParryConfig.COOLDOWN_TICKS;
		s.confirmed = false;
	}

	/** Игрок нажал клавишу парирования. Засчитывается только внутри окна. */
	public static void confirm(ServerPlayerEntity player) {
		State s = state(player);
		if (now(player) <= s.windowEnd) {
			s.confirmed = true;
		}
	}

	/** Вызывается перед любым уроном по живому существу. false = урон отменён. */
	public static boolean allowDamage(LivingEntity entity, DamageSource source, float amount) {
		if (!(entity instanceof ServerPlayerEntity player)) return true;

		State s = STATES.get(player.getUuid());
		if (s == null || !s.confirmed || now(player) > s.windowEnd) return true;

		// Огонь и лава не парируются. Урон «из мира» (пустота, /kill) тоже.
		if (source.isIn(DamageTypeTags.IS_FIRE) || source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return true;
		}

		playEffects(player);
		return false;
	}

	private static void playEffects(ServerPlayerEntity player) {
		ServerWorld world = (ServerWorld) player.getWorld();
		double x = player.getX(), y = player.getY(), z = player.getZ();

		world.playSound(null, x, y, z, SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.PLAYERS, 1.0f, 1.0f);
		world.playSound(null, x, y, z, SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.PLAYERS, 0.4f, 1.7f);

		world.spawnParticles(ParticleTypes.CRIT, x, player.getBodyY(0.6), z, 25, 0.4, 0.4, 0.4, 0.3);
		world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, x, player.getBodyY(0.6), z, 15, 0.4, 0.4, 0.4, 0.2);
	}

	public static void remove(UUID id) {
		STATES.remove(id);
	}
}
