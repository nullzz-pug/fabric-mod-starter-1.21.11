package com.xianxia;

import com.xianxia.command.XianxiaCommands;
import com.xianxia.entity.SpiritBeast;
import com.xianxia.network.ActionC2SPayload;
import com.xianxia.network.MeditationS2CPayload;
import com.xianxia.network.XianxiaNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class ForgeEvents {
	@SubscribeEvent
	public void onRegisterCommands(RegisterCommandsEvent event) {
		XianxiaCommands.registerCommands(event.getDispatcher());
	}

	@SubscribeEvent
	public void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player) {
			CultivationManager.tickPlayer(player);
		}
	}

	@SubscribeEvent
	public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			CultivationManager.onPlayerLogin(player);
		}
	}

	@SubscribeEvent
	public void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			CultivationManager.sendSync(player);
			QuestManager.sync(player);
			XianxiaNetworking.sendTo(player, new MeditationS2CPayload(player.getId(), CultivationManager.get(player).meditating()));
		}
	}

	@SubscribeEvent
	public void onClone(PlayerEvent.Clone event) {
		if (event.isWasDeath() && event.getOriginal() != null && event.getEntity() != null) {
			ModAttachments.copyOnDeath(event.getOriginal(), event.getEntity());
		}
	}

	@SubscribeEvent
	public void onLivingDeath(LivingDeathEvent event) {
		if (!(event.getEntity() instanceof SpiritBeast beast)) return;
		DamageSource source = event.getSource();
		Player killer = source.getEntity() instanceof Player p ? p : null;
		if (killer == null && source.getDirectEntity() instanceof Player p) killer = p;
		if (killer instanceof ServerPlayer serverPlayer) {
			QuestManager.onBeastKilled(serverPlayer, beast.isAlphaBeast());
		}
	}
}
