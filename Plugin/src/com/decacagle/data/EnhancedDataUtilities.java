package com.decacagle.data;

import org.bukkit.Material;
import java.util.Base64;

/**
 * Enhanced data utilities using 64 block types for base64 encoding
 * This provides 50% better storage efficiency compared to the old hex system
 * 
 * Block allocation:
 * - 0-15: Wool blocks (like original)
 * - 16-31: Concrete blocks  
 * - 32-47: Concrete powder blocks
 * - 48-63: Glass blocks
 */
public class EnhancedDataUtilities {

    // Base64 characters for encoding/decoding
    private static final String BASE64_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";
    
    // Array of all 64 materials we'll use for encoding
    private static final Material[] ENCODING_MATERIALS = {
        // 0-15: Wool blocks
        Material.WHITE_WOOL, Material.ORANGE_WOOL, Material.MAGENTA_WOOL, Material.LIGHT_BLUE_WOOL,
        Material.YELLOW_WOOL, Material.LIME_WOOL, Material.PINK_WOOL, Material.GRAY_WOOL,
        Material.LIGHT_GRAY_WOOL, Material.CYAN_WOOL, Material.PURPLE_WOOL, Material.BLUE_WOOL,
        Material.BROWN_WOOL, Material.GREEN_WOOL, Material.RED_WOOL, Material.BLACK_WOOL,
        
        // 16-31: Concrete blocks
        Material.WHITE_CONCRETE, Material.ORANGE_CONCRETE, Material.MAGENTA_CONCRETE, Material.LIGHT_BLUE_CONCRETE,
        Material.YELLOW_CONCRETE, Material.LIME_CONCRETE, Material.PINK_CONCRETE, Material.GRAY_CONCRETE,
        Material.LIGHT_GRAY_CONCRETE, Material.CYAN_CONCRETE, Material.PURPLE_CONCRETE, Material.BLUE_CONCRETE,
        Material.BROWN_CONCRETE, Material.GREEN_CONCRETE, Material.RED_CONCRETE, Material.BLACK_CONCRETE,
        
        // 32-47: Concrete powder blocks
        Material.WHITE_CONCRETE_POWDER, Material.ORANGE_CONCRETE_POWDER, Material.MAGENTA_CONCRETE_POWDER, Material.LIGHT_BLUE_CONCRETE_POWDER,
        Material.YELLOW_CONCRETE_POWDER, Material.LIME_CONCRETE_POWDER, Material.PINK_CONCRETE_POWDER, Material.GRAY_CONCRETE_POWDER,
        Material.LIGHT_GRAY_CONCRETE_POWDER, Material.CYAN_CONCRETE_POWDER, Material.PURPLE_CONCRETE_POWDER, Material.BLUE_CONCRETE_POWDER,
        Material.BROWN_CONCRETE_POWDER, Material.GREEN_CONCRETE_POWDER, Material.RED_CONCRETE_POWDER, Material.BLACK_CONCRETE_POWDER,
        
        // 48-63: Glass blocks
        Material.WHITE_STAINED_GLASS, Material.ORANGE_STAINED_GLASS, Material.MAGENTA_STAINED_GLASS, Material.LIGHT_BLUE_STAINED_GLASS,
        Material.YELLOW_STAINED_GLASS, Material.LIME_STAINED_GLASS, Material.PINK_STAINED_GLASS, Material.GRAY_STAINED_GLASS,
        Material.LIGHT_GRAY_STAINED_GLASS, Material.CYAN_STAINED_GLASS, Material.PURPLE_STAINED_GLASS, Material.BLUE_STAINED_GLASS,
        Material.BROWN_STAINED_GLASS, Material.GREEN_STAINED_GLASS, Material.RED_STAINED_GLASS, Material.BLACK_STAINED_GLASS
    };

    /**
     * Converts raw data (like image bytes) directly to base64-encoded block sequence
     * This is much more efficient than the old ASCII->hex->blocks approach
     */
    public static String encodeDataToBase64Blocks(byte[] data) {
        // Use Java's built-in base64 encoder
        String base64String = Base64.getEncoder().encodeToString(data);
        
        // Convert base64 string to our block indices
        StringBuilder blockIndices = new StringBuilder();
        for (char c : base64String.toCharArray()) {
            int index = BASE64_CHARS.indexOf(c);
            if (index != -1) {
                // Store as 2-digit index (00-63) for easy parsing
                blockIndices.append(String.format("%02d", index));
            }
        }
        
        return blockIndices.toString();
    }

    /**
     * Converts base64 block sequence back to original data
     */
    public static byte[] decodeBase64BlocksToData(String blockIndices) {
        try {
            // Parse block indices back to base64 string
            StringBuilder base64String = new StringBuilder();
            for (int i = 0; i < blockIndices.length(); i += 2) {
                if (i + 1 < blockIndices.length()) {
                    int index = Integer.parseInt(blockIndices.substring(i, i + 2));
                    if (index >= 0 && index < BASE64_CHARS.length()) {
                        base64String.append(BASE64_CHARS.charAt(index));
                    }
                }
            }
            
            // Decode base64 string back to original bytes
            return Base64.getDecoder().decode(base64String.toString());
        } catch (Exception e) {
            return new byte[0];
        }
    }

    /**
     * Gets the Material corresponding to a base64 index (0-63)
     */
    public static Material getCorrespondingBlock(int base64Index) {
        if (base64Index >= 0 && base64Index < ENCODING_MATERIALS.length) {
            return ENCODING_MATERIALS[base64Index];
        }
        return Material.BEDROCK; // Invalid index
    }

    /**
     * Gets the base64 index corresponding to a Material
     * Returns -1 if the material is not part of our encoding system
     */
    public static int getCorrespondingIndex(Material material) {
        for (int i = 0; i < ENCODING_MATERIALS.length; i++) {
            if (ENCODING_MATERIALS[i] == material) {
                return i;
            }
        }
        return -1; // Invalid material
    }

    /**
     * Checks if a material is part of our base64 encoding system
     */
    public static boolean isEncodingBlock(Material material) {
        return getCorrespondingIndex(material) != -1;
    }

    /**
     * For backwards compatibility - converts old hex string to new base64 blocks
     */
    public static String convertHexToBase64Blocks(String hexString) {
        try {
            // Convert hex string to bytes
            byte[] bytes = new byte[hexString.length() / 2];
            for (int i = 0; i < bytes.length; i++) {
                bytes[i] = (byte) Integer.parseInt(hexString.substring(i * 2, i * 2 + 2), 16);
            }
            
            // Encode bytes to base64 blocks
            return encodeDataToBase64Blocks(bytes);
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Storage efficiency comparison:
     * Old system: 4 bits per block (hex) = 1 block per 0.5 bytes 
     * New system: 6 bits per block (base64) = 1 block per 0.75 bytes
     * Improvement: 50% more data per block!
     */
    public static void logStorageImprovement(int dataSize) {
        int oldBlocks = dataSize * 2; // 4 bits per block = 2 blocks per byte
        int newBlocks = (int) Math.ceil(dataSize / 0.75); // 6 bits per block = ~1.33 blocks per byte
        int savedBlocks = oldBlocks - newBlocks;
        
        System.out.println("Storage improvement for " + dataSize + " bytes:");
        System.out.println("Old system: " + oldBlocks + " blocks");
        System.out.println("New system: " + newBlocks + " blocks");  
        System.out.println("Saved: " + savedBlocks + " blocks (" + 
                          String.format("%.1f", (savedBlocks * 100.0 / oldBlocks)) + "% reduction)");
    }
}