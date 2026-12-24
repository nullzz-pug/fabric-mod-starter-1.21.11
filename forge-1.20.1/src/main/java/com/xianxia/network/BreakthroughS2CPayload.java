package com.xianxia.network;

public record BreakthroughS2CPayload(int oldRealm, int oldLayer, int newRealm, int newLayer, boolean success, boolean major) {
}
