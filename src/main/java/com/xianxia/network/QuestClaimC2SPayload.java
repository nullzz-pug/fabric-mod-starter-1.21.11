package com.xianxia.network;

import com.xianxia.XianxiaMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record QuestClaimC2SPayload(int questIndex) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<QuestClaimC2SPayload> TYPE =
			new CustomPacketPayload.Type<>(XianxiaMod.id("quest_claim"));
	public static final StreamCodec<RegistryFriendlyByteBuf, QuestClaimC2SPayload> CODEC = StreamCodec.of(
			(buf, payload) -> buf.writeVarInt(payload.questIndex()),
			buf -> new QuestClaimC2SPayload(buf.readVarInt())
	);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
