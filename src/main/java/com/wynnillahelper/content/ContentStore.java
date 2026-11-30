package com.wynnillahelper.content;

import com.wynnillahelper.WynnillaHelperClient;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Holds the Wynnilla info box content for each class.
 *
 * The content is not bundled with this mod. It is downloaded from the Wynnilla site and cached on
 * disk, so the cache is used when the site cannot be reached.
 * No Minecraft or Wynntils imports: this class is unaffected by version ports.
 */
public final class ContentStore {
    public static final List<String> CLASSES = List.of("archer", "assassin", "mage", "shaman", "warrior");

    private static final int MAX_BYTES = 1_000_000;

    private final Path cacheDir;
    private final String baseUrl;
    private final Map<String, String> content = new ConcurrentHashMap<>();
    private volatile boolean refreshFinished = false;

    public ContentStore(Path cacheDir, String baseUrl) {
        this.cacheDir = cacheDir;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
    }

    /** Content for a class name such as "Warrior", or null if none is available (yet). */
    public String get(String className) {
        return content.get(className.toLowerCase(Locale.ROOT));
    }

    /** True once the download attempt has ended, whether or not it succeeded. */
    public boolean isRefreshFinished() {
        return refreshFinished;
    }

    public void loadCache() {
        for (String name : CLASSES) {
            Path file = cacheFile(name);
            if (!Files.isRegularFile(file)) continue;
            try {
                String text = Files.readString(file, StandardCharsets.UTF_8);
                if (looksValid(text)) {
                    content.put(name, text);
                }
            } catch (Exception e) {
                WynnillaHelperClient.LOGGER.warn("Could not read cached Wynnilla content {}", file, e);
            }
        }
    }

    public void refreshAsync() {
        Thread thread = new Thread(this::refresh, "WynnillaHelper-content");
        thread.setDaemon(true);
        thread.start();
    }

    private void refresh() {
        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .followRedirects(HttpClient.Redirect.NORMAL)
                    .build();

            for (String name : CLASSES) {
                try {
                    HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + name + ".infobox"))
                            .timeout(Duration.ofSeconds(20))
                            .header("User-Agent", "WynnillaHelper")
                            .GET()
                            .build();
                    HttpResponse<String> response =
                            client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

                    String text = response.body() == null ? "" : response.body().strip();
                    if (response.statusCode() != 200 || !looksValid(text)) {
                        WynnillaHelperClient.LOGGER.warn(
                                "Wynnilla content for {} was not usable (HTTP {})", name, response.statusCode());
                        continue;
                    }

                    if (!text.equals(content.get(name))) {
                        writeCache(name, text);
                        content.put(name, text);
                        WynnillaHelperClient.LOGGER.info("Updated Wynnilla content for {}", name);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                } catch (Exception e) {
                    WynnillaHelperClient.LOGGER.warn("Could not download Wynnilla content for {}: {}", name, e.toString());
                }
            }
        } finally {
            refreshFinished = true;
        }
    }

    private void writeCache(String name, String text) {
        try {
            Files.createDirectories(cacheDir);
            Path tmp = cacheDir.resolve(name + ".infobox.tmp");
            Files.writeString(tmp, text, StandardCharsets.UTF_8);
            Files.move(tmp, cacheFile(name), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            WynnillaHelperClient.LOGGER.warn("Could not cache Wynnilla content for {}", name, e);
        }
    }

    private Path cacheFile(String name) {
        return cacheDir.resolve(name + ".infobox");
    }

    /** Rejects error pages and truncated downloads. */
    static boolean looksValid(String text) {
        return text != null
                && text.length() > 100
                && text.length() < MAX_BYTES
                && text.startsWith("{")
                && text.endsWith("}")
                && text.contains("wynnilla:");
    }
}
