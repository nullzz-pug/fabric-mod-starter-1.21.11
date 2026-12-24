package com.xianxia.updater.client;

import java.nio.file.Path;

/** Loader-specific client bootstrap fills these values before the main-menu hook is shown. */
public final class UpdateClientContext {
	private static volatile String channel = "unknown";
	private static volatile String currentVersion = "0.0.0";
	private static volatile Path gameDirectory;

	private UpdateClientContext() {
	}

	public static void configure(String loaderChannel, String version, Path gameDir) {
		channel = loaderChannel;
		currentVersion = version;
		gameDirectory = gameDir;
	}

	public static String channel() {
		return channel;
	}

	public static String currentVersion() {
		return currentVersion;
	}

	public static Path gameDirectory() {
		return gameDirectory;
	}
}
