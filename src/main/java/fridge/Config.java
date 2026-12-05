package fridge;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.nio.file.*;
import java.util.*;

public record Config(String url, String user, String password) {

    public static Config load() throws IOException {
        Properties props = new Properties();
        List<Path> candidates = candidates();
        boolean loaded = false;
        for (Path p : candidates) {
            if (Files.isRegularFile(p)) {
                try (InputStream in = Files.newInputStream(p)) {
                    props.load(in);
                }
                loaded = true;
                break;
            }
        }
        if (!loaded) {
            try (InputStream in = Config.class.getResourceAsStream("/config.properties")) {
                if (in == null) {
                    throw new IOException("config.properties not found. Looked in: " + candidates);
                }
                props.load(in);
            }
        }

        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String pass = props.getProperty("db.password");
        if (url == null || user == null || pass == null) {
            throw new IOException("config.properties must contain db.url, db.user, db.password");
        }
        return new Config(url, user, pass);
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
