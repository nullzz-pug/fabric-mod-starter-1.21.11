package com.xianxia.updater;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/** One loader/game-version specific artifact advertised by the update manifest. */
public record UpdateEntry(String channel, String version, String assetName, URI downloadUrl, String sha256, long size,
		String releaseUrl, String notes, List<String> changes) {
	public static UpdateEntry parse(String channel, com.google.gson.JsonObject obj) {
		String version = requireString(obj, "version");
		String asset = requireString(obj, "asset");
		String url = requireString(obj, "url");
		String sha = requireString(obj, "sha256").trim().toLowerCase();
		if (!sha.matches("[0-9a-f]{64}")) {
			throw new IllegalArgumentException("无效的 SHA-256：" + sha);
		}
		long size = obj.has("size") ? obj.get("size").getAsLong() : -1L;
		String release = obj.has("releaseUrl") ? obj.get("releaseUrl").getAsString() : "";
		String notes = obj.has("notes") ? obj.get("notes").getAsString() : "";
		List<String> changes = new ArrayList<>();
		if (obj.has("changes") && obj.get("changes").isJsonArray()) {
			obj.getAsJsonArray("changes").forEach(e -> changes.add(e.getAsString()));
		}
		return new UpdateEntry(channel, normalizeVersion(version), asset, URI.create(url), sha, size, release, notes, List.copyOf(changes));
	}

	private static String requireString(com.google.gson.JsonObject obj, String key) {
		if (!obj.has(key) || obj.get(key).isJsonNull()) {
			throw new IllegalArgumentException("发布清单缺少字段：" + key);
		}
		String value = obj.get(key).getAsString().trim();
		if (value.isEmpty()) {
			throw new IllegalArgumentException("发布清单字段为空：" + key);
		}
		return value;
	}

	public static String normalizeVersion(String raw) {
		String value = raw == null ? "" : raw.trim();
		if (value.startsWith("v") || value.startsWith("V")) {
			value = value.substring(1);
		}
		return value;
	}
}
