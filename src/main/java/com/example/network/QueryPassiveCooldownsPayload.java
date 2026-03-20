package com.example.network;

import com.example.SkillMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record QueryPassiveCooldownsPayload() implements CustomPacketPayload {
	public static final Type<QueryPassiveCooldownsPayload> TYPE = new Type<>(
		Identifier.fromNamespaceAndPath(SkillMod.MOD_ID, "query_passive_cooldowns")
	);
	public static final StreamCodec<FriendlyByteBuf, QueryPassiveCooldownsPayload> STREAM_CODEC = StreamCodec.unit(
		new QueryPassiveCooldownsPayload()
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
