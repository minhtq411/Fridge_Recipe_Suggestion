package fridge;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.nio.file.*;
import java.util.*;

public record Config(String url, String user, String password, String aiApiKey, String aiModel) {

    public boolean aiEnabled() {
        return aiApiKey != null && !aiApiKey.isBlank();
    }

    public static Config load() throws IOException {
        Path userConfig = Path.of(System.getProperty("user.home"), ".fridgeapp", "config.properties");
        Path localConfig = Path.of("config.properties");
        Path path = Files.exists(userConfig) ? userConfig : localConfig;
        if (!Files.exists(path)) {
            throw new IOException("Config file not found. Create it at: " + userConfig);
        }
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(path)) {
            props.load(in);
        }
        return new Config(
                props.getProperty("db.url"),
                props.getProperty("db.user"),
                props.getProperty("db.password"),
                props.getProperty("ai.apiKey"),
                props.getProperty("ai.model", "gemini-3.8-flash"));
    }

    private static List<Path> candidates() {
        List<Path> list = new ArrayList<>();
        list.add(Path.of("config.properties").toAbsolutePath());
        try {
            Path loc = Path.of(Config.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            Path dir = Files.isDirectory(loc) ? loc : loc.getParent();
            list.add(dir.resolve("config.properties"));
        } catch (Exception ignored) { }
        list.add(Path.of(System.getProperty("user.home"), ".fridge", "config.properties"));
        return list;
    }
}
