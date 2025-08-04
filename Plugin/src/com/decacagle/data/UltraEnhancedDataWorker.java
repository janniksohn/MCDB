package com.decacagle.data;

import com.decacagle.DecaDB;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.logging.Logger;

/**
 * The ultimate DataWorker supporting all three encoding systems:
 * - Legacy hex (4 bits/block)
 * - Base64 (6 bits/block) 
 * - Base128 (7 bits/block) - MAXIMUM EFFICIENCY!
 */
public class UltraEnhancedDataWorker {

    private Logger logger;
    private World world;
    private DecaDB plugin;
    private EncodingType preferredEncoding;

    public enum EncodingType {
        HEX,      // Original 16 wool blocks
        BASE64,   // 64 blocks (wool + concrete + concrete powder + glass)
        BASE128   // 128 blocks (all colored variants of 8 block types)
    }

    public UltraEnhancedDataWorker(Logger logger, World world, DecaDB plugin, EncodingType preferredEncoding) {
        this.logger = logger;
        this.world = world;
        this.plugin = plugin;
        this.preferredEncoding = preferredEncoding;
    }

    /**
     * Ultimate write method - automatically uses the most efficient encoding
     */
    public boolean writeDataToChunk(byte[] data, int xIndex, int zIndex, boolean writeInfinitely, int direction) {
        switch (preferredEncoding) {
            case BASE128 -> {
                return writeBase128ToChunk(data, xIndex, zIndex, writeInfinitely, direction);
            }
            case BASE64 -> {
                EnhancedDataWorker base64Worker = new EnhancedDataWorker(logger, world, plugin, true);
                return base64Worker.writeDataToChunk(data, xIndex, zIndex, writeInfinitely, direction);
            }
            case HEX -> {
                DataWorker legacyWorker = new DataWorker(logger, world, plugin);
                return legacyWorker.writeToChunk(new String(data), xIndex, zIndex, writeInfinitely, direction);
            }
        }
        return false;
    }

    /**
     * Write using ultimate base128 encoding
     */
    private boolean writeBase128ToChunk(byte[] data, int xIndex, int zIndex, boolean writeInfinitely, int direction) {
        // Convert data to base128 block indices
        String blockIndices = UltraEnhancedDataUtilities.encodeDataToBase128Blocks(data);
        
        int indexX = xIndex * 16;
        int indexZ = -1 + (zIndex * 16);
        int x = indexX;
        int z = indexZ;
        int y = -64;

        // Write block indices in 3-digit chunks (000-127)
        for (int i = 0; i < blockIndices.length(); i += 3) {
            if (i + 2 < blockIndices.length()) {
                int base128Index = Integer.parseInt(blockIndices.substring(i, i + 3));
                Block current = world.getBlockAt(x, y, z);
                current.setType(UltraEnhancedDataUtilities.getCorrespondingBlock(base128Index));

                // Move to next position
                x++;
                if (x >= (indexX + 16)) {
                    if (z <= indexZ - 15) {
                        x = indexX;
                        z = indexZ;
                        y++;
                    } else {
                        x = indexX;
                        z--;
                    }
                }

                if (y >= 320) {
                    if (writeInfinitely) {
                        xIndex += direction;
                        indexX = xIndex * 16;
                        x = indexX;
                        z = indexZ;
                        y = -64;
                    } else {
                        logger.info("Ran out of build height, discontinuing write!");
                        return false;
                    }
                }
            }
        }

        logger.info("Successfully wrote " + data.length + " bytes using BASE128 encoding (" + 
                   (blockIndices.length() / 3) + " blocks used) - MAXIMUM EFFICIENCY!");
        return true;
    }

    /**
     * Ultimate read method - auto-detects encoding type
     */
    public byte[] readDataFromChunk(int xIndex, int zIndex, boolean readInfinitely, int direction) {
        EncodingType detectedEncoding = detectEncodingType(xIndex, zIndex);
        
        switch (detectedEncoding) {
            case BASE128 -> {
                return readBase128FromChunk(xIndex, zIndex, readInfinitely, direction);
            }
            case BASE64 -> {
                EnhancedDataWorker base64Worker = new EnhancedDataWorker(logger, world, plugin, true);
                return base64Worker.readDataFromChunk(xIndex, zIndex, readInfinitely, direction);
            }
            case HEX -> {
                DataWorker legacyWorker = new DataWorker(logger, world, plugin);
                return legacyWorker.readChunk(xIndex, zIndex, readInfinitely, direction).getBytes();
            }
        }
        return new byte[0];
    }

    /**
     * Detects which encoding system was used for a chunk
     */
    private EncodingType detectEncodingType(int xIndex, int zIndex) {
        Block firstBlock = world.getBlockAt(xIndex * 16, -64, -1 + (zIndex * 16));
        
        if (UltraEnhancedDataUtilities.isUltraEncodingBlock(firstBlock.getType())) {
            // Check if it's base128 (indices 64-127 are unique to base128)
            int index = UltraEnhancedDataUtilities.getCorrespondingIndex(firstBlock.getType());
            if (index >= 64) {
                return EncodingType.BASE128;
            }
            // Could be base64 or base128, need to check more blocks
            return detectBase64VsBase128(xIndex, zIndex);
        } else if (EnhancedDataUtilities.isEncodingBlock(firstBlock.getType())) {
            return EncodingType.BASE64;
        } else if (DataUtilities.isWoolBlock(firstBlock.getType())) {
            return EncodingType.HEX;
        }
        
        return EncodingType.HEX; // Default fallback
    }

    /**
     * Distinguishes between base64 and base128 when blocks overlap
     */
    private EncodingType detectBase64VsBase128(int xIndex, int zIndex) {
        // Sample several blocks to see if any use base128-exclusive materials
        for (int i = 0; i < 10; i++) {
            Block block = world.getBlockAt(xIndex * 16 + i, -64, -1 + (zIndex * 16));
            int index = UltraEnhancedDataUtilities.getCorrespondingIndex(block.getType());
            if (index >= 64) {
                return EncodingType.BASE128;
            }
        }
        return EncodingType.BASE64;
    }

    /**
     * Read using base128 encoding
     */
    private byte[] readBase128FromChunk(int xIndex, int zIndex, boolean readInfinitely, int direction) {
        int startX = xIndex * 16;
        int startZ = -1 + (zIndex * 16);
        int x = startX;
        int z = startZ;
        int y = -64;

        StringBuilder blockIndices = new StringBuilder();
        boolean reading = true;

        while (reading) {
            Block current = world.getBlockAt(x, y, z);
            int index = UltraEnhancedDataUtilities.getCorrespondingIndex(current.getType());
            
            if (index != -1) {
                blockIndices.append(String.format("%03d", index));
            } else {
                // Found invalid block, chunk is out of data
                reading = false;
            }

            x++;
            if (x >= (startX + 16)) {
                if (z <= startZ - 15) {
                    x = startX;
                    z = startZ;
                    y++;
                } else {
                    x = startX;
                    z--;
                }
            }

            if (y >= 320) {
                if (readInfinitely) {
                    xIndex += direction;
                    startX = xIndex * 16;
                    x = startX;
                    z = startZ;
                    y = -64;
                } else {
                    logger.info("Ran out of build height, discontinuing read!");
                    break;
                }
            }
        }

        return UltraEnhancedDataUtilities.decodeBase128BlocksToData(blockIndices.toString());
    }

    /**
     * Ultimate conversion method - upgrades any chunk to base128
     */
    public boolean upgradeChunkToBase128(int xIndex, int zIndex) {
        try {
            // Read using current encoding
            byte[] existingData = readDataFromChunk(xIndex, zIndex, false, 1);
            
            if (existingData.length == 0) {
                return false; // No data to convert
            }
            
            // Calculate efficiency improvement
            EncodingType currentEncoding = detectEncodingType(xIndex, zIndex);
            int oldBlocks = calculateBlocksUsed(existingData.length, currentEncoding);
            int newBlocks = calculateBlocksUsed(existingData.length, EncodingType.BASE128);
            
            // Clear chunk and write using base128
            deleteChunk(xIndex, zIndex, false, 1);
            boolean success = writeBase128ToChunk(existingData, xIndex, zIndex, false, 1);
            
            if (success) {
                logger.info("Upgraded chunk (" + xIndex + "," + zIndex + ") from " + currentEncoding + 
                           " to BASE128 - saved " + (oldBlocks - newBlocks) + " blocks!");
            }
            
            return success;
            
        } catch (Exception e) {
            logger.warning("Failed to upgrade chunk to base128: " + e.getMessage());
            return false;
        }
    }

    private int calculateBlocksUsed(int dataSize, EncodingType encoding) {
        return switch (encoding) {
            case HEX -> dataSize * 2;
            case BASE64 -> (int) Math.ceil(dataSize / 0.75);
            case BASE128 -> (int) Math.ceil(dataSize / 0.875);
        };
    }

    /**
     * Enhanced delete that handles all encoding types
     */
    public void deleteChunk(int xIndex, int zIndex, boolean readInfinitely, int direction) {
        int startX = xIndex * 16;
        int startZ = -1 + (zIndex * 16);
        int x = startX;
        int z = startZ;
        int y = -64;

        boolean stillData = true;
        while (stillData) {
            Block current = world.getBlockAt(x, y, z);

            // Check all encoding block types
            if (DataUtilities.isWoolBlock(current.getType()) || 
                EnhancedDataUtilities.isEncodingBlock(current.getType()) ||
                UltraEnhancedDataUtilities.isUltraEncodingBlock(current.getType())) {
                
                if (y == -64) current.setType(Material.GRASS_BLOCK);
                else current.setType(Material.AIR);
            } else {
                stillData = false;
                break;
            }

            x++;
            if (x >= (startX + 16)) {
                if (z <= startZ - 15) {
                    x = startX;
                    z = startZ;
                    y++;
                } else {
                    x = startX;
                    z--;
                }
            }

            if (y >= 320) {
                if (readInfinitely) {
                    xIndex += direction;
                    startX = xIndex * 16;
                    x = startX;
                    z = startZ;
                    y = -64;
                } else {
                    break;
                }
            }
        }
    }

    // Backwards compatibility methods
    public boolean writeToChunk(String body, int xIndex, int zIndex, boolean writeInfinitely, int direction) {
        return writeDataToChunk(body.getBytes(), xIndex, zIndex, writeInfinitely, direction);
    }

    public String readChunk(int xIndex, int zIndex, boolean readInfinitely, int direction) {
        return new String(readDataFromChunk(xIndex, zIndex, readInfinitely, direction));
    }
}