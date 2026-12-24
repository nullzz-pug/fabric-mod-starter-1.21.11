package com.xianxia.updater;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Properties;

public final class UpdateService {
	public static final String DEFAULT_FEED_URL = "https://github.com/nullzz-pug/fabric-mod-starter-1.21.11/releases/latest/download/update-manifest.json";
	public static final int MAX_MANIFEST_BYTES = 256 * 1024;

	private UpdateService() {
	}

	public static URI resolveFeedUri(Path gameDir) {
		String override = System.getProperty("xianxia.update.feed", "").trim();
		if (override.isEmpty() && gameDir != null) {
			Path config = gameDir.resolve("config").resolve("xianxia-updater.properties");
			if (Files.isRegularFile(config)) {
				Properties props = new Properties();
				try (var in = Files.newInputStream(config)) {
					props.load(in);
					override = props.getProperty("feedUrl", "").trim();
				} catch (IOException ignored) {
					// Fall back to the official GitHub feed.
				}
			}
		}
		if (override.isEmpty()) {
			override = DEFAULT_FEED_URL;
		}
		return URI.create(override);
	}

	public static UpdateManifest fetchManifest(URI uri) throws IOException, InterruptedException {
		HttpClient client = HttpClient.newBuilder()
				.followRedirects(HttpClient.Redirect.ALWAYS)
				.connectTimeout(Duration.ofSeconds(15))
				.build();
		HttpRequest request = HttpRequest.newBuilder(uri)
				.timeout(Duration.ofSeconds(25))
				.header("Accept", "application/json")
				.header("User-Agent", "XianxiaMod-Updater")
				.GET().build();
		HttpResponse<java.io.InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
		try (var in = response.body()) {
			if (response.statusCode() != 200) {
				throw new IOException("更新服务器返回 HTTP " + response.statusCode());
			}
			byte[] bytes = in.readNBytes(MAX_MANIFEST_BYTES + 1);
			if (bytes.length > MAX_MANIFEST_BYTES) {
				throw new IOException("更新清单过大");
			}
			return UpdateManifest.parse(new String(bytes, StandardCharsets.UTF_8));
		}
	}

	public static boolean isNewer(String current, String candidate) {
		int[] a = numbers(current);
		int[] b = numbers(candidate);
		for (int i = 0; i < Math.max(a.length, b.length); i++) {
			int av = i < a.length ? a[i] : 0;
			int bv = i < b.length ? b[i] : 0;
			if (bv > av) {
				return true;
			}
			if (bv < av) {
				return false;
			}
		}
		return false;
	}

	private static int[] numbers(String version) {
		String clean = UpdateEntry.normalizeVersion(version);
		int cut = clean.length();
		for (int i = 0; i < clean.length(); i++) {
			char ch = clean.charAt(i);
			if (ch == '-' || ch == '+') {
				cut = i;
				break;
			}
		}
		String[] pieces = clean.substring(0, cut).split("\\.");
		int[] out = new int[pieces.length];
		for (int i = 0; i < pieces.length; i++) {
			try {
				out[i] = Integer.parseInt(pieces[i].replaceAll("[^0-9]", ""));
			} catch (NumberFormatException ex) {
				out[i] = 0;
			}
		}
		return out.length == 0 ? new int[]{0} : out;
	}
}
