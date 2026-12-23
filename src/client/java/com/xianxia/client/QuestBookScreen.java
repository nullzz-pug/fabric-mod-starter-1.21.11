package com.xianxia.client;

import com.xianxia.ModItems;
import com.xianxia.QuestDefinition;
import com.xianxia.network.QuestClaimC2SPayload;
import com.xianxia.network.QuestRequestC2SPayload;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import net.minecraft.world.item.ItemStack;

public class QuestBookScreen extends Screen {
	private static final int PAGE_SIZE = 4;
	private final List<Clickable> clickables = new ArrayList<>();
	private int page;

	public QuestBookScreen() {
		super(Component.literal("凡尘仙途 · 任务书"));
	}

	@Override
	protected void init() {
		if (ClientPlayNetworking.canSend(QuestRequestC2SPayload.TYPE)) {
			ClientPlayNetworking.send(QuestRequestC2SPayload.INSTANCE);
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		clickables.clear();
		graphics.fillGradient(0, 0, width, height, 0xEE090F1D, 0xEE16243A);
		int panelW = Math.min(760, width - 32);
		int panelH = Math.min(486, height - 24);
		int left = (width - panelW) / 2;
		int top = (height - panelH) / 2;
		graphics.fill(left, top, left + panelW, top + panelH, 0xF00B1220);
		graphics.fill(left + 2, top + 2, left + panelW - 2, top + panelH - 2, 0xE6131F32);
		graphics.renderOutline(left, top, panelW, panelH, 0xFFD5B15A);
		graphics.drawString(font, "凡尘仙途 · 任务书", left + 18, top + 14, 0xFFFFD86B, true);
		QuestDefinition[] definitions = QuestDefinition.values();
		if (!ClientQuestState.received()) {
			String loading = "正在读取任务卷宗……";
			graphics.drawString(font, loading, width / 2 - font.width(loading) / 2, height / 2 - 4, 0xFFD7E2F2, true);
			return;
		}
		int claimedCount = 0;
		for (int i = 0; i < definitions.length; i++) {
			if (ClientQuestState.isClaimed(i)) claimedCount++;
		}
		String header = "已领取 " + claimedCount + " / " + definitions.length + " · 完成任务领取功法、丹药与灵材";
		graphics.drawString(font, header, left + panelW - 18 - font.width(header), top + 15, 0xFFB9C7D8, true);
		graphics.fill(left + 14, top + 34, left + panelW - 14, top + 35, 0x66D5B15A);

		int pages = (definitions.length + PAGE_SIZE - 1) / PAGE_SIZE;
		page = Math.max(0, Math.min(page, pages - 1));
		int listTop = top + 38;
		int footerTop = top + panelH - 34;
		int listHeight = footerTop - listTop - 4;
		int rowSlotHeight = listHeight / PAGE_SIZE;
		for (int slot = 0; slot < PAGE_SIZE; slot++) {
			int index = page * PAGE_SIZE + slot;
			if (index >= definitions.length) break;
			QuestDefinition def = definitions[index];
			boolean claimed = ClientQuestState.isClaimed(index);
			int progress = ClientQuestState.progress(index);
			boolean fulfilled = def.booleanStyle() ? progress >= 1 : progress >= def.target();
			int rowX = left + 14;
			int rowY = listTop + slot * rowSlotHeight;
			int rowW = panelW - 28;
			int rowH = rowSlotHeight - 5;
			int bg = claimed ? 0xB51D2735 : (fulfilled ? 0xDD332B18 : 0xC7141D2C);
			int outline = claimed ? 0x665B6B80 : (fulfilled ? 0xFFE8C35A : 0x667B8BA3);
			graphics.fill(rowX, rowY, rowX + rowW, rowY + rowH, bg);
			graphics.renderOutline(rowX, rowY, rowW, rowH, outline);

			ItemStack icon = new ItemStack(ModItems.resolve(def.iconItemId()));
			graphics.renderItem(icon, rowX + 7, rowY + (rowH - 16) / 2);

			int buttonW = 88;
			int buttonH = 20;
			int buttonX = rowX + rowW - buttonW - 8;
			int buttonY = rowY + (rowH - buttonH) / 2;
			int textX = rowX + 29;
			int textWidth = Math.max(80, buttonX - textX - 27);

			String title = def.title() + (claimed ? "  （已领取）" : (fulfilled ? "  （可领取）" : ""));
			graphics.drawString(font, font.plainSubstrByWidth(title, textWidth), textX, rowY + 2,
					claimed ? 0xFF8A97AA : (fulfilled ? 0xFFFFD86B : 0xFFF0F4FF), true);

			String progressLabel = def.booleanStyle()
					? (fulfilled ? "已达成" : "未达成")
					: (progress + "/" + def.target());
			String objective = font.plainSubstrByWidth("目标：" + def.objective() + "  " + progressLabel, textWidth);
			graphics.drawString(font, objective, textX, rowY + 12, fulfilled ? 0xFF8FF0A4 : 0xFFC6D2E2, true);

			String reward = font.plainSubstrByWidth("奖励：" + def.rewardText(), textWidth);
			graphics.drawString(font, reward, textX, rowY + 22, claimed ? 0xFF778293 : 0xFFB9C7D8, true);

			ItemStack rewardIcon = new ItemStack(ModItems.resolve(def.rewards().getFirst().itemId()));
			graphics.renderItem(rewardIcon, buttonX - 24, rowY + (rowH - 16) / 2);

			boolean hovered = mouseX >= buttonX && mouseX < buttonX + buttonW && mouseY >= buttonY && mouseY < buttonY + buttonH;
			int buttonBg;
			int buttonColor;
			String buttonText;
			if (claimed) {
				buttonBg = 0x88202B3A;
				buttonColor = 0xFF778293;
				buttonText = "已领取";
			} else if (fulfilled) {
				buttonBg = hovered ? 0xFFFFE08A : 0xFFD5A640;
				buttonColor = 0xFF201605;
				buttonText = "领取奖励";
			} else {
				buttonBg = 0x99111A27;
				buttonColor = 0xFF7C899B;
				buttonText = "未完成";
			}
			graphics.fill(buttonX, buttonY, buttonX + buttonW, buttonY + buttonH, buttonBg);
			graphics.renderOutline(buttonX, buttonY, buttonW, buttonH, claimed ? 0x665B6B80 : (fulfilled ? 0xFFFFE08A : 0x555B6B80));
			graphics.drawString(font, buttonText, buttonX + (buttonW - font.width(buttonText)) / 2, buttonY + 6, buttonColor, false);
			clickables.add(new Clickable(buttonX, buttonY, buttonW, buttonH, 0, index));
		}

		int footerY = top + panelH - 25;
		if (page > 0) {
			drawNavButton(graphics, left + 18, footerY, "上一页", mouseX, mouseY, 1);
		}
		if (page < pages - 1) {
			drawNavButton(graphics, left + panelW - 18 - 64, footerY, "下一页", mouseX, mouseY, 2);
		}
		String footer = "第 " + (page + 1) + " / " + pages + " 页 · Enter 领取 · ←/→ 翻页 · Esc 关闭";
		graphics.drawString(font, footer, width / 2 - font.width(footer) / 2, footerY + 6, 0xFF9FB0C6, true);
	}

	private void drawNavButton(GuiGraphics graphics, int x, int y, String label, int mouseX, int mouseY, int action) {
		boolean hovered = mouseX >= x && mouseX < x + 64 && mouseY >= y && mouseY < y + 20;
		graphics.fill(x, y, x + 64, y + 20, hovered ? 0xFF3B4E6B : 0xCC223149);
		graphics.renderOutline(x, y, 64, 20, 0x99D5B15A);
		graphics.drawString(font, label, x + (64 - font.width(label)) / 2, y + 6, 0xFFFFE9B8, false);
		clickables.add(new Clickable(x, y, 64, 20, action, 0));
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		int key = event.key();
		int pages = (QuestDefinition.values().length + PAGE_SIZE - 1) / PAGE_SIZE;
		if (key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_PAGE_DOWN) {
			page = Math.min(pages - 1, page + 1);
			return true;
		}
		if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_PAGE_UP) {
			page = Math.max(0, page - 1);
			return true;
		}
		if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
			if (ClientQuestState.received()) {
				QuestDefinition[] definitions = QuestDefinition.values();
				for (int slot = 0; slot < PAGE_SIZE; slot++) {
					int index = page * PAGE_SIZE + slot;
					if (index >= definitions.length) break;
					QuestDefinition def = definitions[index];
					int progress = ClientQuestState.progress(index);
					boolean fulfilled = def.booleanStyle() ? progress >= 1 : progress >= def.target();
					if (fulfilled && !ClientQuestState.isClaimed(index)
							&& ClientPlayNetworking.canSend(QuestClaimC2SPayload.TYPE)) {
						ClientPlayNetworking.send(new QuestClaimC2SPayload(index));
						return true;
					}
				}
			}
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double mouseX = event.x();
		double mouseY = event.y();
		if (event.button() == 0) {
			for (Clickable clickable : clickables) {
				if (mouseX < clickable.x() || mouseX >= clickable.x() + clickable.w()
						|| mouseY < clickable.y() || mouseY >= clickable.y() + clickable.h()) {
					continue;
				}
				if (clickable.action() == 1) {
					page = Math.max(0, page - 1);
					return true;
				}
				if (clickable.action() == 2) {
					int pages = (QuestDefinition.values().length + PAGE_SIZE - 1) / PAGE_SIZE;
					page = Math.min(pages - 1, page + 1);
					return true;
				}
				if (clickable.action() == 0) {
					int index = clickable.value();
					QuestDefinition def = QuestDefinition.values()[index];
					int progress = ClientQuestState.progress(index);
					boolean fulfilled = def.booleanStyle() ? progress >= 1 : progress >= def.target();
					if (fulfilled && !ClientQuestState.isClaimed(index)
							&& ClientPlayNetworking.canSend(QuestClaimC2SPayload.TYPE)) {
						ClientPlayNetworking.send(new QuestClaimC2SPayload(index));
					}
					return true;
				}
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	private record Clickable(int x, int y, int w, int h, int action, int value) {
	}
}
