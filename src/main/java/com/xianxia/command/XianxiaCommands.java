package com.xianxia.command;

import com.xianxia.CultivationData;
import com.xianxia.CultivationManager;
import com.xianxia.CultivationRules;
import com.xianxia.ModAttachments;
import com.xianxia.PillType;
import com.xianxia.Realm;
import com.xianxia.Technique;
import com.xianxia.network.ActionC2SPayload;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

public final class XianxiaCommands {
	private XianxiaCommands() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> registerCommands(dispatcher));
	}

	private static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("xiuxian")
				.then(Commands.literal("status").executes(context -> status(context.getSource())))
				.then(Commands.literal("meditate").executes(context -> {
					ServerPlayer player = context.getSource().getPlayerOrException();
					CultivationManager.handleAction(player, ActionC2SPayload.Action.TOGGLE_MEDITATION);
					return 1;
				}))
				.then(Commands.literal("breakthrough").executes(context -> {
					ServerPlayer player = context.getSource().getPlayerOrException();
					CultivationManager.handleAction(player, ActionC2SPayload.Action.ATTEMPT_BREAKTHROUGH);
					return 1;
				}))
				.then(Commands.literal("technique").executes(context -> {
					ServerPlayer player = context.getSource().getPlayerOrException();
					CultivationManager.handleAction(player, ActionC2SPayload.Action.CAST_TECHNIQUE);
					return 1;
				}))
				.then(Commands.literal("admin")
						.requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
						.then(Commands.literal("addqi")
								.then(Commands.argument("amount", LongArgumentType.longArg(1L, 1_000_000_000L))
										.executes(context -> addCultivation(context.getSource(),
												LongArgumentType.getLong(context, "amount")))))
						.then(Commands.literal("setrealm")
								.then(Commands.argument("realm", IntegerArgumentType.integer(0, Realm.values().length - 1))
										.then(Commands.argument("layer", IntegerArgumentType.integer(1, 13))
												.executes(context -> setRealm(context.getSource(),
														IntegerArgumentType.getInteger(context, "realm"),
														IntegerArgumentType.getInteger(context, "layer"))))))));
	}

	private static int status(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		ServerPlayer player = source.getPlayerOrException();
		CultivationData data = CultivationManager.get(player);
		long required = CultivationRules.required(data);
		Technique technique = data.activeTechniqueType();
		String techniqueLine;
		if (technique == Technique.NONE) {
			techniqueLine = "功法：未习功法";
		} else {
			Technique.TechProgress progress = Technique.progress(data.techniqueXp(technique));
			techniqueLine = "功法：" + technique.displayName() + " 第" + progress.level() + "层（"
					+ progress.current() + "/" + (progress.maxed() ? "已臻化境" : progress.needed()) + "）";
		}
		source.sendSuccess(() -> Component.literal("══════ 凡尘仙途 ══════").withStyle(ChatFormatting.GOLD), false);
		source.sendSuccess(() -> Component.literal("境界：" + data.realm().fullName(data.layerIndex())).withStyle(ChatFormatting.AQUA), false);
		if (data.isMaxRealm()) {
			source.sendSuccess(() -> Component.literal("修为：仙途圆满，已臻真仙。").withStyle(ChatFormatting.GOLD), false);
		} else {
			boolean hasPill = CultivationManager.hasPillForNextBreakthrough(player, data);
			CultivationRules.BreakthroughPreview preview = CultivationRules.preview(data, hasPill);
			source.sendSuccess(() -> Component.literal("修为：" + data.cultivation() + " / " + required
					+ (CultivationRules.isReady(data) ? "  【可尝试破境】" : "")).withStyle(ChatFormatting.WHITE), false);
			String pillLine = preview.pill() == null ? "无需破境丹" : (hasPill
					? "已备「" + preview.pill().displayName() + "」+" + preview.pillBonus() + "%"
					: "需备「" + preview.pill().displayName() + "」（未持有）");
			final CultivationRules.BreakthroughPreview shownPreview = preview;
			source.sendSuccess(() -> Component.literal((preview.major() ? "大境界突破" : "小境界突破")
					+ " · 成功率 " + shownPreview.totalChance() + "% · " + pillLine).withStyle(ChatFormatting.YELLOW), false);
		}
		source.sendSuccess(() -> Component.literal(techniqueLine).withStyle(ChatFormatting.GREEN), false);
		source.sendSuccess(() -> Component.literal(data.meditating() ? "状态：正在打坐吐纳" : "状态：未打坐").withStyle(ChatFormatting.GRAY), false);
		return 1;
	}

	private static int addCultivation(CommandSourceStack source, long amount) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		ServerPlayer player = source.getPlayerOrException();
		long added = CultivationManager.addCultivation(player, amount);
		source.sendSuccess(() -> Component.literal("已注入修为 +" + added + "（当前境界："
				+ CultivationManager.get(player).realm().fullName(CultivationManager.get(player).layerIndex()) + "）")
				.withStyle(ChatFormatting.AQUA), false);
		return 1;
	}

	private static int setRealm(CommandSourceStack source, int realmIndex, int layerOneBased) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		ServerPlayer player = source.getPlayerOrException();
		Realm realm = Realm.byIndex(realmIndex);
		if (layerOneBased < 1 || layerOneBased > realm.maxLayers()) {
			source.sendFailure(Component.literal(realm.displayName() + "仅有 " + realm.maxLayers() + " 个小境界。"));
			return 0;
		}
		CultivationManager.adminSetRealm(player, realmIndex, layerOneBased - 1);
		source.sendSuccess(() -> Component.literal("已将境界设为：" + realm.fullName(layerOneBased - 1)).withStyle(ChatFormatting.GOLD), false);
		return 1;
	}
}
