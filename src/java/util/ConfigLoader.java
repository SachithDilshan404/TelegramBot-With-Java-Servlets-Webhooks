package util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 *
 * @author Sachith Dilshan
 */
public class ConfigLoader {
    
    
    private static Properties properties = new Properties();
    private static boolean loaded = false;
    
    static {
        loadProperties();
    }
    
    private static void loadProperties() {
        if (loaded) return;
        
        try {
            // Try to load .env file from classpath
            InputStream envStream = ConfigLoader.class.getClassLoader()
                    .getResourceAsStream(".env");
                    
            if (envStream != null) {
                properties.load(envStream);
                envStream.close();
                loaded = true;
                System.out.println("Environment variables loaded successfully from .env!");
            } else {
                System.err.println("Warning: .env file not found in classpath!");
                System.err.println("Please ensure .env file is in the correct location");
                throw new IOException(".env file not found");
            }
        } catch (IOException e) {
            System.err.println("Error loading configuration: " + e.getMessage());
            throw new RuntimeException("Failed to load configuration", e);
        }
    }
    
    public static String getTelegramBotToken() {
        return getRequiredProperty("BOT_TOKEN");
    }
    
    public static String getwebhookurl() {
    
        return getRequiredProperty("WEBHOOK_URL");
    }
    
    public static String getProperty(String key) {
        ensureLoaded();
        return properties.getProperty(key);
    }
    
    public static String getProperty(String key, String defaultValue) {
        ensureLoaded();
        return properties.getProperty(key, defaultValue);
    }
    
    /**
     * Get required property value
     * @param key The property key
     * @return The value
     * @throws RuntimeException if property not found
     */
    public static String getRequiredProperty(String key) {
        String value = getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new RuntimeException("Required property '" + key + "' not found in configuration");
        }
        return value;
    }
    
    /**
     * Check if configuration is loaded
     * @return true if loaded
     */
    public static boolean isLoaded() {
        return loaded;
    }
    
    /**
     * Ensure configuration is loaded
     * @throws RuntimeException if not loaded
     */
    private static void ensureLoaded() {
        if (!loaded) {
            throw new RuntimeException("Configuration not loaded. Call loadProperties() first.");
        }
    }
    
    /**
     * Get all properties
     * @return Properties object
     */
    public static Properties getAllProperties() {
        ensureLoaded();
        return new Properties(properties);
    }
    
}
