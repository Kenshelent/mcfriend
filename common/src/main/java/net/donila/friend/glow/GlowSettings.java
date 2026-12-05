package net.donila.friend.glow;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.donila.friend.platform.Platform;

public final class GlowSettings {
    public static final int DEFAULT_GLOW = 0xFFFFFF;
    public static final int DEFAULT_MARKER = 0xFFFF55;
    private static int glow = DEFAULT_GLOW;
    private static int marker = DEFAULT_MARKER;

    private GlowSettings() {
    }

    private static Path file() {
        return Platform.get().configDir().resolve("borya-glow.json");
    }

    public static void load() {
        Path file = file();
        if (!Files.isRegularFile(file)) {
            return;
        }
        try {
            String json = Files.readString(file);
            glow = color(json, "glow", DEFAULT_GLOW);
            marker = color(json, "marker", DEFAULT_MARKER);
        } catch (IOException ignored) {
            glow = DEFAULT_GLOW;
            marker = DEFAULT_MARKER;
        }
    }

    public static int glow() {
        return glow;
    }

    public static int marker() {
        return marker;
    }

    public static void set(int glowColor, int markerColor) {
        glow = glowColor & 0xFFFFFF;
        marker = markerColor & 0xFFFFFF;
        String json = "{\n  \"glow\": \"" + hex(glow) + "\",\n  \"marker\": \"" + hex(marker) + "\"\n}\n";
        try {
            Path file = file();
            Files.createDirectories(file.getParent());
            Files.writeString(file, json);
        } catch (IOException ignored) {
        }
    }

    public static int red(int rgb) {
        return (rgb >> 16) & 255;
    }

    public static int green(int rgb) {
        return (rgb >> 8) & 255;
    }

    public static int blue(int rgb) {
        return rgb & 255;
    }

    public static String hex(int rgb) {
        return String.format("%06X", rgb & 0xFFFFFF);
    }

    private static int color(String json, String key, int fallback) {
        int at = json.indexOf("\"" + key + "\"");
        if (at < 0) {
            return fallback;
        }
        int colon = json.indexOf(':', at);
        int quote = json.indexOf('"', colon + 1);
        int end = json.indexOf('"', quote + 1);
        if (colon < 0 || quote < 0 || end < 0) {
            return fallback;
        }
        String raw = json.substring(quote + 1, end).trim();
        if (raw.startsWith("#")) {
            raw = raw.substring(1);
        }
        try {
            return Integer.parseInt(raw, 16) & 0xFFFFFF;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }
}
