package com.example.skill;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.Level;

public final class SkillManager {
	private static final int PASSIVE_EFFECT_DURATION = 220;
	private static final int ADRENALINE_TRIGGER_HEALTH = 4;
	private static final int ADRENALINE_DURATION_TICKS = 20 * 60;
	private static final int ADRENALINE_COOLDOWN_TICKS = 20 * 60 * 10;
	private static final int BERSERK_DURATION_TICKS = 20 * 60;
	private static final int BERSERK_COOLDOWN_TICKS = 20 * 60 * 5;
	private static final int BLOODLUST_DURATION_TICKS = 20 * 60;
	private static final int BLOODLUST_COOLDOWN_TICKS = 20 * 60 * 5;
	private static final int BLOODLUST_SELF_DAMAGE_INTERVAL_TICKS = 20 * 3;
	private static final float BLOODLUST_SELF_DAMAGE_AMOUNT = 1.0F;
	private static final int DIVINE_PROTECTION_COOLDOWN_TICKS = 20 * 60 * 15;
	private static final int DIVINE_PROTECTION_RECOVERY_TICKS = 20;
	private static final int DIVINE_PROTECTION_STABILIZE_RESISTANCE_AMPLIFIER = 4;
	private static final int BERSERK_AFTERMATH_DURATION_TICKS = 20 * 60;
	private static final int BERSERK_SHORT_AFTERMATH_DURATION_TICKS = 20 * 15;

	private static final Map<UUID, Long> ADRENALINE_COOLDOWNS = new HashMap<>();
	private static final Map<UUID, Long> BERSERK_COOLDOWNS = new HashMap<>();
	private static final Map<UUID, Long> BERSERK_ACTIVE_UNTIL = new HashMap<>();
	private static final Map<UUID, Long> BLOODLUST_ACTIVE_UNTIL = new HashMap<>();
	private static final Map<UUID, Long> BLOODLUST_COOLDOWNS = new HashMap<>();
	private static final Map<UUID, Long> BLOODLUST_NEXT_DRAIN_TICK = new HashMap<>();
	private static final Map<UUID, Long> DIVINE_PROTECTION_COOLDOWNS = new HashMap<>();
	private static final Map<UUID, Long> DIVINE_PROTECTION_RECOVERY_UNTIL = new HashMap<>();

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
		int amplifier = getHighestPassiveJumpBoostAmplifier(player);
		if (amplifier >= 0) {
			applyPermanentJumpBoost(player, amplifier);
			return;
		}

		clearPassiveEffects(player);
	}

	public static SkillType getActiveSkill(ServerPlayer player) {
		return getPrimarySkillByCategory(player, SkillType.SkillCategory.ACTIVE);
	}

	public static List<SkillType> getSkills(ServerPlayer player) {
		List<SkillType> skills = new ArrayList<>();
		for (String tag : player.getTags()) {
			SkillType skillType = SkillType.fromTag(tag);
			if (skillType != SkillType.NONE && !skills.contains(skillType)) {
				skills.add(skillType);
			}
		}

		if (player.getTags().contains("modid.skill.permanent_jump_boost") && !skills.contains(SkillType.PERMANENT_JUMP_BOOST_II)) {
			skills.add(SkillType.PERMANENT_JUMP_BOOST_II);
		}

		skills.sort((left, right) -> Integer.compare(getSortPriority(left), getSortPriority(right)));
		return skills;
	}

	public static boolean hasSkill(ServerPlayer player, SkillType skillType) {
		if (skillType == SkillType.NONE) {
			return false;
		}

		if (skillType == SkillType.PERMANENT_JUMP_BOOST_II && player.getTags().contains("modid.skill.permanent_jump_boost")) {
			return true;
		}

		return player.getTags().contains(skillType.getTag());
	}

	public static void setSkill(ServerPlayer player, SkillType newSkill) {
		if (newSkill == SkillType.NONE) {
			clearAllSkills(player);
			return;
		}

		if (newSkill.isPassive()) {
			player.addTag(newSkill.getTag());
			player.removeTag("modid.skill.permanent_jump_boost");
			syncPassiveEffects(player);
			return;
		}

		if (newSkill.isTrigger()) {
			player.addTag(newSkill.getTag());
			return;
		}

		clearActiveSkills(player);
		player.addTag(newSkill.getTag());
	}

	public static void tryActivateActiveSkill(ServerPlayer player) {
		SkillType skill = getActiveSkill(player);
		if (skill == SkillType.BERSERK) {
			tryActivateBerserk(player);
			return;
		}

		if (skill == SkillType.BLOODLUST) {
			tryActivateBloodlust(player);
		}
	}

	public static void querySkillCooldowns(ServerPlayer player) {
		long gameTime = player.level().getGameTime();
		boolean foundAny = false;
		for (SkillType skillType : getSkills(player)) {
			foundAny = true;
			player.sendSystemMessage(formatSkillCooldownMessage(player, skillType, gameTime));
		}

		if (!foundAny) {
			player.sendSystemMessage(Component.translatable("message.modid.skill.cooldown.none"));
		}
	}

	private static void tickActiveSkills(ServerPlayer player, long gameTime) {
		SkillType activeSkill = getActiveSkill(player);
		if (!hasSkill(player, SkillType.ADRENALINE)) {
			clearAdrenalineEffects(player);
		}

		tickAdrenaline(player, gameTime);
		tickBerserk(player, gameTime, activeSkill);
		tickBloodlust(player, gameTime, activeSkill);
	}

	private static void tickAdrenaline(ServerPlayer player, long gameTime) {
		if (!hasSkill(player, SkillType.ADRENALINE)) {
			return;
		}

		if (isDivineProtectionRecoveryActive(player, gameTime)) {
			return;
		}

		Long cooldownEnd = ADRENALINE_COOLDOWNS.get(player.getUUID());
		if (cooldownEnd != null && cooldownEnd <= gameTime) {
			ADRENALINE_COOLDOWNS.remove(player.getUUID());
			cooldownEnd = null;
		}

		if (cooldownEnd == null && player.getHealth() <= ADRENALINE_TRIGGER_HEALTH) {
			activateAdrenaline(player, gameTime);
		}
	}

	private static void tickBerserk(ServerPlayer player, long gameTime, SkillType skill) {
		Long cooldownEnd = BERSERK_COOLDOWNS.get(player.getUUID());
		if (cooldownEnd != null && cooldownEnd <= gameTime) {
			BERSERK_COOLDOWNS.remove(player.getUUID());
		}

		Long activeUntil = BERSERK_ACTIVE_UNTIL.get(player.getUUID());
		if (activeUntil == null) {
			return;
		}

		if (activeUntil > gameTime) {
			return;
		}

		BERSERK_ACTIVE_UNTIL.remove(player.getUUID());
		applyBerserkAftermath(player);
	}

	private static void tickBloodlust(ServerPlayer player, long gameTime, SkillType skill) {
		Long cooldownEnd = BLOODLUST_COOLDOWNS.get(player.getUUID());
		if (cooldownEnd != null && cooldownEnd <= gameTime) {
			BLOODLUST_COOLDOWNS.remove(player.getUUID());
		}

		Long activeUntil = BLOODLUST_ACTIVE_UNTIL.get(player.getUUID());
		if (activeUntil == null) {
			return;
		}

		if (skill != SkillType.BLOODLUST || activeUntil <= gameTime) {
			BLOODLUST_ACTIVE_UNTIL.remove(player.getUUID());
			BLOODLUST_NEXT_DRAIN_TICK.remove(player.getUUID());
			return;
		}

		Long nextDrainTick = BLOODLUST_NEXT_DRAIN_TICK.get(player.getUUID());
		if (nextDrainTick != null && gameTime >= nextDrainTick) {
			player.hurtServer((ServerLevel) player.level(), player.damageSources().magic(), BLOODLUST_SELF_DAMAGE_AMOUNT);
			BLOODLUST_NEXT_DRAIN_TICK.put(player.getUUID(), nextDrainTick + BLOODLUST_SELF_DAMAGE_INTERVAL_TICKS);
		}
	}

	public static boolean tryTriggerDivineProtection(ServerPlayer player) {
		if (!hasSkill(player, SkillType.DIVINE_PROTECTION)) {
			return false;
		}

		long gameTime = player.level().getGameTime();
		Long cooldownEnd = DIVINE_PROTECTION_COOLDOWNS.get(player.getUUID());
		if (cooldownEnd != null && cooldownEnd > gameTime) {
			return false;
		}

		if (cooldownEnd != null) {
			DIVINE_PROTECTION_COOLDOWNS.remove(player.getUUID());
		}

		player.setHealth(1.0F);
		player.removeAllEffects();
		player.setRemainingFireTicks(0);
		player.setAirSupply(player.getMaxAirSupply());
		player.fallDistance = 0.0F;
		player.setDeltaMovement(0.0D, 0.0D, 0.0D);
		player.addEffect(new MobEffectInstance(
			MobEffects.RESISTANCE,
			DIVINE_PROTECTION_RECOVERY_TICKS,
			DIVINE_PROTECTION_STABILIZE_RESISTANCE_AMPLIFIER,
			false,
			false,
			true
		));
		teleportToSpawn(player);
		DIVINE_PROTECTION_COOLDOWNS.put(player.getUUID(), gameTime + DIVINE_PROTECTION_COOLDOWN_TICKS);
		DIVINE_PROTECTION_RECOVERY_UNTIL.put(player.getUUID(), gameTime + DIVINE_PROTECTION_RECOVERY_TICKS);
		ActiveSkillFeedback.sendActivated(player, SkillType.DIVINE_PROTECTION);
		return true;
	}

	public static void clearTemporaryStateOnDeath(ServerPlayer player) {
		BERSERK_ACTIVE_UNTIL.remove(player.getUUID());
		BLOODLUST_ACTIVE_UNTIL.remove(player.getUUID());
		BLOODLUST_NEXT_DRAIN_TICK.remove(player.getUUID());
		DIVINE_PROTECTION_RECOVERY_UNTIL.remove(player.getUUID());
		clearAdrenalineEffects(player);
		clearBerserkEffects(player);
	}

	private static int getHighestPassiveJumpBoostAmplifier(ServerPlayer player) {
		int amplifier = -1;
		for (SkillType skillType : getSkills(player)) {
			if (skillType.isPassive()) {
				amplifier = Math.max(amplifier, skillType.getJumpBoostAmplifier());
			}
		}

		return amplifier;
	}

	private static SkillType getPrimarySkillByCategory(ServerPlayer player, SkillType.SkillCategory category, SkillType... preferredOrder) {
		for (SkillType preferredSkill : preferredOrder) {
			if (preferredSkill != SkillType.NONE && hasSkill(player, preferredSkill)) {
				return preferredSkill;
			}
		}

		for (SkillType skillType : SkillType.values()) {
			if (skillType == SkillType.NONE) {
				continue;
			}

			if (getCategory(skillType) == category && hasSkill(player, skillType)) {
				return skillType;
			}
		}

		return SkillType.NONE;
	}

	private static SkillType.SkillCategory getCategory(SkillType skillType) {
		if (skillType.isPassive()) {
			return SkillType.SkillCategory.PASSIVE;
		}

		if (skillType.isTrigger()) {
			return SkillType.SkillCategory.TRIGGER;
		}

		if (skillType.isActive()) {
			return SkillType.SkillCategory.ACTIVE;
		}

		return SkillType.SkillCategory.NONE;
	}

	private static int getSortPriority(SkillType skillType) {
		if (skillType.isPassive()) {
			return 0;
		}

		if (skillType.isTrigger()) {
			return 1;
		}

		if (skillType.isActive()) {
			return 2;
		}

		return 3;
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
		player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, ADRENALINE_DURATION_TICKS, 2, true, true, true));
		player.addEffect(new MobEffectInstance(MobEffects.SPEED, ADRENALINE_DURATION_TICKS, 1, true, true, true));
		player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, ADRENALINE_DURATION_TICKS, 1, true, true, true));
		player.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, ADRENALINE_DURATION_TICKS, 1, true, true, true));
		ADRENALINE_COOLDOWNS.put(player.getUUID(), gameTime + ADRENALINE_COOLDOWN_TICKS);
		ActiveSkillFeedback.sendActivated(player, SkillType.ADRENALINE);
	}

	private static void activateBerserk(ServerPlayer player, long gameTime) {
		player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, BERSERK_DURATION_TICKS, 1, false, true, true));
		player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, BERSERK_DURATION_TICKS, 0, false, true, true));
		BERSERK_ACTIVE_UNTIL.put(player.getUUID(), gameTime + BERSERK_DURATION_TICKS);
		BERSERK_COOLDOWNS.put(player.getUUID(), gameTime + BERSERK_COOLDOWN_TICKS);
		ActiveSkillFeedback.sendActivated(player, SkillType.BERSERK);
	}

	private static void tryActivateBerserk(ServerPlayer player) {
		long gameTime = player.level().getGameTime();
		Long cooldownEnd = BERSERK_COOLDOWNS.get(player.getUUID());
		if (cooldownEnd != null && cooldownEnd > gameTime) {
			long remainingSeconds = Math.max(1L, (cooldownEnd - gameTime + 19) / 20);
			ActiveSkillFeedback.sendCooldown(player, SkillType.BERSERK, remainingSeconds);
			return;
		}

		if (cooldownEnd != null) {
			BERSERK_COOLDOWNS.remove(player.getUUID());
		}

		if (BERSERK_ACTIVE_UNTIL.containsKey(player.getUUID())) {
			return;
		}

		activateBerserk(player, gameTime);
	}

	private static void tryActivateBloodlust(ServerPlayer player) {
		long gameTime = player.level().getGameTime();
		Long cooldownEnd = BLOODLUST_COOLDOWNS.get(player.getUUID());
		if (cooldownEnd != null && cooldownEnd > gameTime) {
			long remainingSeconds = Math.max(1L, (cooldownEnd - gameTime + 19) / 20);
			ActiveSkillFeedback.sendCooldown(player, SkillType.BLOODLUST, remainingSeconds);
			return;
		}

		if (cooldownEnd != null) {
			BLOODLUST_COOLDOWNS.remove(player.getUUID());
		}

		Long activeUntil = BLOODLUST_ACTIVE_UNTIL.get(player.getUUID());
		if (activeUntil != null && activeUntil > gameTime) {
			return;
		}

		BLOODLUST_ACTIVE_UNTIL.put(player.getUUID(), gameTime + BLOODLUST_DURATION_TICKS);
		BLOODLUST_COOLDOWNS.put(player.getUUID(), gameTime + BLOODLUST_COOLDOWN_TICKS);
		player.hurtServer((ServerLevel) player.level(), player.damageSources().magic(), BLOODLUST_SELF_DAMAGE_AMOUNT);
		BLOODLUST_NEXT_DRAIN_TICK.put(player.getUUID(), gameTime + BLOODLUST_SELF_DAMAGE_INTERVAL_TICKS);
		ActiveSkillFeedback.sendActivated(player, SkillType.BLOODLUST);
	}

	public static boolean isBloodlustActive(ServerPlayer player) {
		Long activeUntil = BLOODLUST_ACTIVE_UNTIL.get(player.getUUID());
		return activeUntil != null && activeUntil > player.level().getGameTime();
	}

	public static void healFromBloodlust(ServerPlayer player, float dealtDamage) {
		if (!isBloodlustActive(player) || dealtDamage <= 0.0F || !player.isAlive()) {
			return;
		}

		player.heal(dealtDamage * 0.5F);
	}

	private static void applyBerserkAftermath(ServerPlayer player) {
		player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, BERSERK_AFTERMATH_DURATION_TICKS, 0, false, true, true));
		player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, BERSERK_SHORT_AFTERMATH_DURATION_TICKS, 0, false, true, true));
		player.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, BERSERK_SHORT_AFTERMATH_DURATION_TICKS, 0, false, true, true));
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

	private static void clearBerserkEffects(ServerPlayer player) {
		if (isTemporaryEffect(player.getEffect(MobEffects.STRENGTH), 1, BERSERK_DURATION_TICKS)) {
			player.removeEffect(MobEffects.STRENGTH);
		}

		if (isTemporaryEffect(player.getEffect(MobEffects.RESISTANCE), 0, BERSERK_DURATION_TICKS)) {
			player.removeEffect(MobEffects.RESISTANCE);
		}

		if (isTemporaryEffect(player.getEffect(MobEffects.WEAKNESS), 0, BERSERK_AFTERMATH_DURATION_TICKS)) {
			player.removeEffect(MobEffects.WEAKNESS);
		}

		if (isTemporaryEffect(player.getEffect(MobEffects.SLOWNESS), 0, BERSERK_SHORT_AFTERMATH_DURATION_TICKS)) {
			player.removeEffect(MobEffects.SLOWNESS);
		}

		if (isTemporaryEffect(player.getEffect(MobEffects.MINING_FATIGUE), 0, BERSERK_SHORT_AFTERMATH_DURATION_TICKS)) {
			player.removeEffect(MobEffects.MINING_FATIGUE);
		}
	}

	private static boolean isAdrenalineEffect(MobEffectInstance effect, int expectedAmplifier) {
		return effect != null
			&& effect.isAmbient()
			&& effect.getAmplifier() == expectedAmplifier
			&& effect.getDuration() <= ADRENALINE_DURATION_TICKS;
	}

	private static boolean isTemporaryEffect(MobEffectInstance effect, int expectedAmplifier, int maxDuration) {
		return effect != null
			&& effect.getAmplifier() == expectedAmplifier
			&& effect.getDuration() <= maxDuration;
	}

	private static Component formatSkillCooldownMessage(ServerPlayer player, SkillType skillType, long gameTime) {
		Long cooldownEnd = getSkillCooldownEnd(player, skillType);
		if (cooldownEnd == null) {
			return Component.translatable("message.modid.skill.cooldown.ready", skillType.getDisplayName());
		}

		long remainingSeconds = Math.max(1L, (cooldownEnd - gameTime + 19) / 20);
		return Component.translatable("message.modid.skill.cooldown.remaining", skillType.getDisplayName(), remainingSeconds);
	}

	private static Long getSkillCooldownEnd(ServerPlayer player, SkillType skillType) {
		return switch (skillType) {
			case ADRENALINE -> getValidCooldownEnd(ADRENALINE_COOLDOWNS, player.getUUID(), player.level().getGameTime());
			case BERSERK -> getValidCooldownEnd(BERSERK_COOLDOWNS, player.getUUID(), player.level().getGameTime());
			case BLOODLUST -> getValidCooldownEnd(BLOODLUST_COOLDOWNS, player.getUUID(), player.level().getGameTime());
			case DIVINE_PROTECTION -> getValidCooldownEnd(DIVINE_PROTECTION_COOLDOWNS, player.getUUID(), player.level().getGameTime());
			default -> null;
		};
	}

	private static Long getValidCooldownEnd(Map<UUID, Long> cooldowns, UUID playerId, long gameTime) {
		Long cooldownEnd = cooldowns.get(playerId);
		if (cooldownEnd == null) {
			return null;
		}

		if (cooldownEnd <= gameTime) {
			cooldowns.remove(playerId);
			return null;
		}

		return cooldownEnd;
	}

	private static boolean isDivineProtectionRecoveryActive(ServerPlayer player, long gameTime) {
		Long recoveryUntil = DIVINE_PROTECTION_RECOVERY_UNTIL.get(player.getUUID());
		if (recoveryUntil == null) {
			return false;
		}

		if (recoveryUntil <= gameTime) {
			DIVINE_PROTECTION_RECOVERY_UNTIL.remove(player.getUUID());
			return false;
		}

		return true;
	}

	private static boolean teleportToSpawn(ServerPlayer player) {
		MinecraftServer server = player.level().getServer();
		if (server == null) {
			return false;
		}

		TeleportTransition personalRespawn = player.findRespawnPositionAndUseSpawnBlock(false, TeleportTransition.DO_NOTHING);
		if (personalRespawn != null) {
			return player.teleport(personalRespawn.withRotation(player.getYRot(), player.getXRot())) != null;
		}

		ServerLevel targetLevel = server.getLevel(Level.OVERWORLD);
		if (targetLevel == null) {
			return false;
		}

		BlockPos spawnPos = targetLevel.getRespawnData().pos();
		return player.teleportTo(
			targetLevel,
			spawnPos.getX() + 0.5D,
			spawnPos.getY() + 0.1D,
			spawnPos.getZ() + 0.5D,
			java.util.Set.of(),
			player.getYRot(),
			player.getXRot(),
			true
		);
	}

	private static void clearAllSkills(ServerPlayer player) {
		for (SkillType skillType : SkillType.values()) {
			if (!skillType.getTag().isEmpty()) {
				player.removeTag(skillType.getTag());
			}
		}

		player.removeTag("modid.skill.permanent_jump_boost");
		clearSkillState(player);
		clearPassiveEffects(player);
	}

	private static void clearActiveSkills(ServerPlayer player) {
		for (SkillType skillType : SkillType.values()) {
			if (!skillType.getTag().isEmpty() && skillType.isActive()) {
				player.removeTag(skillType.getTag());
			}
		}

		BERSERK_ACTIVE_UNTIL.remove(player.getUUID());
		BLOODLUST_ACTIVE_UNTIL.remove(player.getUUID());
		BLOODLUST_COOLDOWNS.remove(player.getUUID());
		BLOODLUST_NEXT_DRAIN_TICK.remove(player.getUUID());
		BERSERK_COOLDOWNS.remove(player.getUUID());
		clearBerserkEffects(player);
	}

	private static void clearSkillState(ServerPlayer player) {
		BERSERK_ACTIVE_UNTIL.remove(player.getUUID());
		BLOODLUST_ACTIVE_UNTIL.remove(player.getUUID());
		BLOODLUST_COOLDOWNS.remove(player.getUUID());
		BLOODLUST_NEXT_DRAIN_TICK.remove(player.getUUID());
		ADRENALINE_COOLDOWNS.remove(player.getUUID());
		BERSERK_COOLDOWNS.remove(player.getUUID());
		DIVINE_PROTECTION_COOLDOWNS.remove(player.getUUID());
		DIVINE_PROTECTION_RECOVERY_UNTIL.remove(player.getUUID());
		clearAdrenalineEffects(player);
		clearBerserkEffects(player);
	}
}
