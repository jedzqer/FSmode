package com.example.skill;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class ActiveSkillFeedback {
	private ActiveSkillFeedback() {
	}

	public static void sendActivated(ServerPlayer player, SkillType skillType) {
		player.sendSystemMessage(Component.translatable("message.modid.active_skill.activated", skillType.getDisplayName()));
	}

	public static void sendCooldown(ServerPlayer player, SkillType skillType, long remainingSeconds) {
		player.sendSystemMessage(Component.translatable("message.modid.active_skill.cooldown", skillType.getDisplayName(), remainingSeconds));
	}
}
