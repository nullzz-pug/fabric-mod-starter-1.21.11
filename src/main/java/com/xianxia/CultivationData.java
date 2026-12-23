package com.xianxia;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record CultivationData(
		int realmIndex,
		int layerIndex,
		long cultivation,
		int activeTechnique,
		int learnedMask,
		long xpChangchun,
		long xpQingyuan,
		long xpDayan,
		boolean meditating
) {
	public static final CultivationData EMPTY = new CultivationData(0, 0, 0L, 0, 0, 0L, 0L, 0L, false);

	public static final Codec<CultivationData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.optionalFieldOf("realm", 0).forGetter(CultivationData::realmIndex),
			Codec.INT.optionalFieldOf("layer", 0).forGetter(CultivationData::layerIndex),
			Codec.LONG.optionalFieldOf("cultivation", 0L).forGetter(CultivationData::cultivation),
			Codec.INT.optionalFieldOf("active_technique", 0).forGetter(CultivationData::activeTechnique),
			Codec.INT.optionalFieldOf("learned_mask", 0).forGetter(CultivationData::learnedMask),
			Codec.LONG.optionalFieldOf("xp_changchun", 0L).forGetter(CultivationData::xpChangchun),
			Codec.LONG.optionalFieldOf("xp_qingyuan", 0L).forGetter(CultivationData::xpQingyuan),
			Codec.LONG.optionalFieldOf("xp_dayan", 0L).forGetter(CultivationData::xpDayan),
			Codec.BOOL.optionalFieldOf("meditating", false).forGetter(CultivationData::meditating)
	).apply(instance, CultivationData::new));

	public Realm realm() {
		return Realm.byIndex(realmIndex);
	}

	public Technique activeTechniqueType() {
		return Technique.byIndex(activeTechnique);
	}

	public boolean isMaxRealm() {
		return realm() == Realm.TRUE_IMMORTAL;
	}

	public boolean atLayerCap() {
		return layerIndex >= realm().maxLayers() - 1;
	}

	public boolean isMajorBreakthrough() {
		return !isMaxRealm() && atLayerCap();
	}

	public int stageIndex() {
		return Realm.totalStagesBefore(realm()) + layerIndex;
	}

	public long techniqueXp(Technique technique) {
		return switch (technique) {
			case CHANGCHUN -> xpChangchun;
			case QINGYUAN -> xpQingyuan;
			case DAYAN -> xpDayan;
			default -> 0L;
		};
	}

	public CultivationData withRealm(int newRealm, int newLayer) {
		return new CultivationData(newRealm, newLayer, 0L, activeTechnique, learnedMask,
				xpChangchun, xpQingyuan, xpDayan, false);
	}

	public CultivationData withCultivation(long newCultivation) {
		return new CultivationData(realmIndex, layerIndex, Math.max(0L, newCultivation), activeTechnique, learnedMask,
				xpChangchun, xpQingyuan, xpDayan, meditating);
	}

	public CultivationData withMeditating(boolean value) {
		return new CultivationData(realmIndex, layerIndex, cultivation, activeTechnique, learnedMask,
				xpChangchun, xpQingyuan, xpDayan, value);
	}

	public CultivationData learn(Technique technique) {
		if (technique == Technique.NONE) {
			return this;
		}
		return new CultivationData(realmIndex, layerIndex, cultivation, technique.ordinal(),
				learnedMask | technique.mask(), xpChangchun, xpQingyuan, xpDayan, false);
	}

	public CultivationData withActiveTechnique(Technique technique) {
		if (!technique.isLearned(learnedMask)) {
			return this;
		}
		return new CultivationData(realmIndex, layerIndex, cultivation, technique.ordinal(), learnedMask,
				xpChangchun, xpQingyuan, xpDayan, meditating);
	}

	public CultivationData withTechniqueXp(Technique technique, long newXp) {
		long capped = Math.min(newXp, Technique.totalXpForLevel(Technique.MAX_LEVEL));
		return switch (technique) {
			case CHANGCHUN -> new CultivationData(realmIndex, layerIndex, cultivation, activeTechnique, learnedMask,
					capped, xpQingyuan, xpDayan, meditating);
			case QINGYUAN -> new CultivationData(realmIndex, layerIndex, cultivation, activeTechnique, learnedMask,
					xpChangchun, capped, xpDayan, meditating);
			case DAYAN -> new CultivationData(realmIndex, layerIndex, cultivation, activeTechnique, learnedMask,
					xpChangchun, xpQingyuan, capped, meditating);
			default -> this;
		};
	}
}
