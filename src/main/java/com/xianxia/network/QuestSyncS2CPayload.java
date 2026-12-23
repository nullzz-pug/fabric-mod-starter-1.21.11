package com.xianxia.network;

import com.xianxia.QuestDefinition;
import com.xianxia.XianxiaMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record QuestSyncS2CPayload(int claimedMask, int[] progress) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<QuestSyncS2CPayload> TYPE =
			new CustomPacketPayload.Type<>(XianxiaMod.id("quest_sync"));
	public static final StreamCodec<RegistryFriendlyByteBuf, QuestSyncS2CPayload> CODEC = StreamCodec.of(
			(buf, payload) -> {
				buf.writeInt(payload.claimedMask());
				int count = QuestDefinition.values().length;
				buf.writeInt(count);
				for (int i = 0; i < count; i++) {
					buf.writeInt(i < payload.progress().length ? payload.progress()[i] : 0);
				}
			},
			buf -> {
				int claimedMask = buf.readInt();
				int count = buf.readInt();
				int[] progress = new int[Math.max(0, Math.min(count, 128))];
				for (int i = 0; i < count; i++) {
					int value = buf.readInt();
					if (i < progress.length) {
						progress[i] = value;
					}
				}
				return new QuestSyncS2CPayload(claimedMask, progress);
			}
	);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
