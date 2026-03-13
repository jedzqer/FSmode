package com.example.network;

import com.example.SkillMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record BerserkUsePayload() implements CustomPacketPayload {
	public static final Type<BerserkUsePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(SkillMod.MOD_ID, "use_berserk"));
	public static final StreamCodec<FriendlyByteBuf, BerserkUsePayload> STREAM_CODEC = StreamCodec.unit(new BerserkUsePayload());

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
