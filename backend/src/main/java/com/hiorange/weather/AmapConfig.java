package com.hiorange.weather;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Reads Amap API key from a file (e.g. .env). File format: AMAP_KEY=your_key or a single line with the key.
 */
@Component
public class AmapConfig {

    private static final String ENV_KEY = "AMAP_KEY";
    private static final Pattern KEY_LINE = Pattern.compile("^\\s*AMAP_KEY\\s*=\\s*(.+)\\s*$");

    @Value("${amap.api-key-file:.env}")
    private String apiKeyFilePath;

    private String apiKey;

    @PostConstruct
    public void loadApiKey() {
        try {
            Path path = Path.of(apiKeyFilePath).toAbsolutePath().normalize();
            if (!Files.isRegularFile(path)) {
                apiKey = null;
                return;
            }
            String content = Files.readString(path);
            for (String line : content.split("\\R")) {
                var m = KEY_LINE.matcher(line);
                if (m.matches()) {
                    apiKey = m.group(1).trim();
                    if (apiKey.isEmpty()) apiKey = null;
                    return;
                }
            }
            // Fallback: first non-empty line as raw key
            for (String line : content.split("\\R")) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                    apiKey = trimmed;
                    return;
                }
            }
        } catch (Exception ignored) {
            // Missing or unreadable file: app can start, weather will return empty
        }
        apiKey = null;
    }

    /** Returns the Amap API key, or empty if not configured. */
    public Optional<String> getApiKey() {
        return Optional.ofNullable(apiKey);
    }
}
