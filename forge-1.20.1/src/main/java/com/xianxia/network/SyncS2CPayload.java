package com.xianxia.network;

public record SyncS2CPayload(int realmIndex, int layerIndex, long cultivation, long techniqueXp, int activeTechnique,
		int learnedMask, boolean meditating, long required, int chance, boolean major, int pillBonus, boolean hasPill) {
}
