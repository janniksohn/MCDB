package com.decacagle.data;

import com.decacagle.DecaDB;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.logging.Logger;

/**
 * Enhanced DataWorker supporting both legacy hex and new base64 encoding
 * The new base64 system provides 50% better storage efficiency
 */
public class EnhancedDataWorker {

    private Logger logger;
    private World world;
    private DecaDB plugin;
    private boolean useBase64Encoding; // Toggle between old and new system

    public EnhancedDataWorker(Logger logger, World world, DecaDB plugin, boolean useBase64Encoding) {
        this.logger = logger;
        this.world = world;
        this.plugin = plugin;
        this.useBase64Encoding = useBase64Encoding;
    }

    /**
     * Enhanced write method that can handle both raw bytes and strings
     */
    public boolean writeDataToChunk(byte[] data, int xIndex, int zIndex, boolean writeInfinitely, int direction) {
        if (useBase64Encoding) {
            return writeBase64ToChunk(data, xIndex, zIndex, writeInfinitely, direction);
        } else {
            // Convert bytes to string for legacy system
            return writeLegacyToChunk(new String(data), xIndex, zIndex, writeInfinitely, direction);
        }
    }

    /**
     * Write using new base64 block encoding system
     */
    private boolean writeBase64ToChunk(byte[] data, int xIndex, int zIndex, boolean writeInfinitely, int direction) {
        // Convert data directly to base64 block indices
        String blockIndices = EnhancedDataUtilities.encodeDataToBase64Blocks(data);
        
        int indexX = xIndex * 16;
        int indexZ = -1 + (zIndex * 16);
        int x = indexX;
        int z = indexZ;
        int y = -64;

        // Write block indices as pairs (each pair represents one base64 character)
        for (int i = 0; i < blockIndices.length(); i += 2) {
            if (i + 1 < blockIndices.length()) {
                int base64Index = Integer.parseInt(blockIndices.substring(i, i + 2));
                Block current = world.getBlockAt(x, y, z);
                current.setType(EnhancedDataUtilities.getCorrespondingBlock(base64Index));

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

        logger.info("Successfully wrote " + data.length + " bytes using base64 encoding (" + 
                   (blockIndices.length() / 2) + " blocks used)");
        return true;
    }

    /**
     * Legacy write method for backwards compatibility
     */
    private boolean writeLegacyToChunk(String body, int xIndex, int zIndex, boolean writeInfinitely, int direction) {
        int indexX = xIndex * 16;
        int indexZ = -1 + (zIndex * 16);

        // Build hex string from ASCII (legacy method)
        StringBuilder res = new StringBuilder();
        for (int i = 0; i < body.length(); i++) {
            res.append(DataUtilities.asciiToHex(body.charAt(i)));
        }

        int x = indexX;
        int z = indexZ;
        int y = -64;

        for (int i = 0; i < res.length(); i++) {
            Block current = world.getBlockAt(x, y, z);
            Material targetMat = DataUtilities.getCorrespondingBlock(res.charAt(i));
            current.setType(targetMat);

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

        return true;
    }

    /**
     * Enhanced read method that auto-detects encoding type
     */
    public byte[] readDataFromChunk(int xIndex, int zIndex, boolean readInfinitely, int direction) {
        int startX = xIndex * 16;
        int startZ = -1 + (zIndex * 16);
        int x = startX;
        int z = startZ;
        int y = -64;

        // First, determine which encoding system is used by checking the first block
        Block firstBlock = world.getBlockAt(x, y, z);
        boolean isBase64Encoded = EnhancedDataUtilities.isEncodingBlock(firstBlock.getType());

        if (isBase64Encoded) {
            return readBase64FromChunk(xIndex, zIndex, readInfinitely, direction);
        } else {
            // Legacy system - return as string bytes
            String legacyData = readLegacyFromChunk(xIndex, zIndex, readInfinitely, direction);
            return legacyData.getBytes();
        }
    }

    /**
     * Read using new base64 system
     */
    private byte[] readBase64FromChunk(int xIndex, int zIndex, boolean readInfinitely, int direction) {
        int startX = xIndex * 16;
        int startZ = -1 + (zIndex * 16);
        int x = startX;
        int z = startZ;
        int y = -64;

        StringBuilder blockIndices = new StringBuilder();
        boolean reading = true;

        while (reading) {
            Block current = world.getBlockAt(x, y, z);
            int index = EnhancedDataUtilities.getCorrespondingIndex(current.getType());
            
            if (index != -1) {
                blockIndices.append(String.format("%02d", index));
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

        return EnhancedDataUtilities.decodeBase64BlocksToData(blockIndices.toString());
    }

    /**
     * Legacy read method
     */
    private String readLegacyFromChunk(int xIndex, int zIndex, boolean readInfinitely, int direction) {
        // Use original DataWorker logic here
        DataWorker legacyWorker = new DataWorker(logger, world, plugin);
        return legacyWorker.readChunk(xIndex, zIndex, readInfinitely, direction);
    }

    /**
     * Utility method to convert existing hex-encoded chunks to base64
     */
    public boolean convertChunkToBase64(int xIndex, int zIndex) {
        try {
            // Read using legacy system
            String hexData = readLegacyFromChunk(xIndex, zIndex, false, 1);
            
            // Convert hex to base64 blocks
            String base64Blocks = EnhancedDataUtilities.convertHexToBase64Blocks(hexData);
            
            // Clear chunk and write using base64 system
            deleteChunk(xIndex, zIndex, false, 1);
            
            // Write base64 block indices
            byte[] blockIndicesBytes = base64Blocks.getBytes();
            return writeBase64ToChunk(blockIndicesBytes, xIndex, zIndex, false, 1);
            
        } catch (Exception e) {
            logger.warning("Failed to convert chunk to base64: " + e.getMessage());
            return false;
        }
    }

    /**
     * Delete chunk (same as original but updated)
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

            // Check if it's any of our encoding blocks
            if (DataUtilities.isWoolBlock(current.getType()) || 
                EnhancedDataUtilities.isEncodingBlock(current.getType())) {
                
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
                    logger.info("Ran out of build height, discontinuing delete!");
                    break;
                }
            }
        }
    }

    // Wrapper methods for backwards compatibility
    public boolean writeToChunk(String body, int xIndex, int zIndex, boolean writeInfinitely, int direction) {
        return writeDataToChunk(body.getBytes(), xIndex, zIndex, writeInfinitely, direction);
    }

    public String readChunk(int xIndex, int zIndex, boolean readInfinitely, int direction) {
        return new String(readDataFromChunk(xIndex, zIndex, readInfinitely, direction));
    }
}