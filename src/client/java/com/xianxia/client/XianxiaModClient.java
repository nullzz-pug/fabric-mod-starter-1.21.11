package com.xianxia.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.xianxia.ModEntities;
import com.xianxia.ModItems;
import com.xianxia.XianxiaMod;
import com.xianxia.network.ActionC2SPayload;
import com.xianxia.network.BreakthroughS2CPayload;
import com.xianxia.network.MeditationS2CPayload;
import com.xianxia.network.QuestSyncS2CPayload;
import com.xianxia.network.SyncS2CPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import org.lwjgl.glfw.GLFW;

public class XianxiaModClient implements ClientModInitializer {
	public static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(XianxiaMod.id("general"));
	public static KeyMapping meditateKey;
	public static KeyMapping breakthroughKey;
	public static KeyMapping techniqueKey;
	public static KeyMapping hudKey;

	@Override
	public void onInitializeClient() {
		EntityModelLayerRegistry.registerModelLayer(SpiritBeastModel.LAYER_WOLF, () -> SpiritBeastModel.createBodyLayer(0));
		EntityModelLayerRegistry.registerModelLayer(SpiritBeastModel.LAYER_RHINO, () -> SpiritBeastModel.createBodyLayer(1));
		EntityModelLayerRegistry.registerModelLayer(SpiritBeastModel.LAYER_FOX, () -> SpiritBeastModel.createBodyLayer(2));
		EntityModelLayerRegistry.registerModelLayer(SpiritBeastModel.LAYER_LION, () -> SpiritBeastModel.createBodyLayer(3));
		EntityModelLayerRegistry.registerModelLayer(SpiritBeastModel.LAYER_BEAR, () -> SpiritBeastModel.createBodyLayer(4));
		EntityModelLayerRegistry.registerModelLayer(FrostApeModel.LAYER, FrostApeModel::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(ThunderRocModel.LAYER, ThunderRocModel::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(MeditationEyelidsModel.LAYER, MeditationEyelidsModel::createBodyLayer);

		EntityRendererRegistry.register(ModEntities.SPIRIT_WOLF,
				context -> new SpiritBeastRenderer(context, SpiritBeastModel.LAYER_WOLF, 1.0F, XianxiaMod.id("textures/entity/spirit_wolf.png")));
		EntityRendererRegistry.register(ModEntities.IRONHIDE_RHINO,
				context -> new SpiritBeastRenderer(context, SpiritBeastModel.LAYER_RHINO, 1.35F, XianxiaMod.id("textures/entity/ironhide_rhino.png")));
		EntityRendererRegistry.register(ModEntities.PHANTOM_FOX,
				context -> new SpiritBeastRenderer(context, SpiritBeastModel.LAYER_FOX, 0.95F, XianxiaMod.id("textures/entity/phantom_fox.png")));
		EntityRendererRegistry.register(ModEntities.BLAZING_LION,
				context -> new SpiritBeastRenderer(context, SpiritBeastModel.LAYER_LION, 1.75F, XianxiaMod.id("textures/entity/blazing_lion.png")));
		EntityRendererRegistry.register(ModEntities.GLOOM_BEAR,
				context -> new SpiritBeastRenderer(context, SpiritBeastModel.LAYER_BEAR, 2.1F, XianxiaMod.id("textures/entity/gloom_bear.png")));
		EntityRendererRegistry.register(ModEntities.FROST_APE,
				context -> new GenericBeastRenderer<>(context, new FrostApeModel(context.bakeLayer(FrostApeModel.LAYER), 1.55F), 1.0F,
						XianxiaMod.id("textures/entity/frost_ape.png")));
		EntityRendererRegistry.register(ModEntities.THUNDER_ROC,
				context -> new GenericBeastRenderer<>(context, new ThunderRocModel(context.bakeLayer(ThunderRocModel.LAYER), 1.35F), 0.85F,
						XianxiaMod.id("textures/entity/thunder_roc.png")));

		LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
			if (entityType == EntityType.PLAYER && renderer instanceof AvatarRenderer<?> avatarRenderer) {
				addEyelidLayer(helper, avatarRenderer, new MeditationEyelidsModel(context.bakeLayer(MeditationEyelidsModel.LAYER)));
			}
		});

		UseItemCallback.EVENT.register((player, level, hand) -> {
			if (player.getItemInHand(hand).is(ModItems.QUEST_BOOK)) {
				if (level.isClientSide()) {
					Minecraft.getInstance().setScreen(new QuestBookScreen());
				}
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.PASS;
		});

		meditateKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.xianxia.meditate", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, KEY_CATEGORY));
		breakthroughKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.xianxia.breakthrough", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, KEY_CATEGORY));
		techniqueKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.xianxia.technique", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, KEY_CATEGORY));
		hudKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.xianxia.toggle_hud", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, KEY_CATEGORY));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player == null) {
				return;
			}
			while (meditateKey.consumeClick()) {
				sendAction(ActionC2SPayload.Action.TOGGLE_MEDITATION);
			}
			while (breakthroughKey.consumeClick()) {
				sendAction(ActionC2SPayload.Action.ATTEMPT_BREAKTHROUGH);
			}
			while (techniqueKey.consumeClick()) {
				sendAction(ActionC2SPayload.Action.CAST_TECHNIQUE);
			}
			while (hudKey.consumeClick()) {
				boolean shown = XianxiaHud.toggle();
				client.player.displayClientMessage(Component.literal(shown ? "修炼面板已显示" : "修炼面板已隐藏（按 H 恢复）")
						.withStyle(shown ? ChatFormatting.GOLD : ChatFormatting.GRAY), true);
			}
		});

		ClientPlayNetworking.registerGlobalReceiver(SyncS2CPayload.TYPE, (payload, context) ->
				context.client().execute(() -> {
					ClientCultivationState.update(payload);
					ClientMeditationState.setLocal(payload.meditating());
				}));
		ClientPlayNetworking.registerGlobalReceiver(BreakthroughS2CPayload.TYPE, (payload, context) ->
				context.client().execute(() -> ClientCultivationState.startBreakthrough(payload)));
		ClientPlayNetworking.registerGlobalReceiver(MeditationS2CPayload.TYPE, (payload, context) ->
				context.client().execute(() -> ClientMeditationState.set(payload.entityId(), payload.meditating())));
		ClientPlayNetworking.registerGlobalReceiver(QuestSyncS2CPayload.TYPE, (payload, context) ->
				context.client().execute(() -> ClientQuestState.update(payload.claimedMask(), payload.progress())));

		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			ClientMeditationState.clear();
			ClientQuestState.clear();
		});

		HudRenderCallback.EVENT.register(new XianxiaHud());
		UpdateFabricHooks.register();
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void addEyelidLayer(LivingEntityFeatureRendererRegistrationCallback.RegistrationHelper helper,
			AvatarRenderer<?> renderer, MeditationEyelidsModel model) {
		RenderLayer layer = new MeditationEyelidsLayer((RenderLayerParent) renderer, model);
		helper.register(layer);
	}

	private static void sendAction(ActionC2SPayload.Action action) {
		if (ClientPlayNetworking.canSend(ActionC2SPayload.TYPE)) {
			ClientPlayNetworking.send(new ActionC2SPayload(action));
		}
	}
}
