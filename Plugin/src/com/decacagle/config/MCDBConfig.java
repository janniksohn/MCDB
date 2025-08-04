package com.decacagle.config;

/**
 * Configuration management for MCDB
 * Extracts hardcoded values to make the plugin more flexible
 */
public class MCDBConfig {
    // Server configuration
    public static final int HTTP_PORT = getIntProperty("mcdb.http.port", 8000);
    public static final String WORLD_NAME = getProperty("mcdb.world.name", "world");
    
    // Authentication configuration  
    public static final long AUTH_TOKEN_LIFESPAN_DAYS = getLongProperty("mcdb.auth.token.lifespan.days", 7);
    
    // Chunk storage configuration
    public static final int CHUNK_SIZE = 16;
    public static final int MIN_Y = -64;
    public static final int MAX_Y = 320;
    
    // Admin configuration
    public static final String ADMIN_KEY = getProperty("mcdb.admin.key", null);
    
    private static String getProperty(String key, String defaultValue) {
        return System.getProperty(key, defaultValue);
    }
    
    private static int getIntProperty(String key, int defaultValue) {
        try {
            return Integer.parseInt(System.getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    private static long getLongProperty(String key, long defaultValue) {
        try {
            return Long.parseLong(System.getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}