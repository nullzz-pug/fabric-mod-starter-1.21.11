package com.xianxia.network;

import com.xianxia.XianxiaMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record BreakthroughS2CPayload(
		int oldRealm,
		int oldLayer,
		int newRealm,
		int newLayer,
		boolean success,
		boolean major
) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<BreakthroughS2CPayload> TYPE =
			new CustomPacketPayload.Type<>(XianxiaMod.id("breakthrough"));
	public static final StreamCodec<RegistryFriendlyByteBuf, BreakthroughS2CPayload> CODEC = StreamCodec.of(
			(buf, payload) -> {
				buf.writeInt(payload.oldRealm());
				buf.writeInt(payload.oldLayer());
				buf.writeInt(payload.newRealm());
				buf.writeInt(payload.newLayer());
				buf.writeBoolean(payload.success());
				buf.writeBoolean(payload.major());
			},
			buf -> new BreakthroughS2CPayload(
					buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readBoolean(), buf.readBoolean()
			)
	);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
