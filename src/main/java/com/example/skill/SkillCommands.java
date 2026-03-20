package com.example.skill;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.List;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

public final class SkillCommands {
	private SkillCommands() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
			dispatcher.register(Commands.literal("skill")
				.then(Commands.literal("set_jump_boost")
					.then(Commands.argument("targets", EntityArgument.players())
						.executes(context -> setSkill(
							context,
							EntityArgument.getPlayers(context, "targets"),
							SkillType.PERMANENT_JUMP_BOOST_II
						))))
				.then(Commands.literal("set_adrenaline")
					.then(Commands.argument("targets", EntityArgument.players())
						.executes(context -> setSkill(
							context,
							EntityArgument.getPlayers(context, "targets"),
							SkillType.ADRENALINE
						))))
				.then(Commands.literal("set_berserk")
					.then(Commands.argument("targets", EntityArgument.players())
						.executes(context -> setSkill(
							context,
							EntityArgument.getPlayers(context, "targets"),
							SkillType.BERSERK
						))))
				.then(Commands.literal("set_bloodlust")
					.then(Commands.argument("targets", EntityArgument.players())
						.executes(context -> setSkill(
							context,
							EntityArgument.getPlayers(context, "targets"),
							SkillType.BLOODLUST
						))))
				.then(Commands.literal("set_divine_protection")
					.then(Commands.argument("targets", EntityArgument.players())
						.executes(context -> setSkill(
							context,
							EntityArgument.getPlayers(context, "targets"),
							SkillType.DIVINE_PROTECTION
						))))
				.then(Commands.literal("clear")
					.then(Commands.argument("targets", EntityArgument.players())
						.executes(context -> setSkill(
							context,
							EntityArgument.getPlayers(context, "targets"),
							SkillType.NONE
						))))
				.then(Commands.literal("query")
					.then(Commands.argument("targets", EntityArgument.players())
						.executes(SkillCommands::querySkill)))));
	}

	private static int setSkill(CommandContext<CommandSourceStack> context, Collection<ServerPlayer> targets, SkillType skillType) {
		for (ServerPlayer player : targets) {
			SkillManager.setSkill(player, skillType);
		}

		if (targets.size() == 1) {
			ServerPlayer player = targets.iterator().next();
			context.getSource().sendSuccess(
				() -> Component.literal("Set skill for " + player.getName().getString() + " to " + skillType.name().toLowerCase()),
				true
			);
		} else {
			context.getSource().sendSuccess(
				() -> Component.literal("Set skill for " + targets.size() + " players to " + skillType.name().toLowerCase()),
				true
			);
		}

		return targets.size();
	}

	private static int querySkill(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		Collection<ServerPlayer> targets = EntityArgument.getPlayers(context, "targets");
		for (ServerPlayer player : targets) {
			List<SkillType> skills = SkillManager.getSkills(player);
			context.getSource().sendSuccess(
				() -> Component.literal(player.getName().getString() + " skills: ")
					.append(skills.isEmpty() ? Component.literal("none") : joinSkills(skills)),
				false
			);
		}
		return targets.size();
	}

	private static Component joinSkills(List<SkillType> skills) {
		MutableComponent result = Component.empty();
		for (int i = 0; i < skills.size(); i++) {
			if (i > 0) {
				result.append(Component.literal(", "));
			}

			result.append(skills.get(i).getDisplayName());
		}

		return result;
	}
}
