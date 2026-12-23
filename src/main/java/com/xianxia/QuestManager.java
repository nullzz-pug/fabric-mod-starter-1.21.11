package com.xianxia;

import com.xianxia.entity.SpiritBeast;
import com.xianxia.network.QuestSyncS2CPayload;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class QuestManager {
	private QuestManager() {
	}

	public static void registerEvents() {
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
			if (!(entity instanceof SpiritBeast beast)) {
				return;
			}
			Player killer = damageSource.getEntity() instanceof Player p ? p : null;
			if (killer == null && damageSource.getDirectEntity() instanceof Player p) {
				killer = p;
			}
			if (killer instanceof ServerPlayer serverPlayer) {
				onBeastKilled(serverPlayer, beast.isAlphaBeast());
			}
		});
	}

	public static QuestData get(ServerPlayer player) {
		return player.getAttachedOrCreate(ModAttachments.QUESTS);
	}

	public static void onMeditationCycle(ServerPlayer player) {
		QuestData data = get(player).addMeditationCycle();
		player.setAttached(ModAttachments.QUESTS, data);
		sync(player);
	}

	public static void onPillConsumed(ServerPlayer player) {
		QuestData data = get(player).addPillConsumed();
		player.setAttached(ModAttachments.QUESTS, data);
		sync(player);
	}

	public static void onBreakthrough(ServerPlayer player) {
		QuestData data = get(player).addBreakthrough();
		player.setAttached(ModAttachments.QUESTS, data);
		sync(player);
	}

	public static void onBeastKilled(ServerPlayer player, boolean alpha) {
		QuestData data = get(player).addBeastKill(alpha);
		player.setAttached(ModAttachments.QUESTS, data);
		sync(player);
	}

	public static long rawProgress(QuestDefinition definition, CultivationData cultivation, QuestData quests) {
		return switch (definition.metric()) {
			case MEDITATION -> quests.meditationCycles();
			case BEAST_KILLS -> quests.beastKills();
			case ALPHA_KILLS -> quests.alphaBeastKills();
			case PILLS_CONSUMED -> quests.pillsConsumed();
			case REALM -> cultivation.stageIndex();
			case QINGYUAN_LEVEL -> {
				if (!Technique.QINGYUAN.isLearned(cultivation.learnedMask())) {
					yield 0L;
				}
				yield Technique.progress(cultivation.techniqueXp(Technique.QINGYUAN)).level();
			}
		};
	}

	public static boolean isCompleted(QuestDefinition definition, CultivationData cultivation, QuestData quests) {
		return rawProgress(definition, cultivation, quests) >= definition.target();
	}

	public static int displayedProgress(QuestDefinition definition, CultivationData cultivation, QuestData quests) {
		if (definition.booleanStyle()) {
			return isCompleted(definition, cultivation, quests) ? 1 : 0;
		}
		long raw = rawProgress(definition, cultivation, quests);
		return (int) Math.max(0L, Math.min((long) Integer.MAX_VALUE, Math.min(raw, definition.target())));
	}

	public static void sync(ServerPlayer player) {
		if (!ServerPlayNetworking.canSend(player, QuestSyncS2CPayload.TYPE)) {
			return;
		}
		CultivationData cultivation = CultivationManager.get(player);
		QuestData quests = get(player);
		QuestDefinition[] definitions = QuestDefinition.values();
		int[] progress = new int[definitions.length];
		for (int i = 0; i < definitions.length; i++) {
			progress[i] = displayedProgress(definitions[i], cultivation, quests);
		}
		ServerPlayNetworking.send(player, new QuestSyncS2CPayload(quests.claimedMask(), progress));
	}

	public static void claim(ServerPlayer player, int index) {
		QuestDefinition[] definitions = QuestDefinition.values();
		if (index < 0 || index >= definitions.length) {
			return;
		}
		QuestDefinition definition = definitions[index];
		CultivationData cultivation = CultivationManager.get(player);
		QuestData quests = get(player);
		if (quests.isClaimed(index)) {
			player.displayClientMessage(Component.literal("该任务奖励已经领取过了。").withStyle(ChatFormatting.GRAY), true);
			return;
		}
		if (!isCompleted(definition, cultivation, quests)) {
			player.displayClientMessage(Component.literal("任务尚未完成：" + definition.objective()).withStyle(ChatFormatting.RED), true);
			return;
		}
		quests = quests.withClaimed(index);
		player.setAttached(ModAttachments.QUESTS, quests);
		for (QuestDefinition.Reward reward : definition.rewards()) {
			ItemStack stack = new ItemStack(ModItems.resolve(reward.itemId()), reward.count());
			if (!player.addItem(stack)) {
				player.drop(stack, false);
			}
		}
		sync(player);
		player.displayClientMessage(Component.literal("完成任务「" + definition.title() + "」，获得：")
				.append(definition.rewardComponent()).withStyle(ChatFormatting.GOLD), false);
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.8F, 1.15F);
	}
}
