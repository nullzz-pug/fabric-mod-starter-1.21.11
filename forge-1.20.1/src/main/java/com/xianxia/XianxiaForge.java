package com.xianxia;

import com.mojang.logging.LogUtils;
import com.xianxia.network.XianxiaNetworking;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(XianxiaForge.MOD_ID)
public final class XianxiaForge {
	public static final String MOD_ID = "xianxia";
	public static final Logger LOGGER = LogUtils.getLogger();

	public XianxiaForge() {
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		ModItems.ITEMS.register(modBus);
		ModItems.TABS.register(modBus);
		ModEntities.ENTITIES.register(modBus);
		modBus.addListener(ModEntities::registerAttributes);
		modBus.addListener(ModEntities::registerSpawnPlacements);
		XianxiaNetworking.register();
		ModAttachments.register();
		MinecraftForge.EVENT_BUS.register(new ForgeEvents());
		if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT) {
			com.xianxia.client.XianxiaForgeClient.init();
		}
		LOGGER.info("凡尘仙途 Forge 1.20.1 已开启：十一重境界、丹药功法、十三项任务与七种群系魔兽已载入。");
	}

	public static ResourceLocation id(String path) {
		return new ResourceLocation(MOD_ID, path);
	}
}