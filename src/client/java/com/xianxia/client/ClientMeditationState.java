package com.xianxia.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;

public final class ClientMeditationState {
	private static final Map<Integer, Boolean> STATES = new HashMap<>();

	private ClientMeditationState() {
	}

	public static void set(int entityId, boolean meditating) {
		if (meditating) {
			STATES.put(entityId, Boolean.TRUE);
		} else {
			STATES.remove(entityId);
		}
	}

	public static boolean isMeditating(int entityId) {
		return STATES.getOrDefault(entityId, Boolean.FALSE);
	}

	public static void setLocal(boolean meditating) {
		Minecraft client = Minecraft.getInstance();
		if (client.player != null) {
			set(client.player.getId(), meditating);
		}
	}

	public static void clear() {
		STATES.clear();
	}
}
