package com.xianxia.network;

public record ActionC2SPayload(Action action) {
	public enum Action { TOGGLE_MEDITATION, ATTEMPT_BREAKTHROUGH, CAST_TECHNIQUE }
}
