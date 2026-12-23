package com.xianxia.client;

import com.xianxia.Realm;
import com.xianxia.Technique;
import com.xianxia.network.SyncS2CPayload;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.DeltaTracker;

public final class XianxiaHud implements HudRenderCallback {
	private static final int PANEL_WIDTH = 206;
	private static final int PANEL_HEIGHT = 64;

	@Override
	public void onHudRender(GuiGraphics graphics, DeltaTracker deltaTracker) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || client.options.hideGui) {
			return;
		}
		long now = System.currentTimeMillis();
		BreakthroughAnimation animation = ClientCultivationState.animation();
		if (animation != null) {
			if (animation.finished(now)) {
				ClientCultivationState.clearAnimation();
			} else {
				animation.render(graphics, client.font, now);
			}
		}
		SyncS2CPayload data = ClientCultivationState.current();
		if (data == null) {
			return;
		}
		Font font = client.font;
		int x = 8;
		int y = 8;
		int right = x + PANEL_WIDTH;
		int bottom = y + PANEL_HEIGHT;
		graphics.fill(x, y, right, bottom, 0xB80A0F18);
		graphics.fill(x + 1, y + 1, right - 1, bottom - 1, 0x66141F2E);
		graphics.renderOutline(x, y, PANEL_WIDTH, PANEL_HEIGHT, 0xD8D5B15A);

		Realm realm = Realm.byIndex(data.realmIndex());
		String title = "凡尘仙途 · " + realm.fullName(data.layerIndex());
		graphics.drawString(font, title, x + 7, y + 6, 0xFFFFD86B, true);

		if (data.required() <= 0L) {
			graphics.drawString(font, "仙途圆满，已臻真仙，逍遥天地间。", x + 7, y + 22, 0xFFFFF0B0, true);
			drawTechniqueLine(graphics, font, data, x + 7, y + 38);
			graphics.drawString(font, "道途已尽 · 传奇仍在继续", x + 7, y + 51, 0xFFB9C7D8, true);
			return;
		}

		int barX = x + 7;
		int barY = y + 19;
		int barWidth = PANEL_WIDTH - 14;
		graphics.fill(barX, barY, barX + barWidth, barY + 5, 0xFF1D2735);
		float ratio = Math.max(0.0F, Math.min(1.0F, data.cultivation() / (float) data.required()));
		int fillWidth = Math.round(barWidth * ratio);
		boolean ready = data.cultivation() >= data.required();
		int barColor = ready ? 0xFFFFD86B : 0xFF53D8E8;
		if (fillWidth > 0) {
			graphics.fill(barX, barY, barX + fillWidth, barY + 5, barColor);
			graphics.fill(barX, barY, barX + fillWidth, barY + 1, 0x66FFFFFF);
		}
		String progressText = "修为 " + data.cultivation() + " / " + data.required();
		graphics.drawString(font, progressText, x + 7, y + 27, 0xFFBFE9F2, true);

		drawTechniqueLine(graphics, font, data, x + 7, y + 39);

		String actionText;
		int actionColor;
		if (ready) {
			actionText = "B 破境 · 成功率 " + data.chance() + "%";
			if (data.hasPill() && data.pillBonus() > 0) {
				actionText += "（含丹+" + data.pillBonus() + "%）";
			}
			actionColor = 0xFFFFE08A;
		} else if (data.meditating()) {
			actionText = "打坐吐纳中 · 移动、入水或受击会收功";
			actionColor = 0xFF8FF0A4;
		} else {
			actionText = "G 打坐吐纳 · 修为圆满后按 B 破境";
			actionColor = 0xFFB9C7D8;
		}
		graphics.drawString(font, actionText, x + 7, y + 51, actionColor, true);
	}

	private static void drawTechniqueLine(GuiGraphics graphics, Font font, SyncS2CPayload data, int x, int y) {
		Technique technique = Technique.byIndex(data.activeTechnique());
		String line;
		int color;
		if (technique == Technique.NONE || !technique.isLearned(data.learnedMask())) {
			line = "功法：未习功法（寻得玉简后右键参悟）";
			color = 0xFF9BA8B8;
		} else {
			Technique.TechProgress progress = Technique.progress(data.techniqueXp());
			String maxTag = progress.maxed() ? "已臻化境" : (progress.current() + "/" + progress.needed());
			line = "功法：" + technique.displayName() + " 第" + progress.level() + "层 · " + maxTag;
			if (technique == Technique.QINGYUAN) {
				line += " · R 剑光";
			}
			color = 0xFF8FF0A4;
		}
		graphics.drawString(font, line, x, y, color, true);
	}
}
