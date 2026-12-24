package com.xianxia.client;

import com.xianxia.QuestDefinition;

public final class ClientQuestState {
	private static volatile int claimedMask;
	private static volatile int[] progress = new int[QuestDefinition.values().length];
	private static volatile boolean received;

	private ClientQuestState() {
	}

	public static void update(int newClaimedMask, int[] newProgress) {
		claimedMask = newClaimedMask;
		progress = newProgress == null ? new int[QuestDefinition.values().length] : newProgress.clone();
		received = true;
	}

	public static boolean received() {
		return received;
	}

	public static boolean isClaimed(int index) {
		return index >= 0 && index < 31 && (claimedMask & (1 << index)) != 0;
	}

	public static int progress(int index) {
		int[] values = progress;
		return index >= 0 && index < values.length ? values[index] : 0;
	}

	public static void clear() {
		claimedMask = 0;
		progress = new int[QuestDefinition.values().length];
		received = false;
	}
}
