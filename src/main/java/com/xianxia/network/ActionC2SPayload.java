package com.xianxia.network;

import com.xianxia.XianxiaMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ActionC2SPayload(Action action) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<ActionC2SPayload> TYPE =
			new CustomPacketPayload.Type<>(XianxiaMod.id("action"));
	public static final StreamCodec<RegistryFriendlyByteBuf, ActionC2SPayload> CODEC = StreamCodec.of(
			(buf, payload) -> buf.writeByte(payload.action().ordinal()),
			buf -> new ActionC2SPayload(Action.values()[buf.readUnsignedByte() % Action.values().length])
	);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public enum Action {
		TOGGLE_MEDITATION,
		ATTEMPT_BREAKTHROUGH,
		CAST_TECHNIQUE
	}
}
