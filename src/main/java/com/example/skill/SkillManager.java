package com.example.skill;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class SkillManager {
	private static final int PASSIVE_EFFECT_DURATION = 220;
	private static final int ADRENALINE_TRIGGER_HEALTH = 2;
	private static final int ADRENALINE_DURATION_TICKS = 20 * 60;
	private static final int ADRENALINE_COOLDOWN_TICKS = 20 * 60 * 10;

	private static final Map<UUID, Long> ADRENALINE_COOLDOWNS = new HashMap<>();

	private SkillManager() {
	}

	public static void tick(MinecraftServer server) {
		long gameTime = server.overworld().getGameTime();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			syncPassiveEffects(player);
			tickActiveSkills(player, gameTime);
		}
	}

	public static void syncPassiveEffects(ServerPlayer player) {
		SkillType skill = getSkill(player);
		if (skill.getJumpBoostAmplifier() >= 0) {
			applyPermanentJumpBoost(player, skill.getJumpBoostAmplifier());
			return;
		}

		if (skill == SkillType.NONE) {
			clearPassiveEffects(player);
		}
	}

	public static SkillType getSkill(ServerPlayer player) {
		for (String tag : player.getTags()) {
			SkillType skillType = SkillType.fromTag(tag);
			if (skillType != SkillType.NONE) {
				return skillType;
			}
		}

		return SkillType.NONE;
	}

	public static void setSkill(ServerPlayer player, SkillType newSkill) {
		for (SkillType skillType : SkillType.values()) {
			if (!skillType.getTag().isEmpty()) {
				player.removeTag(skillType.getTag());
			}
		}

		ADRENALINE_COOLDOWNS.remove(player.getUUID());
		clearPassiveEffects(player);
		if (newSkill != SkillType.NONE) {
			player.addTag(newSkill.getTag());
		}
		syncPassiveEffects(player);
	}

	private static void tickActiveSkills(ServerPlayer player, long gameTime) {
		SkillType skill = getSkill(player);
		if (skill != SkillType.ADRENALINE) {
			clearAdrenalineEffects(player);
			return;
		}

		Long cooldownEnd = ADRENALINE_COOLDOWNS.get(player.getUUID());
		if (cooldownEnd != null && cooldownEnd <= gameTime) {
			ADRENALINE_COOLDOWNS.remove(player.getUUID());
			cooldownEnd = null;
		}

		if (cooldownEnd != null) {
			return;
		}

		if (player.getHealth() > ADRENALINE_TRIGGER_HEALTH) {
			return;
		}

		activateAdrenaline(player, gameTime);
	}

	private static void applyPermanentJumpBoost(ServerPlayer player, int amplifier) {
		MobEffectInstance currentEffect = player.getEffect(MobEffects.JUMP_BOOST);
		if (currentEffect != null && currentEffect.getAmplifier() == amplifier && currentEffect.getDuration() > 100) {
			return;
		}

		player.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, PASSIVE_EFFECT_DURATION, amplifier, false, false, true));
	}

	private static void clearPassiveEffects(ServerPlayer player) {
		player.removeEffect(MobEffects.JUMP_BOOST);
	}

	private static void activateAdrenaline(ServerPlayer player, long gameTime) {
		player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, ADRENALINE_DURATION_TICKS, 2, false, true, true));
		player.addEffect(new MobEffectInstance(MobEffects.SPEED, ADRENALINE_DURATION_TICKS, 1, false, true, true));
		player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, ADRENALINE_DURATION_TICKS, 1, false, true, true));
		player.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, ADRENALINE_DURATION_TICKS, 1, false, true, true));
		ADRENALINE_COOLDOWNS.put(player.getUUID(), gameTime + ADRENALINE_COOLDOWN_TICKS);
	}

	private static void clearAdrenalineEffects(ServerPlayer player) {
		if (isAdrenalineEffect(player.getEffect(MobEffects.RESISTANCE), 2)) {
			player.removeEffect(MobEffects.RESISTANCE);
		}

		if (isAdrenalineEffect(player.getEffect(MobEffects.SPEED), 1)) {
			player.removeEffect(MobEffects.SPEED);
		}

		if (isAdrenalineEffect(player.getEffect(MobEffects.STRENGTH), 1)) {
			player.removeEffect(MobEffects.STRENGTH);
		}

		if (isAdrenalineEffect(player.getEffect(MobEffects.JUMP_BOOST), 1)) {
			player.removeEffect(MobEffects.JUMP_BOOST);
		}
	}

	private static boolean isAdrenalineEffect(MobEffectInstance effect, int expectedAmplifier) {
		return effect != null && effect.getAmplifier() == expectedAmplifier && effect.getDuration() <= ADRENALINE_DURATION_TICKS;
	}
}
