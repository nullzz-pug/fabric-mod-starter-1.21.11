package com.xianxia;

import com.xianxia.network.ActionC2SPayload;
import com.xianxia.network.BreakthroughS2CPayload;
import com.xianxia.network.MeditationS2CPayload;
import com.xianxia.network.SyncS2CPayload;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class CultivationManager {
	private static final Map<UUID, Vec3> MEDITATION_ANCHORS = new HashMap<>();
	private static final Map<UUID, Long> SWORD_COOLDOWNS = new HashMap<>();

	private CultivationManager() {
	}

	public static void registerEvents() {
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
				server.execute(() -> {
					ServerPlayer joined = handler.player;
					CultivationData joinedData = get(joined);
					if (joinedData.meditating()) {
						MEDITATION_ANCHORS.remove(joined.getUUID());
						joined.setAttached(ModAttachments.CULTIVATION, joinedData.withMeditating(false));
					}
					sendSync(joined);
					QuestManager.sync(joined);
					for (ServerPlayer online : server.getPlayerList().getPlayers()) {
						sendMeditationState(joined, online, get(online).meditating());
						sendMeditationState(online, joined, get(joined).meditating());
					}
				}));
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			sendSync(newPlayer);
			QuestManager.sync(newPlayer);
			broadcastMeditation(newPlayer, newPlayer.getAttachedOrCreate(ModAttachments.CULTIVATION).meditating());
		});
		QuestManager.registerEvents();
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				tickPlayer(player);
			}
		});
	}

	public static CultivationData get(ServerPlayer player) {
		return player.getAttachedOrCreate(ModAttachments.CULTIVATION);
	}

	public static void set(ServerPlayer player, CultivationData data, boolean sync) {
		boolean wasMeditating = get(player).meditating();
		player.setAttached(ModAttachments.CULTIVATION, data);
		if (wasMeditating != data.meditating()) {
			broadcastMeditation(player, data.meditating());
		}
		if (sync) {
			sendSync(player);
		}
	}

	private static void sendMeditationState(ServerPlayer receiver, ServerPlayer subject, boolean meditating) {
		if (ServerPlayNetworking.canSend(receiver, MeditationS2CPayload.TYPE)) {
			ServerPlayNetworking.send(receiver, new MeditationS2CPayload(subject.getId(), meditating));
		}
	}

	private static void sendMeditationState(ServerPlayer subject, boolean meditating) {
		sendMeditationState(subject, subject, meditating);
	}

	private static void broadcastMeditation(ServerPlayer subject, boolean meditating) {
		if (!(subject.level() instanceof ServerLevel level)) {
			return;
		}
		for (ServerPlayer player : PlayerLookup.world(level)) {
			sendMeditationState(player, subject, meditating);
		}
	}

	public static void sendSync(ServerPlayer player) {
		CultivationData data = get(player);
		CultivationRules.BreakthroughPreview preview = CultivationRules.preview(data, false);
		boolean hasPill = preview.pill() != null && countPill(player, ModItems.pill(preview.pill())) > 0;
		if (hasPill) {
			preview = CultivationRules.preview(data, true);
		}
		long required = CultivationRules.required(data);
		Technique active = data.activeTechniqueType();
		long techXp = data.techniqueXp(active);
		if (ServerPlayNetworking.canSend(player, SyncS2CPayload.TYPE)) {
			ServerPlayNetworking.send(player, new SyncS2CPayload(
					data.realmIndex(), data.layerIndex(), data.cultivation(), techXp,
					data.activeTechnique(), data.learnedMask(), data.meditating(), required,
					preview.totalChance(), preview.major(), preview.pillBonus(), hasPill
			));
		}
	}

	public static void handleAction(ServerPlayer player, ActionC2SPayload.Action action) {
		switch (action) {
			case TOGGLE_MEDITATION -> toggleMeditation(player);
			case ATTEMPT_BREAKTHROUGH -> attemptBreakthrough(player);
			case CAST_TECHNIQUE -> castTechnique(player);
		}
	}

	public static void toggleMeditation(ServerPlayer player) {
		CultivationData data = get(player);
		if (data.isMaxRealm()) {
			player.displayClientMessage(Component.literal("仙途已至真仙，无需再打坐积累修为。").withStyle(ChatFormatting.GOLD), true);
			return;
		}
		boolean start = !data.meditating();
		if (start) {
			MEDITATION_ANCHORS.put(player.getUUID(), player.position());
		} else {
			MEDITATION_ANCHORS.remove(player.getUUID());
		}
		set(player, data.withMeditating(start), true);
		player.displayClientMessage(Component.literal(start
				? "盘膝而坐，吐纳灵气。移动、入水或受击将自动收功。"
				: "收功起身。").withStyle(start ? ChatFormatting.AQUA : ChatFormatting.GRAY), true);
	}

	public static void learnTechnique(ServerPlayer player, CultivationData data, Technique technique) {
		MEDITATION_ANCHORS.remove(player.getUUID());
		CultivationData updated = data.withMeditating(false).learn(technique);
		set(player, updated, true);
		QuestManager.sync(player);
	}

	public static long addCultivation(ServerPlayer player, CultivationData data, long amount) {
		if (data.isMaxRealm() || amount <= 0L) {
			return 0L;
		}
		long required = CultivationRules.required(data);
		long next = Math.min(required, data.cultivation() + amount);
		long added = next - data.cultivation();
		if (added <= 0L) {
			return 0L;
		}
		CultivationData updated = data.withCultivation(next);
		if (next >= required && !data.meditating()) {
			// Keep the state unchanged; the player decides when to attempt breakthrough.
		}
		set(player, updated, true);
		return added;
	}

	public static long addCultivation(ServerPlayer player, long amount) {
		return addCultivation(player, get(player), amount);
	}

	private static CultivationData addTechniqueXp(ServerPlayer player, CultivationData data, long amount, boolean announce) {
		Technique technique = data.activeTechniqueType();
		if (technique == Technique.NONE || !technique.isLearned(data.learnedMask()) || amount <= 0L) {
			return data;
		}
		long oldXp = data.techniqueXp(technique);
		int oldLevel = Technique.progress(oldXp).level();
		long maxXp = Technique.totalXpForLevel(Technique.MAX_LEVEL);
		long newXp = Math.min(maxXp, oldXp + amount);
		CultivationData updated = data.withTechniqueXp(technique, newXp);
		int newLevel = Technique.progress(newXp).level();
		if (announce && newLevel > oldLevel) {
			player.displayClientMessage(Component.literal("功法精进：《" + technique.displayName() + "》晋至第" + newLevel + "层！")
					.withStyle(ChatFormatting.GOLD), true);
			player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
					SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6F, 1.5F);
		}
		if (newLevel != oldLevel) {
			QuestManager.sync(player);
		}
		return updated;
	}

	private static void tickPlayer(ServerPlayer player) {
		CultivationData data = get(player);
		if (!data.meditating()) {
			MEDITATION_ANCHORS.remove(player.getUUID());
			return;
		}
		if (player.tickCount % 10 == 0) {
			Vec3 anchor = MEDITATION_ANCHORS.computeIfAbsent(player.getUUID(), id -> player.position());
			if (player.position().distanceToSqr(anchor) > 0.09D || player.isPassenger() || player.isFallFlying()
					|| player.isInWater() || player.hurtTime > 0) {
				stopMeditation(player, "身形动摇，气机散乱，已自行收功。", ChatFormatting.YELLOW);
				return;
			}
		}
		if (player.tickCount % 40 != 0) {
			return;
		}
		long required = CultivationRules.required(data);
		if (required <= 0L) {
			stopMeditation(player, "仙途已尽，无需再行吐纳。", ChatFormatting.GOLD);
			return;
		}
		long gain = CultivationRules.meditationGain(data);
		CultivationData updated = addTechniqueXp(player, data, CultivationRules.meditationTechniqueXp(data), true);
		updated = updated.withCultivation(Math.min(required, updated.cultivation() + gain));
		boolean reachedBottleneck = updated.cultivation() >= required;
		if (reachedBottleneck) {
			updated = updated.withMeditating(false);
			MEDITATION_ANCHORS.remove(player.getUUID());
		}
		set(player, updated, true);
		QuestManager.onMeditationCycle(player);

		ServerLevel level = (ServerLevel) player.level();
		if (data.realmIndex() >= 5) {
			level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 0.9D, player.getZ(),
					8, 0.35D, 0.55D, 0.35D, 0.04D);
		}
		level.sendParticles(ParticleTypes.ENCHANT, player.getX(), player.getY() + 0.8D, player.getZ(),
				10, 0.45D, 0.65D, 0.45D, 0.05D);

		if (reachedBottleneck) {
			ServerLevel serverLevel = (ServerLevel) player.level();
			serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
					SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 0.6F, 1.2F);
			player.displayClientMessage(Component.literal("修为圆满，气机交感，按 B 尝试破境！")
					.withStyle(ChatFormatting.GOLD), false);
		}
	}

	public static void stopMeditation(ServerPlayer player, String message, ChatFormatting color) {
		CultivationData data = get(player);
		MEDITATION_ANCHORS.remove(player.getUUID());
		if (!data.meditating()) {
			return;
		}
		set(player, data.withMeditating(false), true);
		if (message != null) {
			player.displayClientMessage(Component.literal(message).withStyle(color), true);
		}
	}

	public static void attemptBreakthrough(ServerPlayer player) {
		CultivationData data = get(player);
		if (data.meditating()) {
			MEDITATION_ANCHORS.remove(player.getUUID());
			data = data.withMeditating(false);
		}
		if (data.isMaxRealm()) {
			set(player, data, false);
			player.displayClientMessage(Component.literal("已臻真仙，仙途圆满，再无所破之境。").withStyle(ChatFormatting.GOLD), false);
			return;
		}
		long required = CultivationRules.required(data);
		if (data.cultivation() < required) {
			set(player, data, true);
			player.displayClientMessage(Component.literal("修为不足：还需 " + (required - data.cultivation()) + " 点修为。")
					.withStyle(ChatFormatting.YELLOW), true);
			return;
		}
		CultivationRules.BreakthroughPreview basePreview = CultivationRules.preview(data, false);
		PillType pillType = basePreview.pill();
		boolean hasPill = pillType != null && countPill(player, ModItems.pill(pillType)) > 0;
		CultivationRules.BreakthroughPreview preview = CultivationRules.preview(data, hasPill);
		if (preview.major() && hasPill) {
			consumePill(player, ModItems.pill(pillType));
		}

		int oldRealm = data.realmIndex();
		int oldLayer = data.layerIndex();
		boolean success = player.getRandom().nextInt(100) < preview.totalChance();
		if (success) {
			CultivationData updated = data.withRealm(preview.targetRealmIndex(), preview.targetLayer());
			updated = addTechniqueXp(player, updated, 50L * (updated.realmIndex() + 1), false);
			set(player, updated, true);
			QuestManager.onBreakthrough(player);
			sendBreakthrough(player, oldRealm, oldLayer, updated.realmIndex(), updated.layerIndex(), true, preview.major());
			playBreakthroughEffects(player, preview.major(), true);
			String targetName = Realm.byIndex(updated.realmIndex()).fullName(updated.layerIndex());
			String prefix = preview.major() ? "天地灵气汇聚，成功突破至「" : "灵气冲刷经脉，成功晋入「";
			player.displayClientMessage(Component.literal(prefix + targetName + "」！")
					.withStyle(preview.major() ? ChatFormatting.GOLD : ChatFormatting.AQUA), false);
			if (preview.major()) {
				player.heal(player.getMaxHealth());
				player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
				player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 1));
			}
		} else {
			long loss = CultivationRules.failureLoss(data);
			long remaining = Math.max(0L, data.cultivation() - loss);
			CultivationData updated = data.withCultivation(remaining).withMeditating(false);
			set(player, updated, true);
			sendBreakthrough(player, oldRealm, oldLayer, oldRealm, oldLayer, false, preview.major());
			playBreakthroughEffects(player, preview.major(), false);
			player.displayClientMessage(Component.literal("破境失败，气机反噬，修为 -" + (data.cultivation() - remaining) + "！")
					.withStyle(ChatFormatting.RED), false);
		}
	}

	private static void sendBreakthrough(ServerPlayer player, int oldRealm, int oldLayer, int newRealm, int newLayer,
			boolean success, boolean major) {
		if (ServerPlayNetworking.canSend(player, BreakthroughS2CPayload.TYPE)) {
			ServerPlayNetworking.send(player, new BreakthroughS2CPayload(oldRealm, oldLayer, newRealm, newLayer, success, major));
		}
	}

	private static void playBreakthroughEffects(ServerPlayer player, boolean major, boolean success) {
		ServerLevel level = (ServerLevel) player.level();
		double x = player.getX();
		double y = player.getY();
		double z = player.getZ();
		if (success) {
			level.sendParticles(ParticleTypes.END_ROD, x, y + 0.3D, z, major ? 90 : 35, 0.8D, 1.2D, 0.8D, 0.09D);
			level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y + 0.5D, z, major ? 60 : 25, 0.9D, 1.0D, 0.9D, 0.07D);
			if (major) {
				level.sendParticles(ParticleTypes.FIREWORK, x, y + 1.0D, z, 45, 0.6D, 1.4D, 0.6D, 0.12D);
				level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, x, y + 1.0D, z, 35, 0.8D, 1.2D, 0.8D, 0.2D);
				level.playSound(null, x, y, z, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 1.0F);
				level.playSound(null, x, y, z, SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 0.45F, 1.25F);
			} else {
				level.playSound(null, x, y, z, SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 1.0F);
			}
		} else {
			level.sendParticles(ParticleTypes.SMOKE, x, y + 0.8D, z, major ? 45 : 25, 0.55D, 0.8D, 0.55D, 0.03D);
			level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, x, y + 1.0D, z, 10, 0.35D, 0.5D, 0.35D, 0.04D);
			level.playSound(null, x, y, z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.65F, 0.55F);
		}
	}

	public static void castTechnique(ServerPlayer player) {
		CultivationData data = get(player);
		Technique active = data.activeTechniqueType();
		if (active != Technique.QINGYUAN || !Technique.QINGYUAN.isLearned(data.learnedMask())) {
			player.displayClientMessage(Component.literal("当前功法没有可施展的主动神通。参悟《青元剑诀》后按 R 出剑。")
					.withStyle(ChatFormatting.GRAY), true);
			return;
		}
		long now = player.level().getGameTime();
		long readyAt = SWORD_COOLDOWNS.getOrDefault(player.getUUID(), 0L);
		if (now < readyAt) {
			long seconds = (readyAt - now + 19L) / 20L;
			player.displayClientMessage(Component.literal("剑意未复，尚需 " + seconds + " 秒。").withStyle(ChatFormatting.GRAY), true);
			return;
		}
		if (data.meditating()) {
			MEDITATION_ANCHORS.remove(player.getUUID());
			data = data.withMeditating(false);
		}
		Vec3 eye = player.getEyePosition();
		Vec3 look = player.getLookAngle().normalize();
		LivingEntity target = null;
		double bestScore = Double.NEGATIVE_INFINITY;
		for (LivingEntity candidate : player.level().getEntitiesOfClass(LivingEntity.class,
				player.getBoundingBox().inflate(10.0D), entity -> entity.isAlive() && entity instanceof Enemy)) {
			Vec3 center = candidate.getBoundingBox().getCenter();
			Vec3 delta = center.subtract(eye);
			double distance = delta.length();
			if (distance < 0.1D || distance > 10.5D) {
				continue;
			}
			double dot = delta.scale(1.0D / distance).dot(look);
			if (dot < 0.5D) {
				continue;
			}
			double score = dot - distance * 0.025D;
			if (score > bestScore) {
				bestScore = score;
				target = candidate;
			}
		}
		if (target == null) {
			SWORD_COOLDOWNS.put(player.getUUID(), now + 10L);
			set(player, data, true);
			player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
					SoundEvents.PLAYER_ATTACK_WEAK, SoundSource.PLAYERS, 0.8F, 1.4F);
			player.displayClientMessage(Component.literal("剑意落空：前方十格内没有可斩之敌。").withStyle(ChatFormatting.GRAY), true);
			return;
		}
		ServerLevel level = (ServerLevel) player.level();
		float damage = CultivationRules.swordDamage(data);
		boolean hurt = target.hurtServer(level, player.damageSources().magic(), damage);
		Vec3 end = target.getBoundingBox().getCenter();
		for (int i = 1; i <= 14; i++) {
			double t = i / 14.0D;
			double px = eye.x + (end.x - eye.x) * t;
			double py = eye.y + (end.y - eye.y) * t;
			double pz = eye.z + (end.z - eye.z) * t;
			level.sendParticles(ParticleTypes.ENCHANTED_HIT, px, py, pz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
			if (i % 3 == 0) {
				level.sendParticles(ParticleTypes.END_ROD, px, py, pz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
			}
		}
		level.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 1.25F);
		SWORD_COOLDOWNS.put(player.getUUID(), now + 60L);
		CultivationData updated = addTechniqueXp(player, data, 10L * (data.realmIndex() + 1L), true);
		set(player, updated, true);
		if (hurt) {
			player.displayClientMessage(Component.literal("青元剑诀·剑光斩中目标，造成 " + Math.round(damage * 10.0F) / 10.0F + " 点伤害。")
					.withStyle(ChatFormatting.AQUA), true);
		} else {
			player.displayClientMessage(Component.literal("剑气被目标挡下或未能造成伤害。").withStyle(ChatFormatting.GRAY), true);
		}
	}

	private static int countPill(ServerPlayer player, Item pillItem) {
		if (pillItem == null) {
			return 0;
		}
		Inventory inventory = player.getInventory();
		int count = 0;
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.getItem() == pillItem) {
				count += stack.getCount();
			}
		}
		return count;
	}

	private static void consumePill(ServerPlayer player, Item pillItem) {
		if (pillItem == null) {
			return;
		}
		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.getItem() == pillItem) {
				stack.shrink(1);
				return;
			}
		}
	}

	public static void adminSetRealm(ServerPlayer player, int realmIndex, int zeroBasedLayer) {
		CultivationData data = get(player);
		MEDITATION_ANCHORS.remove(player.getUUID());
		set(player, data.withRealm(realmIndex, zeroBasedLayer), true);
		QuestManager.sync(player);
	}

	public static boolean hasPillForNextBreakthrough(ServerPlayer player, CultivationData data) {
		CultivationRules.BreakthroughPreview preview = CultivationRules.preview(data, false);
		return preview.pill() != null && countPill(player, ModItems.pill(preview.pill())) > 0;
	}
}
