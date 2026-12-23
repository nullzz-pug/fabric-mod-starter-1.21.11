package com.xianxia;

public final class CultivationRules {
	public static final double BASE_REQUIREMENT = 80.0D;
	public static final double REQUIREMENT_GROWTH = 1.28D;
	public static final double REQUIREMENT_LINEAR = 0.12D;
	public static final int MAX_STAGE_INDEX = 46;

	private CultivationRules() {
	}

	public static long requiredForStage(int stageIndex) {
		if (stageIndex < 0 || stageIndex >= MAX_STAGE_INDEX) {
			return 0L;
		}
		double value = BASE_REQUIREMENT
				* Math.pow(REQUIREMENT_GROWTH, stageIndex)
				* (1.0D + REQUIREMENT_LINEAR * stageIndex);
		return Math.max(1L, Math.round(value));
	}

	public static long required(CultivationData data) {
		if (data.isMaxRealm()) {
			return 0L;
		}
		return requiredForStage(data.stageIndex());
	}

	public static boolean isReady(CultivationData data) {
		if (data.isMaxRealm()) {
			return false;
		}
		return data.cultivation() >= required(data);
	}

	public static long meditationGain(CultivationData data) {
		double base = 3.0D * (data.realmIndex() + 1) * (data.realmIndex() + 1);
		if (data.activeTechniqueType() == Technique.CHANGCHUN && Technique.CHANGCHUN.isLearned(data.learnedMask())) {
			int level = Technique.progress(data.xpChangchun()).level();
			base *= 1.0D + 0.08D * level;
		}
		return Math.max(1L, Math.round(base));
	}

	public static long meditationTechniqueXp(CultivationData data) {
		return Math.max(1L, 3L * (data.realmIndex() + 1));
	}

	public static float swordDamage(CultivationData data) {
		int level = Technique.progress(data.xpQingyuan()).level();
		return 8.0F + data.realmIndex() * 4.0F + level * 2.5F;
	}

	public static float pillGain(CultivationData data, PillType pill) {
		double amount = pill.cultivationGain();
		if (data.activeTechniqueType() == Technique.DAYAN && Technique.DAYAN.isLearned(data.learnedMask())) {
			int level = Technique.progress(data.xpDayan()).level();
			amount *= 1.0D + 0.04D * level;
		}
		return (float) amount;
	}

	public static BreakthroughPreview preview(CultivationData data, boolean hasPill) {
		if (data.isMaxRealm()) {
			return new BreakthroughPreview(false, data.realmIndex(), 0, 0, 0, 0, 0, null);
		}
		boolean major = data.isMajorBreakthrough();
		int targetRealmIndex = data.realmIndex() + (major ? 1 : 0);
		int targetLayer = major ? 0 : data.layerIndex() + 1;
		int baseChance = major
				? Math.max(30, 82 - data.realmIndex() * 4)
				: Math.max(55, 94 - data.realmIndex() * 3);
		int techniqueBonus = 0;
		if (data.activeTechniqueType() == Technique.DAYAN && Technique.DAYAN.isLearned(data.learnedMask())) {
			int level = Technique.progress(data.xpDayan()).level();
			techniqueBonus = Math.min(18, level * 2);
		}
		PillType pill = major ? Realm.byIndex(targetRealmIndex).requiredPill() : null;
		int pillBonus = (hasPill && pill != null) ? pill.breakthroughBonus() : 0;
		int totalChance = Math.min(95, baseChance + techniqueBonus + pillBonus);
		return new BreakthroughPreview(major, targetRealmIndex, targetLayer, baseChance, techniqueBonus, pillBonus,
				totalChance, pill);
	}

	public static long failureLoss(CultivationData data) {
		long required = required(data);
		double fraction = data.isMajorBreakthrough() ? 0.25D : 0.15D;
		return Math.max(1L, Math.round(required * fraction));
	}

	public record BreakthroughPreview(
			boolean major,
			int targetRealmIndex,
			int targetLayer,
			int baseChance,
			int techniqueBonus,
			int pillBonus,
			int totalChance,
			PillType pill
	) {
		public boolean hasPillBonus() {
			return pillBonus > 0;
		}
	}
}
