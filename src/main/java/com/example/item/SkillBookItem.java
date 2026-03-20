package com.example.item;

import com.example.skill.SkillManager;
import com.example.skill.SkillType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SkillBookItem extends Item {
	private final SkillType skillType;

	public SkillBookItem(SkillType skillType, Properties properties) {
		super(properties);
		this.skillType = skillType;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.SUCCESS;
		}

		if (SkillManager.hasSkill(serverPlayer, this.skillType)) {
			serverPlayer.sendSystemMessage(Component.translatable("message.modid.skill.duplicate", this.skillType.getDisplayName()));
			return InteractionResult.FAIL;
		}

		SkillManager.setSkill(serverPlayer, this.skillType);
		serverPlayer.sendSystemMessage(Component.translatable("message.modid.skill.changed", this.skillType.getDisplayName()));
		if (!player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		return InteractionResult.SUCCESS;
	}
}
