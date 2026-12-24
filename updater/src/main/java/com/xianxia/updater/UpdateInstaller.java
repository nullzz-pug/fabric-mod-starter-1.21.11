package com.xianxia.updater;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.List;

public final class UpdateInstaller {
	private UpdateInstaller() {
	}

	public interface ProgressListener {
		void update(String phase, long downloaded, long total);
	}

	public record PreparedUpdate(UpdateEntry entry, Path targetJar, Path stagedJar, Path backupJar, Path helperDir, Path logFile) {
	}

	public static Path currentModJar() {
		try {
			return Path.of(UpdateInstaller.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toAbsolutePath();
		} catch (Exception ex) {
			throw new IllegalStateException("无法定位当前模组文件", ex);
		}
	}

	public static PreparedUpdate downloadAndPrepare(UpdateEntry entry, Path targetJar, ProgressListener listener)
			throws IOException, InterruptedException {
		targetJar = targetJar.toAbsolutePath();
		if (!Files.isRegularFile(targetJar) || !targetJar.getFileName().toString().toLowerCase().endsWith(".jar")) {
			throw new IOException("当前以开发目录运行，无法自动替换模组；请使用发布的 JAR 运行。");
		}
		Path modsDir = targetJar.getParent();
		Path versionRoot = modsDir == null ? null : modsDir.getParent();
		if (versionRoot == null) {
			throw new IOException("无法确定游戏实例目录");
		}
		Path work = versionRoot.resolve("xianxia-updater").resolve(entry.channel());
		Files.createDirectories(work);
		Path part = work.resolve("staged.jar.part");
		Path staged = work.resolve("staged.jar");
		Path backup = work.resolve("previous.jar.backup");
		Files.deleteIfExists(part);
		Files.deleteIfExists(staged);
		listener.update("正在连接下载服务器…", 0L, entry.size());
		HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.ALWAYS)
				.connectTimeout(Duration.ofSeconds(20)).build();
		HttpRequest request = HttpRequest.newBuilder(entry.downloadUrl()).timeout(Duration.ofSeconds(120))
				.header("User-Agent", "XianxiaMod-Updater").GET().build();
		HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
		try (InputStream in = response.body()) {
			if (response.statusCode() != 200) {
				throw new IOException("下载安装包失败：HTTP " + response.statusCode());
			}
			long total = response.headers().firstValueAsLong("Content-Length").orElse(entry.size());
			MessageDigest digest = sha256();
			long downloaded = 0L;
			byte[] buffer = new byte[16 * 1024];
			try (OutputStream out = Files.newOutputStream(part)) {
				int read;
				while ((read = in.read(buffer)) >= 0) {
					if (read == 0) continue;
					out.write(buffer, 0, read);
					digest.update(buffer, 0, read);
					downloaded += read;
					if (downloaded > 64L * 1024L * 1024L) {
						throw new IOException("安装包异常过大，已中止下载");
					}
					listener.update("正在下载并校验…", downloaded, total);
				}
			}
			String actual = HexFormat.of().formatHex(digest.digest());
			if (entry.size() >= 0 && downloaded != entry.size()) {
				throw new IOException("安装包大小不符：应为 " + entry.size() + "，实际 " + downloaded);
			}
			if (!actual.equalsIgnoreCase(entry.sha256())) {
				throw new IOException("SHA-256 校验失败，已丢弃下载文件");
			}
			listener.update("校验通过，正在准备更新助手…", downloaded, total);
			Files.move(part, staged, StandardCopyOption.REPLACE_EXISTING);
		} finally {
			Files.deleteIfExists(part);
		}
		Path helperDir = work.resolve("helper");
		Files.createDirectories(helperDir);
		extractHelper(helperDir);
		Path log = work.resolve("helper.log");
		com.google.gson.JsonObject pending = new com.google.gson.JsonObject();
		pending.addProperty("version", entry.version());
		pending.addProperty("sha256", entry.sha256());
		pending.addProperty("target", targetJar.toString());
		pending.addProperty("releaseUrl", entry.releaseUrl());
		String manifest = pending.toString() + "\n";
		Files.writeString(work.resolve("pending-update.json"), manifest, StandardCharsets.UTF_8);
		return new PreparedUpdate(entry, targetJar, staged, backup, helperDir, log);
	}

	private static void extractHelper(Path helperDir) throws IOException {
		Path classFile = helperDir.resolve("com/xianxia/updater/helper/UpdateHelper.class");
		Files.createDirectories(classFile.getParent());
		try (InputStream in = UpdateInstaller.class.getResourceAsStream("/com/xianxia/updater/helper/UpdateHelper.class")) {
			if (in == null) {
				throw new IOException("更新助手类未打包进模组 JAR");
			}
			Files.copy(in, classFile, StandardCopyOption.REPLACE_EXISTING);
		}
	}

	public static Process spawnHelper(PreparedUpdate prepared) throws IOException {
		Path javaHome = Path.of(System.getProperty("java.home"));
		Path java = javaHome.resolve("bin").resolve(System.getProperty("os.name", "").toLowerCase().contains("win") ? "javaw.exe" : "java");
		if (!Files.isRegularFile(java)) {
			java = javaHome.resolve("bin").resolve("java");
		}
		List<String> command = List.of(java.toString(), "-Xmx64m", "-cp", prepared.helperDir().toString(),
				"com.xianxia.updater.helper.UpdateHelper", Long.toString(ProcessHandle.current().pid()),
				prepared.targetJar().toString(), prepared.stagedJar().toString(), prepared.backupJar().toString());
		ProcessBuilder builder = new ProcessBuilder(command);
		builder.redirectErrorStream(true);
		builder.redirectOutput(ProcessBuilder.Redirect.appendTo(prepared.logFile().toFile()));
		return builder.start();
	}

	private static MessageDigest sha256() {
		try {
			return MessageDigest.getInstance("SHA-256");
		} catch (NoSuchAlgorithmException ex) {
			throw new IllegalStateException(ex);
		}
	}

}
