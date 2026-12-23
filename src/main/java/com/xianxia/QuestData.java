package com.xianxia;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record QuestData(
		int claimedMask,
		long meditationCycles,
		long pillsConsumed,
		long breakthroughs,
		long beastKills,
		long alphaBeastKills
) {
	public static final QuestData EMPTY = new QuestData(0, 0L, 0L, 0L, 0L, 0L);

	public static final Codec<QuestData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.optionalFieldOf("claimed_mask", 0).forGetter(QuestData::claimedMask),
			Codec.LONG.optionalFieldOf("meditation_cycles", 0L).forGetter(QuestData::meditationCycles),
			Codec.LONG.optionalFieldOf("pills_consumed", 0L).forGetter(QuestData::pillsConsumed),
			Codec.LONG.optionalFieldOf("breakthroughs", 0L).forGetter(QuestData::breakthroughs),
			Codec.LONG.optionalFieldOf("beast_kills", 0L).forGetter(QuestData::beastKills),
			Codec.LONG.optionalFieldOf("alpha_beast_kills", 0L).forGetter(QuestData::alphaBeastKills)
	).apply(instance, QuestData::new));

	public boolean isClaimed(int index) {
		return index >= 0 && index < 31 && (claimedMask & (1 << index)) != 0;
	}

	public QuestData withClaimed(int index) {
		return new QuestData(claimedMask | (1 << index), meditationCycles, pillsConsumed, breakthroughs, beastKills, alphaBeastKills);
	}

	public QuestData addMeditationCycle() {
		return new QuestData(claimedMask, meditationCycles + 1L, pillsConsumed, breakthroughs, beastKills, alphaBeastKills);
	}

	public QuestData addPillConsumed() {
		return new QuestData(claimedMask, meditationCycles, pillsConsumed + 1L, breakthroughs, beastKills, alphaBeastKills);
	}

	public QuestData addBreakthrough() {
		return new QuestData(claimedMask, meditationCycles, pillsConsumed, breakthroughs + 1L, beastKills, alphaBeastKills);
	}

	public QuestData addBeastKill(boolean alpha) {
		return new QuestData(claimedMask, meditationCycles, pillsConsumed, breakthroughs, beastKills + 1L,
				alphaBeastKills + (alpha ? 1L : 0L));
	}
}
