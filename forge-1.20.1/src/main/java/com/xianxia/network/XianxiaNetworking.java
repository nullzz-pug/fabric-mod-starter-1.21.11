package com.xianxia.network;

import com.xianxia.CultivationManager;
import com.xianxia.QuestDefinition;
import com.xianxia.QuestManager;
import com.xianxia.XianxiaForge;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class XianxiaNetworking {
	private static final String PROTOCOL = "1";
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
			new ResourceLocation(XianxiaForge.MOD_ID, "main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
	private static int nextId = 0;

	private XianxiaNetworking() {
	}

	public static void register() {
		CHANNEL.registerMessage(nextId++, ActionC2SPayload.class,
				(msg, buf) -> buf.writeByte(msg.action().ordinal()),
				buf -> new ActionC2SPayload(ActionC2SPayload.Action.values()[buf.readUnsignedByte() % ActionC2SPayload.Action.values().length]),
				(msg, ctx) -> handle(ctx, () -> CultivationManager.handleAction(sender(ctx), msg.action())));
		CHANNEL.registerMessage(nextId++, QuestClaimC2SPayload.class,
				(msg, buf) -> buf.writeVarInt(msg.questIndex()), buf -> new QuestClaimC2SPayload(buf.readVarInt()),
				(msg, ctx) -> handle(ctx, () -> QuestManager.claim(sender(ctx), msg.questIndex())));
		CHANNEL.registerMessage(nextId++, QuestRequestC2SPayload.class,
				(msg, buf) -> {}, buf -> QuestRequestC2SPayload.INSTANCE,
				(msg, ctx) -> handle(ctx, () -> QuestManager.sync(sender(ctx))));
		CHANNEL.registerMessage(nextId++, SyncS2CPayload.class, XianxiaNetworking::encodeSync, XianxiaNetworking::decodeSync,
				(msg, ctx) -> handle(ctx, () -> com.xianxia.client.ClientNetworkingBridge.receiveSync(msg)));
		CHANNEL.registerMessage(nextId++, BreakthroughS2CPayload.class, XianxiaNetworking::encodeBreakthrough, XianxiaNetworking::decodeBreakthrough,
				(msg, ctx) -> handle(ctx, () -> com.xianxia.client.ClientNetworkingBridge.receiveBreakthrough(msg)));
		CHANNEL.registerMessage(nextId++, MeditationS2CPayload.class, XianxiaNetworking::encodeMeditation, XianxiaNetworking::decodeMeditation,
				(msg, ctx) -> handle(ctx, () -> com.xianxia.client.ClientNetworkingBridge.receiveMeditation(msg)));
		CHANNEL.registerMessage(nextId++, QuestSyncS2CPayload.class, XianxiaNetworking::encodeQuestSync, XianxiaNetworking::decodeQuestSync,
				(msg, ctx) -> handle(ctx, () -> com.xianxia.client.ClientNetworkingBridge.receiveQuestSync(msg)));
	}

	private static ServerPlayer sender(Supplier<NetworkEvent.Context> ctx) {
		return ctx.get().getSender();
	}

	private static void handle(Supplier<NetworkEvent.Context> ctx, Runnable run) {
		NetworkEvent.Context context = ctx.get();
		context.enqueueWork(() -> {
			try {
				run.run();
			} catch (Throwable error) {
				XianxiaForge.LOGGER.error("Error handling xianxia network message", error);
			}
		});
		context.setPacketHandled(true);
	}

	public static void sendToServer(Object payload) {
		CHANNEL.sendToServer(payload);
	}

	public static void sendTo(ServerPlayer player, Object payload) {
		CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), payload);
	}

	private static void encodeSync(SyncS2CPayload p, net.minecraft.network.FriendlyByteBuf buf) {
		buf.writeInt(p.realmIndex()); buf.writeInt(p.layerIndex()); buf.writeLong(p.cultivation()); buf.writeLong(p.techniqueXp());
		buf.writeInt(p.activeTechnique()); buf.writeInt(p.learnedMask()); buf.writeBoolean(p.meditating()); buf.writeLong(p.required());
		buf.writeInt(p.chance()); buf.writeBoolean(p.major()); buf.writeInt(p.pillBonus()); buf.writeBoolean(p.hasPill());
	}

	private static SyncS2CPayload decodeSync(net.minecraft.network.FriendlyByteBuf buf) {
		return new SyncS2CPayload(buf.readInt(), buf.readInt(), buf.readLong(), buf.readLong(), buf.readInt(), buf.readInt(),
				buf.readBoolean(), buf.readLong(), buf.readInt(), buf.readBoolean(), buf.readInt(), buf.readBoolean());
	}

	private static void encodeBreakthrough(BreakthroughS2CPayload p, net.minecraft.network.FriendlyByteBuf buf) {
		buf.writeInt(p.oldRealm()); buf.writeInt(p.oldLayer()); buf.writeInt(p.newRealm()); buf.writeInt(p.newLayer());
		buf.writeBoolean(p.success()); buf.writeBoolean(p.major());
	}

	private static BreakthroughS2CPayload decodeBreakthrough(net.minecraft.network.FriendlyByteBuf buf) {
		return new BreakthroughS2CPayload(buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readBoolean(), buf.readBoolean());
	}

	private static void encodeMeditation(MeditationS2CPayload p, net.minecraft.network.FriendlyByteBuf buf) {
		buf.writeInt(p.entityId()); buf.writeBoolean(p.meditating());
	}

	private static MeditationS2CPayload decodeMeditation(net.minecraft.network.FriendlyByteBuf buf) {
		return new MeditationS2CPayload(buf.readInt(), buf.readBoolean());
	}

	private static void encodeQuestSync(QuestSyncS2CPayload p, net.minecraft.network.FriendlyByteBuf buf) {
		buf.writeInt(p.claimedMask());
		int count = QuestDefinition.values().length;
		buf.writeInt(count);
		for (int i = 0; i < count; i++) buf.writeInt(i < p.progress().length ? p.progress()[i] : 0);
	}

	private static QuestSyncS2CPayload decodeQuestSync(net.minecraft.network.FriendlyByteBuf buf) {
		int mask = buf.readInt(); int count = buf.readInt(); int[] progress = new int[Math.max(0, Math.min(count, 128))];
		for (int i = 0; i < count; i++) { int value = buf.readInt(); if (i < progress.length) progress[i] = value; }
		return new QuestSyncS2CPayload(mask, progress);
	}
}
