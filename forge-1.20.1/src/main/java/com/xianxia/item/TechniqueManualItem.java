package com.xianxia.item;

import com.xianxia.CultivationData;
import com.xianxia.CultivationManager;
import com.xianxia.Realm;
import com.xianxia.Technique;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class TechniqueManualItem extends Item {
	private final Technique technique;

	public TechniqueManualItem(Technique technique, Properties properties) {
		super(properties);
		this.technique = technique;
	}

	public Technique technique() { return technique; }

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level.isClientSide()) return InteractionResultHolder.success(stack);
		if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResultHolder.pass(stack);
		CultivationData data = CultivationManager.get(serverPlayer);
		if (data.realmIndex() < technique.requiredRealm()) {
			String need = Realm.byIndex(technique.requiredRealm()).displayName();
			serverPlayer.displayClientMessage(Component.literal("境界不足，参悟《" + technique.displayName() + "》需至少达到" + need + "。").withStyle(ChatFormatting.RED), true);
			return InteractionResultHolder.fail(stack);
		}
		boolean newlyLearned = !technique.isLearned(data.learnedMask());
		CultivationManager.learnTechnique(serverPlayer, data, technique);
		serverPlayer.displayClientMessage(Component.literal((newlyLearned ? "参悟《" + technique.displayName() + "》成功，已设为当前功法。" : "已切换当前功法为《" + technique.displayName() + "》。")).withStyle(ChatFormatting.GOLD), !newlyLearned);
		serverPlayer.level().playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.8F, 1.15F);
		return InteractionResultHolder.consume(stack);
	}

	@Override
	public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.literal(technique.description()).withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.literal("参悟境界：" + Realm.byIndex(technique.requiredRealm()).displayName()).withStyle(ChatFormatting.AQUA));
		if (technique == Technique.CHANGCHUN) tooltip.add(Component.literal("当前加成：打坐修炼速度 +8%/层").withStyle(ChatFormatting.GREEN));
		else if (technique == Technique.QINGYUAN) tooltip.add(Component.literal("按 R 消耗 3 秒冷却，斩出剑光。").withStyle(ChatFormatting.GREEN));
		else if (technique == Technique.DAYAN) tooltip.add(Component.literal("当前加成：突破 +2%/层，丹药修为 +4%/层").withStyle(ChatFormatting.GREEN));
		tooltip.add(Component.literal("右键参悟或切换，不消耗玉简，可随时反复切换。").withStyle(ChatFormatting.DARK_GRAY));
	}
}
