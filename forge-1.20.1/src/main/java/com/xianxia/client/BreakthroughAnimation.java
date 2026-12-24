package com.xianxia.client;

import com.xianxia.Realm;
import com.xianxia.network.BreakthroughS2CPayload;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public final class BreakthroughAnimation {
	private final BreakthroughS2CPayload payload;
	private final long startMillis;
	private final long durationMillis;

	public BreakthroughAnimation(BreakthroughS2CPayload payload, long startMillis) {
		this.payload = payload;
		this.startMillis = startMillis;
		this.durationMillis = payload.major() ? 5600L : 3200L;
	}

	public boolean finished(long now) {
		return now - startMillis >= durationMillis;
	}

	public void render(GuiGraphics graphics, Font font, long now) {
		long elapsed = now - startMillis;
		if (elapsed < 0L || elapsed >= durationMillis) {
			return;
		}
		double progress = elapsed / (double) durationMillis;
		float envelope = (float) (Math.min(1.0D, progress / 0.14D) * Math.min(1.0D, (1.0D - progress) / 0.24D));
		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		int cx = width / 2;
		int cy = height / 2;
		boolean success = payload.success();
		boolean major = payload.major();

		int backgroundRgb = success ? (major ? 0x16102E : 0x0A1A2A) : 0x2A0808;
		graphics.fill(0, 0, width, height, withAlpha(backgroundRgb, (int) (154 * envelope)));

		// Vertical spiritual light pillar.
		int beamHalf = major ? 3 : 2;
		int beamAlpha = (int) ((major ? 115 : 70) * envelope);
		int beamRgb = success ? (major ? 0xFFE7A3 : 0x9EEBFF) : 0xFF5A4A;
		graphics.fill(cx - beamHalf, 0, cx + beamHalf + 1, height, withAlpha(beamRgb, beamAlpha));

		// Expanding celestial rings made of luminous motes.
		int rings = major ? 4 : 3;
		int dots = major ? 54 : 36;
		double ringPeriod = major ? 1450.0D : 1000.0D;
		for (int ring = 0; ring < rings; ring++) {
			double phase = ((elapsed / ringPeriod) + ring * (1.0D / rings)) % 1.0D;
			double radius = width * (major ? 0.07D : 0.055D) + phase * width * (major ? 0.38D : 0.26D);
			int alpha = (int) (220.0D * (1.0D - phase) * envelope);
			if (alpha <= 0) {
				continue;
			}
			int rgb = success ? (ring % 2 == 0 ? 0xFFD86B : 0x7DF9FF) : 0xFF5A4A;
			for (int i = 0; i < dots; i++) {
				double angle = (Math.PI * 2.0D * i / dots)
						+ elapsed * 0.00055D * (ring % 2 == 0 ? 1.0D : -1.0D)
						+ ring * 0.38D;
				double jitter = success ? 0.0D : Math.sin(elapsed * 0.043D + i * 1.7D) * 2.5D;
				int x = (int) Math.round(cx + Math.cos(angle) * radius + jitter);
				int y = (int) Math.round(cy + Math.sin(angle) * radius * 0.52D + jitter * 0.4D);
				int size = major && ring == 0 ? 4 : 3;
				graphics.fill(x - size / 2, y - size / 2, x + size / 2 + 1, y + size / 2 + 1,
						withAlpha(rgb, alpha));
			}
		}

		// Central glow and horizontal flare.
		int orbRadius = (int) ((major ? 46 : 32) + 8 * Math.sin(elapsed * 0.012D));
		int orbAlpha = (int) (55 * envelope);
		int orbRgb = success ? 0xFFE08A : 0xFF3B30;
		graphics.fill(cx - orbRadius, cy - orbRadius, cx + orbRadius, cy + orbRadius, withAlpha(orbRgb, orbAlpha));
		int flareHalf = (int) ((major ? 230 : 150) * envelope);
		graphics.fill(cx - flareHalf, cy - 1, cx + flareHalf, cy + 2, withAlpha(0xFFFFFF, (int) (70 * envelope)));

		// Rising sparks.
		for (int i = 0; i < (major ? 28 : 14); i++) {
			double speed = 0.04D + (i % 5) * 0.014D;
			double phase = ((progress * (1.0D + speed * 9.0D)) + i * 0.137D) % 1.0D;
			int x = cx + (int) (Math.sin(i * 2.31D + elapsed * 0.002D) * width * 0.24D);
			int y = (int) (cy + 60 - phase * (major ? 260 : 170));
			int alpha = (int) (190 * (1.0D - phase) * envelope);
			int rgb = success ? (i % 2 == 0 ? 0xFFE08A : 0x9EEBFF) : 0xFF6B5A;
			graphics.fill(x, y, x + 2, y + 2, withAlpha(rgb, alpha));
		}

		String title;
		String subtitle;
		if (success) {
			title = major ? "破 境 成 功" : "修 为 精 进";
			Realm realm = Realm.byIndex(payload.newRealm());
			subtitle = realm.fullName(payload.newLayer());
		} else {
			title = "破 境 失 败";
			subtitle = "道基震荡 · 修为受损";
		}
		int titleRgb = success ? (major ? 0xFFE08A : 0xC8F5FF) : 0xFF6B5A;
		int titleY = cy - (major ? 28 : 18);
		int titleColor = withAlpha(titleRgb, (int) (255 * envelope));
		int titleX = cx - font.width(title) / 2;
		graphics.drawString(font, title, titleX, titleY, titleColor, true);

		String caption = success
				? (major ? "天地灵气汇聚 · 道基重塑" : "灵气冲刷经脉 · 气机圆融")
				: (major ? "瓶颈反噬 · 需静养后再试" : "气机逆冲 · 尚需苦修");
		int captionColor = withAlpha(0xE8E8F0, (int) (220 * envelope));
		int captionX = cx - font.width(caption) / 2;
		graphics.drawString(font, caption, captionX, titleY + 18, captionColor, true);

		int subColor = withAlpha(success ? 0xFFF2C4 : 0xFFD0C8, (int) (245 * envelope));
		int subX = cx - font.width(subtitle) / 2;
		graphics.drawString(font, subtitle, subX, titleY + 36, subColor, true);
	}

	private static int withAlpha(int rgb, int alpha) {
		int clamped = Mth.clamp(alpha, 0, 255);
		return (clamped << 24) | (rgb & 0xFFFFFF);
	}
}
