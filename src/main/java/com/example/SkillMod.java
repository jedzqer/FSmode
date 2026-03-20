package com.example;

import com.example.item.ModItems;
import com.example.network.BerserkUsePayload;
import com.example.network.QueryPassiveCooldownsPayload;
import com.example.skill.SkillCommands;
import com.example.skill.SkillLootInjector;
import com.example.skill.SkillManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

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
		PayloadTypeRegistry.playC2S().register(BerserkUsePayload.TYPE, BerserkUsePayload.STREAM_CODEC);
		PayloadTypeRegistry.playC2S().register(QueryPassiveCooldownsPayload.TYPE, QueryPassiveCooldownsPayload.STREAM_CODEC);
		ModItems.register();
		SkillLootInjector.register();
		SkillCommands.register();
		ServerPlayNetworking.registerGlobalReceiver(BerserkUsePayload.TYPE, (payload, context) ->
			context.server().execute(() -> SkillManager.tryActivateActiveSkill(context.player()))
		);
		ServerPlayNetworking.registerGlobalReceiver(QueryPassiveCooldownsPayload.TYPE, (payload, context) ->
			context.server().execute(() -> SkillManager.queryPassiveCooldowns(context.player()))
		);
		ServerTickEvents.END_SERVER_TICK.register(SkillManager::tick);
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
			SkillManager.syncPassiveEffects(handler.getPlayer())
		);

		LOGGER.info("Skill mod initialized");
	}
}
