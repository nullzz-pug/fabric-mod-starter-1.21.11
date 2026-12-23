package com.xianxia.network;

import com.xianxia.CultivationManager;
import com.xianxia.QuestManager;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class XianxiaNetworking {
	private XianxiaNetworking() {
	}

	public static void registerCommon() {
		PayloadTypeRegistry.playC2S().register(ActionC2SPayload.TYPE, ActionC2SPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(QuestClaimC2SPayload.TYPE, QuestClaimC2SPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(QuestRequestC2SPayload.TYPE, QuestRequestC2SPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(SyncS2CPayload.TYPE, SyncS2CPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(BreakthroughS2CPayload.TYPE, BreakthroughS2CPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(MeditationS2CPayload.TYPE, MeditationS2CPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(QuestSyncS2CPayload.TYPE, QuestSyncS2CPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(ActionC2SPayload.TYPE, (payload, context) ->
				context.server().execute(() -> CultivationManager.handleAction(context.player(), payload.action())));
		ServerPlayNetworking.registerGlobalReceiver(QuestClaimC2SPayload.TYPE, (payload, context) ->
				context.server().execute(() -> QuestManager.claim(context.player(), payload.questIndex())));
		ServerPlayNetworking.registerGlobalReceiver(QuestRequestC2SPayload.TYPE, (payload, context) ->
				context.server().execute(() -> QuestManager.sync(context.player())));
	}
}
