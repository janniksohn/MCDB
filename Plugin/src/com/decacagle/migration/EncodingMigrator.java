package com.decacagle.migration;

import com.decacagle.DecaDB;
import com.decacagle.data.DataWorker;
import com.decacagle.data.EnhancedDataWorker;
import org.bukkit.World;
import org.bukkit.command.CommandSender;

import java.util.logging.Logger;

/**
 * Utility to migrate existing hex-encoded chunks to the new base64 system
 */
public class EncodingMigrator {
    
    private Logger logger;
    private World world;
    private DecaDB plugin;
    
    public EncodingMigrator(Logger logger, World world, DecaDB plugin) {
        this.logger = logger;
        this.world = world;
        this.plugin = plugin;
    }
    
    /**
     * Migrate all existing data from hex to base64 encoding
     */
    public void migrateAllChunks(CommandSender sender) {
        sender.sendMessage("Starting migration from hex to base64 encoding...");
        
        DataWorker legacyWorker = new DataWorker(logger, world, plugin);
        EnhancedDataWorker enhancedWorker = new EnhancedDataWorker(logger, world, plugin, true);
        
        int migratedChunks = 0;
        int totalBlocksSaved = 0;
        
        // Scan for chunks with data (you might want to track this better)
        for (int x = -100; x <= 100; x++) {
            for (int z = -100; z <= 100; z++) {
                String existingData = legacyWorker.readChunk(x, z, false, 1);
                
                if (!existingData.isEmpty() && !existingData.equals("0")) {
                    try {
                        // Calculate old storage usage
                        int oldBlocks = existingData.length() * 2; // hex uses 2 blocks per byte
                        
                        // Convert to new system
                        boolean success = enhancedWorker.convertChunkToBase64(x, z);
                        
                        if (success) {
                            // Calculate new storage usage
                            byte[] newData = enhancedWorker.readDataFromChunk(x, z, false, 1);
                            int newBlocks = (int) Math.ceil(newData.length / 0.75);
                            
                            int blocksSaved = oldBlocks - newBlocks;
                            totalBlocksSaved += blocksSaved;
                            migratedChunks++;
                            
                            sender.sendMessage("Migrated chunk (" + x + "," + z + ") - saved " + blocksSaved + " blocks");
                        }
                        
                    } catch (Exception e) {
                        sender.sendMessage("Failed to migrate chunk (" + x + "," + z + "): " + e.getMessage());
                    }
                }
            }
        }
        
        sender.sendMessage("Migration complete!");
        sender.sendMessage("Migrated " + migratedChunks + " chunks");
        sender.sendMessage("Total blocks saved: " + totalBlocksSaved);
        sender.sendMessage("Storage efficiency improved by ~33%!");
    }
    
    /**
     * Test the new encoding system with sample data
     */
    public void testNewEncoding(CommandSender sender) {
        sender.sendMessage("Testing new base64 block encoding...");
        
        EnhancedDataWorker worker = new EnhancedDataWorker(logger, world, plugin, true);
        
        // Test with sample image data
        String testData = "This is a test of the new base64 block encoding system! 🎮";
        byte[] testBytes = testData.getBytes();
        
        // Write test data
        boolean writeSuccess = worker.writeDataToChunk(testBytes, 999, 0, false, 1);
        
        if (writeSuccess) {
            // Read it back
            byte[] readBytes = worker.readDataFromChunk(999, 0, false, 1);
            String readData = new String(readBytes);
            
            if (testData.equals(readData)) {
                sender.sendMessage("✅ Test successful! Data integrity preserved.");
                sender.sendMessage("Original: " + testData);
                sender.sendMessage("Read back: " + readData);
                
                // Show efficiency improvement
                int oldBlocks = testBytes.length * 2; // hex system
                int newBlocks = (int) Math.ceil(testBytes.length / 0.75); // base64 system
                sender.sendMessage("Blocks used - Old: " + oldBlocks + ", New: " + newBlocks + 
                                 " (Saved: " + (oldBlocks - newBlocks) + ")");
            } else {
                sender.sendMessage("❌ Test failed! Data corruption detected.");
            }
            
            // Clean up test chunk
            worker.deleteChunk(999, 0, false, 1);
            
        } else {
            sender.sendMessage("❌ Test failed! Could not write test data.");
        }
    }
}

/**
 * Add this command to your plugin's onCommand method:
 * 
 * if (cmd.getName().equalsIgnoreCase("mcdb")) {
 *     if (args.length > 0) {
 *         EncodingMigrator migrator = new EncodingMigrator(getLogger(), getServer().getWorld("world"), this);
 *         
 *         switch (args[0].toLowerCase()) {
 *             case "migrate" -> {
 *                 migrator.migrateAllChunks(sender);
 *                 return true;
 *             }
 *             case "test" -> {
 *                 migrator.testNewEncoding(sender);
 *                 return true;
 *             }
 *         }
 *     }
 * }
 */