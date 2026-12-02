package service;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Properties;

public class ConfigLoader {
    private static final Properties properties = new Properties();

    static {
        // 1. Load bundled classpath properties as lowest-priority fallback (dev mode)
        try (InputStream input = ConfigLoader.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (Exception e) {
            System.err.println("Could not load bundled application.properties: " + e.getMessage());
        }

        // 2. Override with external local files so users never need to bundle keys inside JARs
        String userHome = System.getProperty("user.home");
        List<Path> externalPaths = List.of(
                Paths.get(userHome, ".valueline", "application.properties"),
                Paths.get(userHome, ".betaidashboard", "application.properties"),
                Paths.get("application.properties")
        );

        for (Path path : externalPaths) {
            if (Files.exists(path)) {
                try (InputStream fsInput = Files.newInputStream(path)) {
                    properties.load(fsInput);
                } catch (Exception e) {
                    System.err.println("Could not read external config " + path + ": " + e.getMessage());
                }
            }
        }
    }

    public static String getProperty(String key) {
        // 3. Environment variable override (highest priority)
        String envName = key.toUpperCase().replace('.', '_');
        String envVal = System.getenv(envName);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        String val = properties.getProperty(key);
        return (val != null) ? val.trim() : null;
    }
}
