package com.example;

import com.example.item.ModItems;
import com.example.skill.SkillCommands;
import com.example.skill.SkillManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SkillMod implements ModInitializer {
	public static final String MOD_ID = "modid";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModItems.register();
		SkillCommands.register();
		ServerTickEvents.END_SERVER_TICK.register(SkillManager::tick);
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
			SkillManager.syncPassiveEffects(handler.getPlayer())
		);

		LOGGER.info("Skill mod initialized");
	}
}
