package config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads key-value pairs from src/test/resources/config.properties.
 * Use ConfigManager.get("key") anywhere in the framework.
 */
public class ConfigManager {

    private static final Properties PROPERTIES = new Properties();

    static {
        String env      = System.getProperty("env", "default");
        String fileName = env.equals("default") ? "config.properties" : "config-" + env + ".properties";

        try (InputStream is = ConfigManager.class
                .getClassLoader()
                .getResourceAsStream(fileName)) {
            if (is == null) {
                throw new RuntimeException(fileName + " not found on classpath");
            }
            PROPERTIES.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load " + fileName, e);
        }
    }

    public static String get(String key) {
        return PROPERTIES.getProperty(key);
    }

    public static String getBaseUri() {
        return get("base.uri");
    }
}
