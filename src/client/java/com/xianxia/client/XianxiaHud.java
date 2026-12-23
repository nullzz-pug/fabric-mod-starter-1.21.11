package com.xianxia.client;

import com.xianxia.Realm;
import com.xianxia.Technique;
import com.xianxia.network.SyncS2CPayload;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.joml.Matrix3x2fStack;

public final class XianxiaHud implements HudRenderCallback {
	private static final int PANEL_WIDTH = 206;
	private static final int PANEL_HEIGHT = 64;
	private static final float HUD_SCALE = 0.84F;
	private static boolean visible = true;

	public static boolean toggle() {
		visible = !visible;
		return visible;
	}

	public static boolean isVisible() {
		return visible;
	}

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
		if (!visible) {
			return;
		}
		SyncS2CPayload data = ClientCultivationState.current();
		if (data == null) {
			return;
		}
		Font font = client.font;
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.scale(HUD_SCALE, HUD_SCALE);
		try {
			int x = 9;
			int y = 9;
			int right = x + PANEL_WIDTH;
			int bottom = y + PANEL_HEIGHT;
			drawFrame(graphics, x, y, PANEL_WIDTH, PANEL_HEIGHT);

			Realm realm = Realm.byIndex(data.realmIndex());
			String title = "凡尘仙途 · " + realm.fullName(data.layerIndex());
			graphics.drawString(font, title, x + 8, y + 5, 0xFFFFD86B, true);

			if (data.required() <= 0L) {
				graphics.drawString(font, "仙途圆满，已臻真仙，逍遥天地间。", x + 8, y + 22, 0xFFFFF0B0, true);
				drawTechniqueLine(graphics, font, data, x + 8, y + 38);
				graphics.drawString(font, "道途已尽 · 传奇仍在继续", x + 8, y + 51, 0xFFB9C7D8, true);
				return;
			}

			int barX = x + 8;
			int barY = y + 20;
			int barWidth = PANEL_WIDTH - 16;
			graphics.fill(barX, barY, barX + barWidth, barY + 5, 0xFF141D2B);
			float ratio = Math.max(0.0F, Math.min(1.0F, data.cultivation() / (float) data.required()));
			int fillWidth = Math.round(barWidth * ratio);
			boolean ready = data.cultivation() >= data.required();
			int barColor = ready ? 0xFFFFD86B : 0xFF53D8E8;
			if (fillWidth > 0) {
				graphics.fill(barX, barY, barX + fillWidth, barY + 5, barColor);
				graphics.fill(barX, barY, barX + fillWidth, barY + 1, 0x66FFFFFF);
			}
			graphics.renderOutline(barX, barY, barWidth, 5, 0x990E1722);
			String progressText = "修为 " + data.cultivation() + " / " + data.required();
			graphics.drawString(font, progressText, x + 8, y + 28, 0xFFBFE9F2, true);

			drawTechniqueLine(graphics, font, data, x + 8, y + 39);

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
			graphics.drawString(font, actionText, x + 8, y + 51, actionColor, true);
		} finally {
			pose.popMatrix();
		}
	}

	private static void drawFrame(GuiGraphics graphics, int x, int y, int width, int height) {
		int right = x + width;
		int bottom = y + height;
		// 柔和投影与深铜外框
		graphics.fill(x - 4, y - 4, right + 4, bottom + 4, 0x33000000);
		graphics.fill(x - 2, y - 2, right + 2, bottom + 2, 0xFF332614);
		// 深色底板、顶部冷光与底部暖光渐变
		graphics.fill(x, y, right, bottom, 0xF00A101B);
		graphics.fillGradient(x + 1, y + 1, right - 1, y + 22, 0xCC1C2C44, 0x001C2C44);
		graphics.fillGradient(x + 1, bottom - 16, right - 1, bottom - 1, 0x0032526B, 0x5532526B);
		// 双层金边
		graphics.renderOutline(x, y, width, height, 0xFFE8C35A);
		graphics.renderOutline(x + 1, y + 1, width - 2, height - 2, 0x66FFF3C4);
		// 四角亮金包角
		int bracket = 0xFFFFE08A;
		int arm = 10;
		graphics.fill(x - 2, y - 2, x + arm, y - 1, bracket);
		graphics.fill(x - 2, y - 2, x - 1, y + arm, bracket);
		graphics.fill(right - arm, y - 2, right + 2, y - 1, bracket);
		graphics.fill(right + 1, y - 2, right + 2, y + arm, bracket);
		graphics.fill(x - 2, bottom + 1, x + arm, bottom + 2, bracket);
		graphics.fill(x - 2, bottom - arm, x - 1, bottom + 2, bracket);
		graphics.fill(right - arm, bottom + 1, right + 2, bottom + 2, bracket);
		graphics.fill(right + 1, bottom - arm, right + 2, bottom + 2, bracket);
		// 标题下的细金分隔线
		graphics.fill(x + 8, y + 17, right - 8, y + 18, 0x66E8C35A);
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
