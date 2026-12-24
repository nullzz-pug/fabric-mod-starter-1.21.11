package com.xianxia.updater.client;

import com.xianxia.updater.UpdateEntry;
import com.xianxia.updater.UpdateInstaller;
import com.xianxia.updater.UpdateManifest;
import com.xianxia.updater.UpdateService;
import java.net.URI;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Shared main-menu update screen used by both the Fabric 1.21.11 and Forge 1.20.1 builds. */
public class UpdateScreen extends Screen {
	private enum State { CHECKING, AVAILABLE, UP_TO_DATE, ERROR, DOWNLOADING, READY }

	private volatile State state = State.CHECKING;
	private volatile String detail = "正在连接发布服务器…";
	private volatile UpdateEntry available;
	private volatile UpdateInstaller.PreparedUpdate prepared;
	private volatile long downloaded;
	private volatile long total;
	private volatile String releaseNotes = "";
	private volatile boolean exitHandled;
	private Button actionButton;
	private Button recheckButton;
	private Button closeButton;
	private int panelW;
	private int panelH;
	private int left;
	private int top;

	public UpdateScreen() {
		super(Component.literal("凡尘仙途 · 更新"));
	}

	@Override
	protected void init() {
		panelW = Math.min(430, width - 20);
		panelH = Math.min(226, height - 16);
		left = (width - panelW) / 2;
		top = (height - panelH) / 2;
		int buttonY = top + panelH - 32;
		int bw = 130;
		actionButton = Button.builder(Component.literal("正在检查…"), b -> startDownload())
				.bounds(width / 2 - bw - 5, buttonY, bw, 20).build();
		recheckButton = Button.builder(Component.literal("重新检查"), b -> check())
				.bounds(width / 2 + 5, buttonY, 112, 20).build();
	addRenderableWidget(actionButton);
		addRenderableWidget(recheckButton);
		// Close is handled by the screen's own key handling; keep the field for state synchronisation.
		closeButton = null;
		check();
	}

	private void check() {
		if (state == State.DOWNLOADING || state == State.READY) return;
		state = State.CHECKING;
		detail = "正在连接发布服务器…";
		available = null;
		prepared = null;
		String channel = UpdateClientContext.channel();
		String current = UpdateClientContext.currentVersion();
		CompletableFuture.runAsync(() -> {
			try {
				URI feed = UpdateService.resolveFeedUri(UpdateClientContext.gameDirectory());
				detail = "正在获取最新版本信息…";
				UpdateManifest manifest = UpdateService.fetchManifest(feed);
				UpdateEntry entry = manifest.entry(channel);
				if (entry == null) {
					detail = "最新发布中暂未找到适用于 " + channel + " 的安装包。";
					state = State.ERROR;
					return;
				}
				if (!UpdateService.isNewer(current, entry.version())) {
					detail = "当前已是最新版本：v" + current;
					state = State.UP_TO_DATE;
					return;
				}
				available = entry;
				StringBuilder notes = new StringBuilder();
				if (!entry.notes().isBlank()) notes.append(entry.notes()).append("\n");
				List<String> changes = entry.changes();
				for (int i = 0; i < changes.size(); i++) {
					notes.append("§6").append(i + 1).append(". §r").append(changes.get(i));
					if (i + 1 < changes.size()) notes.append("\n");
				}
				releaseNotes = notes.toString().trim();
				detail = "发现新版本：v" + entry.version() + "（当前 v" + current + "）";
				state = State.AVAILABLE;
			} catch (Exception ex) {
				detail = "检查更新失败：" + friendly(ex);
				state = State.ERROR;
			}
		});
	}

	private void startDownload() {
		UpdateEntry entry = available;
		if (state != State.AVAILABLE || entry == null) return;
		state = State.DOWNLOADING;
		detail = "正在准备下载…";
		downloaded = 0L;
		total = entry.size();
		CompletableFuture.runAsync(() -> {
			try {
				prepared = UpdateInstaller.downloadAndPrepare(entry, UpdateInstaller.currentModJar(), (phase, dl, tot) -> {
					detail = phase;
					downloaded = dl;
					total = tot > 0 ? tot : entry.size();
				});
				detail = "更新包已校验，正在启动更新助手…";
				state = State.READY;
			} catch (Exception ex) {
				detail = "更新失败：" + friendly(ex);
				state = State.ERROR;
			}
		});
	}

	private static String friendly(Exception ex) {
		String message = ex.getMessage();
		return (message == null || message.isBlank()) ? ex.getClass().getSimpleName() : message;
	}

	@Override
	public void tick() {
		super.tick();
		if (actionButton == null) return;
		State s = state;
		actionButton.active = s == State.AVAILABLE;
		actionButton.setMessage(Component.literal(switch (s) {
			case CHECKING -> "正在检查…";
			case UP_TO_DATE -> "已是最新版本";
			case DOWNLOADING -> "正在更新…";
			case READY -> "正在替换…";
			default -> "一键更新并退出游戏";
		}));
		recheckButton.active = s == State.AVAILABLE || s == State.UP_TO_DATE || s == State.ERROR;
		if (s == State.READY && !exitHandled && prepared != null) {
			exitHandled = true;
			try {
				UpdateInstaller.spawnHelper(prepared);
				detail = "更新助手已启动，正在退出游戏，请稍后重新启动。";
				System.exit(0);
			} catch (Exception ex) {
				detail = "无法启动更新助手：" + friendly(ex);
				state = State.ERROR;
				exitHandled = false;
			}
		}
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return state != State.DOWNLOADING && state != State.READY;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		graphics.fillGradient(0, 0, width, height, 0xEE090F1D, 0xEE16243A);
		int lx = left;
		int ty = top;
		int pw = panelW;
		int ph = panelH;
		graphics.fill(lx - 3, ty - 3, lx + pw + 3, ty + ph + 3, 0xFF332614);
		graphics.fill(lx, ty, lx + pw, ty + ph, 0xF20B1220);
		graphics.fillGradient(lx + 1, ty + 1, lx + pw - 1, ty + 24, 0xCC1C2C44, 0x001C2C44);
		graphics.renderOutline(lx, ty, pw, ph, 0xFFE8C35A);
		graphics.drawString(font, "凡尘仙途 · 模组更新", lx + 14, ty + 10, 0xFFFFD86B, true);
		graphics.fill(lx + 12, ty + 26, lx + pw - 12, ty + 27, 0x66E8C35A);
		graphics.drawString(font, "当前 v" + UpdateClientContext.currentVersion() + "  ·  " + UpdateClientContext.channel(), lx + 14, ty + 36, 0xFF9FB0C6, true);
		graphics.drawString(font, font.plainSubstrByWidth(detail, pw - 28), lx + 14, ty + 52,
				state == State.ERROR ? 0xFFFF7A6B : (state == State.READY ? 0xFF8FF0A4 : 0xFFD7E2F2), true);
		int y = ty + 70;
		UpdateEntry entry = available;
		if (entry != null) {
			graphics.drawString(font, "最新版本 v" + entry.version() + "  ·  " + entry.assetName(), lx + 14, y, 0xFFFFE08A, true);
			y += 16;
			if (state == State.AVAILABLE && !releaseNotes.isEmpty()) {
				for (String raw : releaseNotes.split("\n")) {
					String line = raw.replace("§6", "").replace("§r", "");
					graphics.drawString(font, font.plainSubstrByWidth("• " + line, pw - 32), lx + 18, y, 0xFFB9C7D8, true);
					y += 13;
					if (y > ty + ph - 64) break;
				}
			}
			if (state == State.DOWNLOADING || state == State.READY) {
				int barX = lx + 14;
				int barY = ty + ph - 58;
				int barW = pw - 28;
				graphics.fill(barX, barY, barX + barW, barY + 8, 0xFF141D2B);
				double ratio = total > 0 ? Math.min(1.0D, downloaded / (double) total) : 0.0D;
				graphics.fill(barX, barY, barX + (int) Math.round(barW * ratio), barY + 8, 0xFF53D8E8);
				graphics.renderOutline(barX, barY, barW, 8, 0xFFE8C35A);
				String amount = total > 0 ? downloaded + " / " + total + " 字节" : downloaded + " 字节";
				graphics.drawString(font, amount, barX, barY + 12, 0xFF9FB0C6, false);
			}
		}
		if (state == State.AVAILABLE && entry != null) {
			graphics.drawString(font, "下载后会自动校验 SHA-256；退出时由更新助手替换旧 JAR。", lx + 14, ty + ph - 49, 0xFF8FA2BA, true);
		}
		super.render(graphics, mouseX, mouseY, partialTick);
	}
}