package com.xianxia;

import com.xianxia.command.XianxiaCommands;
import com.xianxia.network.XianxiaNetworking;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class XianxiaMod implements ModInitializer {
	public static final String MOD_ID = "xianxia";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModAttachments.register();
		ModEntities.register();
		ModItems.register();
		XianxiaNetworking.registerCommon();
		CultivationManager.registerEvents();
		XianxiaCommands.register();
		LOGGER.info("凡尘仙途已开启：十一重境界、丹药功法、十三项任务与七种群系魔兽已载入。");
	}
}
