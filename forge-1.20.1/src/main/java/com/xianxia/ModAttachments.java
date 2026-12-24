package com.xianxia;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/** Persistent player data for the Forge build, stored in the player's Forge persistent NBT. */
public final class ModAttachments {
	private static final String CULTIVATION_KEY = "xianxia_cultivation_v1";
	private static final String QUESTS_KEY = "xianxia_quests_v1";

	private ModAttachments() {
	}

	public static CultivationData getCultivation(Player player) {
		CompoundTag tag = player.getPersistentData().getCompound(CULTIVATION_KEY);
		if (tag.isEmpty()) return CultivationData.EMPTY;
		return new CultivationData(
				tag.getInt("realm"), tag.getInt("layer"), tag.getLong("cultivation"),
				tag.getInt("active_technique"), tag.getInt("learned_mask"),
				tag.getLong("xp_changchun"), tag.getLong("xp_qingyuan"), tag.getLong("xp_dayan"),
				tag.getBoolean("meditating"));
	}

	public static void setCultivation(Player player, CultivationData data) {
		CompoundTag tag = new CompoundTag();
		tag.putInt("realm", data.realmIndex());
		tag.putInt("layer", data.layerIndex());
		tag.putLong("cultivation", data.cultivation());
		tag.putInt("active_technique", data.activeTechnique());
		tag.putInt("learned_mask", data.learnedMask());
		tag.putLong("xp_changchun", data.xpChangchun());
		tag.putLong("xp_qingyuan", data.xpQingyuan());
		tag.putLong("xp_dayan", data.xpDayan());
		tag.putBoolean("meditating", data.meditating());
		player.getPersistentData().put(CULTIVATION_KEY, tag);
	}

	public static QuestData getQuests(Player player) {
		CompoundTag tag = player.getPersistentData().getCompound(QUESTS_KEY);
		if (tag.isEmpty()) return QuestData.EMPTY;
		return new QuestData(tag.getInt("claimed_mask"), tag.getLong("meditation_cycles"),
				tag.getLong("pills_consumed"), tag.getLong("breakthroughs"), tag.getLong("beast_kills"),
				tag.getLong("alpha_beast_kills"));
	}

	public static void setQuests(Player player, QuestData data) {
		CompoundTag tag = new CompoundTag();
		tag.putInt("claimed_mask", data.claimedMask());
		tag.putLong("meditation_cycles", data.meditationCycles());
		tag.putLong("pills_consumed", data.pillsConsumed());
		tag.putLong("breakthroughs", data.breakthroughs());
		tag.putLong("beast_kills", data.beastKills());
		tag.putLong("alpha_beast_kills", data.alphaBeastKills());
		player.getPersistentData().put(QUESTS_KEY, tag);
	}

	public static void copyOnDeath(Player original, Player replacement) {
		CompoundTag oldData = original.getPersistentData();
		CompoundTag newData = replacement.getPersistentData();
		if (oldData.contains(CULTIVATION_KEY)) {
			CultivationData data = getCultivation(original).withMeditating(false);
			setCultivation(replacement, data);
		}
		if (oldData.contains(QUESTS_KEY)) {
			setQuests(replacement, getQuests(original));
		}
	}

	public static void register() {
		// NBT-backed data requires no registry.
	}
}
