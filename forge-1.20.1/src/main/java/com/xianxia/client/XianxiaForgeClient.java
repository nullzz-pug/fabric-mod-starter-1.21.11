package com.xianxia.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.xianxia.ModEntities;
import com.xianxia.ModItems;
import com.xianxia.XianxiaForge;
import com.xianxia.network.ActionC2SPayload;
import com.xianxia.network.XianxiaNetworking;
import com.xianxia.updater.client.UpdateClientContext;
import com.xianxia.updater.client.UpdateScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = XianxiaForge.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class XianxiaForgeClient {
	public static final String KEY_CATEGORY = "key.categories.xianxia.general";
	public static KeyMapping meditateKey;
	public static KeyMapping breakthroughKey;
	public static KeyMapping techniqueKey;
	public static KeyMapping hudKey;
	private static final XianxiaHud HUD = new XianxiaHud();

	private XianxiaForgeClient() {
	}

	public static void init() {
		String version = ModList.get().getModContainerById(XianxiaForge.MOD_ID)
				.map(c -> c.getModInfo().getVersion().toString()).orElse("1.2.0");
		UpdateClientContext.configure("forge-1.20.1", version, FMLPaths.GAMEDIR.get());
		MinecraftForge.EVENT_BUS.register(ClientEvents.class);
	}

	@SubscribeEvent
	public static void registerKeys(RegisterKeyMappingsEvent event) {
		meditateKey = new KeyMapping("key.xianxia.meditate", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, KEY_CATEGORY);
		breakthroughKey = new KeyMapping("key.xianxia.breakthrough", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, KEY_CATEGORY);
		techniqueKey = new KeyMapping("key.xianxia.technique", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, KEY_CATEGORY);
		hudKey = new KeyMapping("key.xianxia.toggle_hud", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, KEY_CATEGORY);
		event.register(meditateKey);
		event.register(breakthroughKey);
		event.register(techniqueKey);
		event.register(hudKey);
	}

	@SubscribeEvent
	public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(SpiritBeastModel.LAYER_WOLF, () -> SpiritBeastModel.createBodyLayer(0));
		event.registerLayerDefinition(SpiritBeastModel.LAYER_RHINO, () -> SpiritBeastModel.createBodyLayer(1));
		event.registerLayerDefinition(SpiritBeastModel.LAYER_FOX, () -> SpiritBeastModel.createBodyLayer(2));
		event.registerLayerDefinition(SpiritBeastModel.LAYER_LION, () -> SpiritBeastModel.createBodyLayer(3));
		event.registerLayerDefinition(SpiritBeastModel.LAYER_BEAR, () -> SpiritBeastModel.createBodyLayer(4));
		event.registerLayerDefinition(FrostApeModel.LAYER, FrostApeModel::createBodyLayer);
		event.registerLayerDefinition(ThunderRocModel.LAYER, ThunderRocModel::createBodyLayer);
		event.registerLayerDefinition(MeditationEyelidsModel.LAYER, MeditationEyelidsModel::createBodyLayer);
	}

	@SubscribeEvent
	@SuppressWarnings({"unchecked", "rawtypes"})
	public static void addLayers(EntityRenderersEvent.AddLayers event) {
		for (String skin : event.getSkins()) {
			Object renderer = event.getSkin(skin);
			if (renderer instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer playerRenderer) {
				playerRenderer.addLayer(new MeditationEyelidsLayer(playerRenderer, new MeditationEyelidsModel(event.getContext().bakeLayer(MeditationEyelidsModel.LAYER))));
			}
		}
	}

	@SubscribeEvent
	public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(ModEntities.SPIRIT_WOLF.get(), context -> new SpiritBeastRenderer(context, SpiritBeastModel.LAYER_WOLF, 1.0F, XianxiaForge.id("textures/entity/spirit_wolf.png")));
		event.registerEntityRenderer(ModEntities.IRONHIDE_RHINO.get(), context -> new SpiritBeastRenderer(context, SpiritBeastModel.LAYER_RHINO, 1.35F, XianxiaForge.id("textures/entity/ironhide_rhino.png")));
		event.registerEntityRenderer(ModEntities.PHANTOM_FOX.get(), context -> new SpiritBeastRenderer(context, SpiritBeastModel.LAYER_FOX, 0.95F, XianxiaForge.id("textures/entity/phantom_fox.png")));
		event.registerEntityRenderer(ModEntities.BLAZING_LION.get(), context -> new SpiritBeastRenderer(context, SpiritBeastModel.LAYER_LION, 1.75F, XianxiaForge.id("textures/entity/blazing_lion.png")));
		event.registerEntityRenderer(ModEntities.GLOOM_BEAR.get(), context -> new SpiritBeastRenderer(context, SpiritBeastModel.LAYER_BEAR, 2.1F, XianxiaForge.id("textures/entity/gloom_bear.png")));
		event.registerEntityRenderer(ModEntities.FROST_APE.get(), context -> new GenericBeastRenderer<>(context, new FrostApeModel<>(context.bakeLayer(FrostApeModel.LAYER), 1.55F), 1.0F, XianxiaForge.id("textures/entity/frost_ape.png")));
		event.registerEntityRenderer(ModEntities.THUNDER_ROC.get(), context -> new GenericBeastRenderer<>(context, new ThunderRocModel<>(context.bakeLayer(ThunderRocModel.LAYER), 1.35F), 0.85F, XianxiaForge.id("textures/entity/thunder_roc.png")));
	}

	@SubscribeEvent
	public static void registerOverlays(RegisterGuiOverlaysEvent event) {
		event.registerAboveAll("xianxia_hud", (gui, graphics, partialTick, width, height) -> HUD.render(graphics, width, height, partialTick));
	}

	public static final class ClientEvents {
		private ClientEvents() {}

		@SubscribeEvent
		public static void onTick(TickEvent.ClientTickEvent event) {
			if (event.phase != TickEvent.Phase.END) return;
			Minecraft client = Minecraft.getInstance();
			if (client.player == null) return;
			while (meditateKey != null && meditateKey.consumeClick()) XianxiaNetworking.sendToServer(new ActionC2SPayload(ActionC2SPayload.Action.TOGGLE_MEDITATION));
			while (breakthroughKey != null && breakthroughKey.consumeClick()) XianxiaNetworking.sendToServer(new ActionC2SPayload(ActionC2SPayload.Action.ATTEMPT_BREAKTHROUGH));
			while (techniqueKey != null && techniqueKey.consumeClick()) XianxiaNetworking.sendToServer(new ActionC2SPayload(ActionC2SPayload.Action.CAST_TECHNIQUE));
			while (hudKey != null && hudKey.consumeClick()) {
				boolean shown = XianxiaHud.toggle();
				client.player.displayClientMessage(Component.literal(shown ? "修炼面板已显示" : "修炼面板已隐藏（按 H 恢复）").withStyle(shown ? ChatFormatting.GOLD : ChatFormatting.GRAY), true);
			}
		}

		@SubscribeEvent
		public static void onScreenInit(ScreenEvent.Init.Post event) {
			if (event.getScreen() instanceof TitleScreen screen) {
				int w = screen.width;
				int h = screen.height;
				Button button = Button.builder(Component.literal("凡尘仙途 · 检查更新"), b -> Minecraft.getInstance().setScreen(new UpdateScreen()))
						.bounds(w / 2 - 100, h - 54, 200, 20).build();
				event.addListener(button);
			}
		}

		@SubscribeEvent
		public static void onRightClick(PlayerInteractEvent.RightClickItem event) {
			if (event.getItemStack().is(ModItems.QUEST_BOOK.get())) {
				if (event.getLevel().isClientSide()) Minecraft.getInstance().setScreen(new QuestBookScreen());
				event.setCanceled(true);
				event.setCancellationResult(InteractionResult.SUCCESS);
			}
		}

		@SubscribeEvent
		public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
			ClientMeditationState.clear();
			ClientQuestState.clear();
		}
	}
}