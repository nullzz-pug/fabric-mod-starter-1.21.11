package com.xianxia.client;

import com.xianxia.network.BreakthroughS2CPayload;
import com.xianxia.network.SyncS2CPayload;

public final class ClientCultivationState {
	private static volatile SyncS2CPayload current;
	private static volatile BreakthroughAnimation animation;

	private ClientCultivationState() {
	}

	public static void update(SyncS2CPayload payload) {
		current = payload;
	}

	public static SyncS2CPayload current() {
		return current;
	}

	public static BreakthroughAnimation animation() {
		return animation;
	}

	public static void startBreakthrough(BreakthroughS2CPayload payload) {
		animation = new BreakthroughAnimation(payload, System.currentTimeMillis());
	}

	public static void clearAnimation() {
		animation = null;
	}
}
