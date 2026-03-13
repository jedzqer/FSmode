package com.example.skill;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class SkillManager {
	private static final MobEffectInstance PERMANENT_JUMP_BOOST_EFFECT =
		new MobEffectInstance(MobEffects.JUMP_BOOST, 220, 0, false, false, true);

	private SkillManager() {
	}

	public static void tick(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			syncPassiveEffects(player);
		}
	}

	public static void syncPassiveEffects(ServerPlayer player) {
		SkillType skill = getSkill(player);
		if (skill == SkillType.PERMANENT_JUMP_BOOST) {
			applyPermanentJumpBoost(player);
			return;
		}

		clearPassiveEffects(player);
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

		clearPassiveEffects(player);
		if (newSkill != SkillType.NONE) {
			player.addTag(newSkill.getTag());
		}
		syncPassiveEffects(player);
	}

	private static void applyPermanentJumpBoost(ServerPlayer player) {
		MobEffectInstance currentEffect = player.getEffect(MobEffects.JUMP_BOOST);
		if (currentEffect != null && currentEffect.getAmplifier() == 0 && currentEffect.getDuration() > 100) {
			return;
		}

		player.addEffect(new MobEffectInstance(PERMANENT_JUMP_BOOST_EFFECT));
	}

	private static void clearPassiveEffects(ServerPlayer player) {
		player.removeEffect(MobEffects.JUMP_BOOST);
	}
}
