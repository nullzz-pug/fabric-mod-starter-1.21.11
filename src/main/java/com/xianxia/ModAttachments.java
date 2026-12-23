package com.xianxia;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

public final class ModAttachments {
	public static final AttachmentType<CultivationData> CULTIVATION = AttachmentRegistry.create(
			XianxiaMod.id("cultivation"),
			builder -> builder
					.persistent(CultivationData.CODEC)
					.initializer(() -> CultivationData.EMPTY)
					.copyOnDeath()
	);
	public static final AttachmentType<QuestData> QUESTS = AttachmentRegistry.create(
			XianxiaMod.id("quests"),
			builder -> builder
					.persistent(QuestData.CODEC)
					.initializer(() -> QuestData.EMPTY)
					.copyOnDeath()
	);

	private ModAttachments() {
	}

	public static void register() {
		// Static initialization registers the attachment type.
	}
}
