package de.visualdatasize;


import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

public final class ModConfig {
    private static final String FILE_NAME = "visualdatasize.properties";

    public enum Format {
        SMART,
        BYTES,
        KIB,
        MIB,
        BITS
    }

    private static Path file;

    public static boolean enabled = true;
    public static Format format = Format.SMART;
    public static boolean showSlotSize = false;
    public static boolean showTagCount = true;

    private ModConfig() {
    }

    public static void load(Path configDir) {
        file = configDir.resolve(FILE_NAME);
        reset();

        if (!Files.isRegularFile(file)) {
            save();
            return;
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(file)) {
            properties.load(input);
        } catch (IOException e) {
            System.err.println("[VisualDataSize] Could not read config: " + e);
            return;
        }

        enabled = getBoolean(properties, "enabled", enabled);
        format = getFormat(properties.getProperty("format"), format);
        showSlotSize = getBoolean(properties, "showSlotSize", showSlotSize);
        showTagCount = getBoolean(properties, "showTagCount", showTagCount);
    }

    public static void save() {
        if (file == null) {
            return;
        }

        Properties properties = new Properties();
        properties.setProperty("enabled", Boolean.toString(enabled));
        properties.setProperty("format", format.name());
        properties.setProperty("showSlotSize", Boolean.toString(showSlotSize));
        properties.setProperty("showTagCount", Boolean.toString(showTagCount));

        try {
            Files.createDirectories(file.getParent());
            try (OutputStream output = Files.newOutputStream(file)) {
                properties.store(output, "VisualDataSize settings");
            }
        } catch (IOException e) {
            System.err.println("[VisualDataSize] Could not save config: " + e);
        }
    }

    public static void reset() {
        enabled = true;
        format = Format.SMART;
        showSlotSize = false;
        showTagCount = true;
    }

    private static boolean getBoolean(Properties properties, String key, boolean fallback) {
        String value = properties.getProperty(key);
        if (value == null) {
            return fallback;
        }

        String v = value.trim().toLowerCase(Locale.ROOT);
        if (v.equals("true") || v.equals("1") || v.equals("yes") || v.equals("on")) {
            return true;
        }
        if (v.equals("false") || v.equals("0") || v.equals("no") || v.equals("off")) {
            return false;
        }
        return fallback;
    }

    private static Format getFormat(String value, Format fallback) {
        if (value == null) {
            return fallback;
        }

        try {
            return Format.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}
