package com.xianxia.client;

import com.xianxia.updater.client.UpdateClientContext;
import com.xianxia.updater.client.UpdateScreen;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

final class UpdateFabricHooks {
	private UpdateFabricHooks() {
	}

	static void register() {
		String version = FabricLoader.getInstance().getModContainer("xianxia")
				.map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("1.2.0");
		UpdateClientContext.configure("fabric-1.21.11", version, FabricLoader.getInstance().getGameDir());
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof TitleScreen) {
				Button button = Button.builder(Component.literal("凡尘仙途 · 检查更新"), b -> client.setScreen(new UpdateScreen()))
						.bounds(scaledWidth / 2 - 100, scaledHeight - 54, 200, 20).build();
				Screens.getButtons(screen).add(button);
			}
		});
	}
}
