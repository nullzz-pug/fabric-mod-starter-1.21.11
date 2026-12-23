package com.xianxia.network;

import com.xianxia.XianxiaMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record MeditationS2CPayload(int entityId, boolean meditating) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<MeditationS2CPayload> TYPE =
			new CustomPacketPayload.Type<>(XianxiaMod.id("meditation"));
	public static final StreamCodec<RegistryFriendlyByteBuf, MeditationS2CPayload> CODEC = StreamCodec.of(
			(buf, payload) -> {
				buf.writeInt(payload.entityId());
				buf.writeBoolean(payload.meditating());
			},
			buf -> new MeditationS2CPayload(buf.readInt(), buf.readBoolean())
	);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
