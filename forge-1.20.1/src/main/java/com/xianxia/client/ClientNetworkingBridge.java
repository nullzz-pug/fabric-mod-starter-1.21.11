package com.xianxia.client;

import com.xianxia.network.BreakthroughS2CPayload;
import com.xianxia.network.MeditationS2CPayload;
import com.xianxia.network.QuestSyncS2CPayload;
import com.xianxia.network.SyncS2CPayload;
import net.minecraft.client.Minecraft;

public final class ClientNetworkingBridge {
	private ClientNetworkingBridge() {
	}

	public static void receiveSync(SyncS2CPayload payload) {
		Minecraft.getInstance().execute(() -> {
			ClientCultivationState.update(payload);
			ClientMeditationState.setLocal(payload.meditating());
		});
	}

	public static void receiveBreakthrough(BreakthroughS2CPayload payload) {
		Minecraft.getInstance().execute(() -> ClientCultivationState.startBreakthrough(payload));
	}

	public static void receiveMeditation(MeditationS2CPayload payload) {
		Minecraft.getInstance().execute(() -> ClientMeditationState.set(payload.entityId(), payload.meditating()));
	}

	public static void receiveQuestSync(QuestSyncS2CPayload payload) {
		Minecraft.getInstance().execute(() -> ClientQuestState.update(payload.claimedMask(), payload.progress()));
	}
}
