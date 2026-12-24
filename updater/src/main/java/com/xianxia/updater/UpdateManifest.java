package com.xianxia.updater;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class UpdateManifest {
	private final int schema;
	private final Map<String, UpdateEntry> channels;

	private UpdateManifest(int schema, Map<String, UpdateEntry> channels) {
		this.schema = schema;
		this.channels = Collections.unmodifiableMap(channels);
	}

	public static UpdateManifest parse(String json) {
		JsonObject root = JsonParser.parseString(json).getAsJsonObject();
		int schema = root.has("schema") ? root.get("schema").getAsInt() : 1;
		if (schema != 1) {
			throw new IllegalArgumentException("不支持的更新清单版本：" + schema);
		}
		if (!root.has("channels") || !root.get("channels").isJsonObject()) {
			throw new IllegalArgumentException("发布清单缺少 channels");
		}
		Map<String, UpdateEntry> entries = new LinkedHashMap<>();
		for (Map.Entry<String, com.google.gson.JsonElement> element : root.getAsJsonObject("channels").entrySet()) {
			if (element.getValue().isJsonObject()) {
				entries.put(element.getKey(), UpdateEntry.parse(element.getKey(), element.getValue().getAsJsonObject()));
			}
		}
		return new UpdateManifest(schema, entries);
	}

	public int schema() {
		return schema;
	}

	public UpdateEntry entry(String channel) {
		return channels.get(channel);
	}

	public Map<String, UpdateEntry> channels() {
		return channels;
	}
}
