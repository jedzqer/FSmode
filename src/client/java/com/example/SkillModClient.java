package com.example;

import com.example.network.BerserkUsePayload;
import com.example.network.QueryPassiveCooldownsPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class SkillModClient implements ClientModInitializer {
	private static final KeyMapping.Category KEY_CATEGORY = new KeyMapping.Category(
		Identifier.fromNamespaceAndPath(SkillMod.MOD_ID, "skills")
	);
	private static final KeyMapping USE_ACTIVE_SKILL_KEY = KeyBindingHelper.registerKeyBinding(
		new KeyMapping("key.modid.use_active_skill", GLFW.GLFW_KEY_G, KEY_CATEGORY)
	);
	private static final KeyMapping QUERY_PASSIVE_COOLDOWNS_KEY = KeyBindingHelper.registerKeyBinding(
		new KeyMapping("key.modid.query_passive_cooldowns", GLFW.GLFW_KEY_Y, KEY_CATEGORY)
	);

	@Override
	public void onInitializeClient() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (USE_ACTIVE_SKILL_KEY.consumeClick()) {
				if (client.player == null || client.getConnection() == null) {
					continue;
				}

				ClientPlayNetworking.send(new BerserkUsePayload());
			}

			while (QUERY_PASSIVE_COOLDOWNS_KEY.consumeClick()) {
				if (client.player == null || client.getConnection() == null) {
					continue;
				}

				ClientPlayNetworking.send(new QueryPassiveCooldownsPayload());
			}
		});
	}
}
