package com.xianxia.updater.helper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;

/**
 * Tiny standalone helper copied out of the mod jar before exit. It does not depend on Minecraft,
 * Forge, Fabric or Gson. It waits for the old game process to release the loaded mod jar, swaps
 * in the verified staged jar and rolls back if anything fails.
 */
public final class UpdateHelper {
	private UpdateHelper() {
	}

	public static void main(String[] args) {
		if (args.length < 4) {
			System.err.println("usage: UpdateHelper <parentPid> <targetJar> <stagedJar> <backupJar>");
			System.exit(2);
		}
		long pid = Long.parseLong(args[0]);
		Path target = Path.of(args[1]).toAbsolutePath();
		Path staged = Path.of(args[2]).toAbsolutePath();
		Path backup = Path.of(args[3]).toAbsolutePath();
		log("helper started; waiting for game pid " + pid);
		long deadline = System.nanoTime() + 120_000_000_000L;
		while (System.nanoTime() < deadline) {
			if (ProcessHandle.of(pid).isEmpty()) {
				break;
			}
			sleep(250L);
		}
		if (ProcessHandle.of(pid).isPresent()) {
			log("ERROR: game process did not exit in time");
			System.exit(3);
		}
		sleep(400L);
		if (!Files.isRegularFile(staged)) {
			log("ERROR: staged artifact is missing: " + staged);
			System.exit(4);
		}
		IOException last = null;
		for (int attempt = 1; attempt <= 90; attempt++) {
			try {
				if (Files.exists(backup)) {
					Files.delete(backup);
				}
				Files.move(target, backup, StandardCopyOption.REPLACE_EXISTING);
				try {
					Files.move(staged, target, StandardCopyOption.REPLACE_EXISTING);
				} catch (IOException moveFailed) {
					if (!Files.exists(target) && Files.exists(backup)) {
						Files.move(backup, target, StandardCopyOption.REPLACE_EXISTING);
					}
					throw moveFailed;
				}
				log("OK: updated " + target + " (backup: " + backup + ")");
				System.exit(0);
			} catch (IOException ex) {
				last = ex;
				log("attempt " + attempt + " failed: " + ex);
				sleep(500L);
			}
		}
		log("ERROR: could not replace jar: " + last);
		System.exit(5);
	}

	private static void sleep(long millis) {
		try {
			Thread.sleep(millis);
		} catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
		}
	}

	private static void log(String message) {
		System.out.println(LocalDateTime.now() + " " + message);
		System.out.flush();
	}
}
