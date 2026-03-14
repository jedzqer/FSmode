package com.example.item;

import com.example.skill.SkillManager;
import com.example.skill.SkillType;
import java.util.function.Consumer;
import net.minecraft.locale.Language;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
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

	@Override
	public void appendHoverText(
		ItemStack stack,
		TooltipContext context,
		TooltipDisplay tooltipDisplay,
		Consumer<Component> textConsumer,
		TooltipFlag tooltipFlag
	) {
		String description = Language.getInstance().getOrDefault(this.skillType.getBookDescriptionKey());
		for (String line : description.split("\\n")) {
			textConsumer.accept(Component.literal(line).withStyle(ChatFormatting.GRAY));
		}
	}
}
