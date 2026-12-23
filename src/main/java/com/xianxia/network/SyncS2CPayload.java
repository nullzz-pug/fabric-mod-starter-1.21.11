package com.xianxia.network;

import com.xianxia.XianxiaMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SyncS2CPayload(
		int realmIndex,
		int layerIndex,
		long cultivation,
		long techniqueXp,
		int activeTechnique,
		int learnedMask,
		boolean meditating,
		long required,
		int chance,
		boolean major,
		int pillBonus,
		boolean hasPill
) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<SyncS2CPayload> TYPE =
			new CustomPacketPayload.Type<>(XianxiaMod.id("sync"));
	public static final StreamCodec<RegistryFriendlyByteBuf, SyncS2CPayload> CODEC = StreamCodec.of(
			SyncS2CPayload::encode, SyncS2CPayload::decode
	);

	private static void encode(RegistryFriendlyByteBuf buf, SyncS2CPayload payload) {
		buf.writeInt(payload.realmIndex());
		buf.writeInt(payload.layerIndex());
		buf.writeLong(payload.cultivation());
		buf.writeLong(payload.techniqueXp());
		buf.writeInt(payload.activeTechnique());
		buf.writeInt(payload.learnedMask());
		buf.writeBoolean(payload.meditating());
		buf.writeLong(payload.required());
		buf.writeInt(payload.chance());
		buf.writeBoolean(payload.major());
		buf.writeInt(payload.pillBonus());
		buf.writeBoolean(payload.hasPill());
	}

	private static SyncS2CPayload decode(RegistryFriendlyByteBuf buf) {
		return new SyncS2CPayload(
				buf.readInt(), buf.readInt(), buf.readLong(), buf.readLong(), buf.readInt(), buf.readInt(),
				buf.readBoolean(), buf.readLong(), buf.readInt(), buf.readBoolean(), buf.readInt(), buf.readBoolean()
		);
	}

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
