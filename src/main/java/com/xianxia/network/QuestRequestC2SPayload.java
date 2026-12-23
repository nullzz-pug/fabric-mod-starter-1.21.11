package com.xianxia.network;

import com.xianxia.XianxiaMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record QuestRequestC2SPayload() implements CustomPacketPayload {
	public static final QuestRequestC2SPayload INSTANCE = new QuestRequestC2SPayload();
	public static final CustomPacketPayload.Type<QuestRequestC2SPayload> TYPE =
			new CustomPacketPayload.Type<>(XianxiaMod.id("quest_request"));
	public static final StreamCodec<RegistryFriendlyByteBuf, QuestRequestC2SPayload> CODEC = StreamCodec.unit(INSTANCE);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
