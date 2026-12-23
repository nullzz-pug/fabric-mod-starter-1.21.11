package com.xianxia.item;

import com.xianxia.CultivationData;
import com.xianxia.CultivationManager;
import com.xianxia.CultivationRules;
import com.xianxia.PillType;
import com.xianxia.QuestManager;
import com.xianxia.Realm;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

public class PillItem extends Item {
	private final PillType type;

	public PillItem(PillType type, Properties properties) {
		super(properties);
		this.type = type;
	}

	public PillType pillType() {
		return type;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		if (!(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.PASS;
		}
		if (type.category() == PillType.Category.BREAKTHROUGH) {
			serverPlayer.displayClientMessage(Component.literal("「" + type.displayName() + "」需在破境时由药力自动护持，按 B 尝试突破。")
					.withStyle(ChatFormatting.GOLD), false);
			return InteractionResult.SUCCESS;
		}
		CultivationData data = CultivationManager.get(serverPlayer);
		if (data.isMaxRealm() || !type.applicableAt(data.realmIndex())) {
			serverPlayer.displayClientMessage(Component.literal("药力与当前境界不合，不可强服。")
					.withStyle(ChatFormatting.RED), true);
			return InteractionResult.FAIL;
		}
		if (CultivationRules.isReady(data)) {
			serverPlayer.displayClientMessage(Component.literal("修为已至瓶颈，先按 B 尝试破境，再服丹炼化。")
					.withStyle(ChatFormatting.YELLOW), true);
			return InteractionResult.FAIL;
		}
		float gain = CultivationRules.pillGain(data, type);
		long added = CultivationManager.addCultivation(serverPlayer, data, Math.max(1L, Math.round(gain)));
		if (added <= 0L) {
			serverPlayer.displayClientMessage(Component.literal("此刻无法再炼化药力。").withStyle(ChatFormatting.YELLOW), true);
			return InteractionResult.FAIL;
		}
		stack.shrink(1);
		QuestManager.onPillConsumed(serverPlayer);
		if (type == PillType.JINSUI) {
			serverPlayer.heal(4.0F);
			serverPlayer.removeEffect(MobEffects.POISON);
		}
		serverPlayer.displayClientMessage(Component.literal("服下「" + type.displayName() + "」，修为 +" + added)
				.withStyle(ChatFormatting.AQUA), true);
		serverPlayer.level().playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(),
				SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.45F, 1.35F);
		return InteractionResult.CONSUME;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
			Consumer<Component> tooltip, TooltipFlag flag) {
		tooltip.accept(Component.literal(type.description()).withStyle(ChatFormatting.GRAY));
		if (type.category() == PillType.Category.CULTIVATION) {
			tooltip.accept(Component.literal("修为 +" + type.cultivationGain() + " · 适用："
					+ Realm.byIndex(type.minRealm()).displayName() + " 至 " + Realm.byIndex(type.maxRealm()).displayName())
					.withStyle(ChatFormatting.AQUA));
			tooltip.accept(Component.literal("右键服用；修为圆满时需先破境。").withStyle(ChatFormatting.DARK_GRAY));
		} else {
			tooltip.accept(Component.literal("破境时自动消耗 · 成功率 +" + type.breakthroughBonus() + "%")
					.withStyle(ChatFormatting.GOLD));
			tooltip.accept(Component.literal("目标境界：" + type.targetRealm().displayName()).withStyle(ChatFormatting.DARK_GRAY));
		}
	}
}
