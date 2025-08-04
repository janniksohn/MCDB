package com.decacagle;

import com.decacagle.testing.UltimateStorageTest;
import com.decacagle.migration.EncodingMigrator;
import com.decacagle.data.UltraEnhancedDataWorker;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class DecaDB extends JavaPlugin {

    private APIManager httpServer = null;

    @Override
    public void onEnable() {
        getLogger().info("DecaDB v1.0 launched successfully!");

        if (httpServer == null) {
            httpServer = new APIManager(getLogger(), getServer().getWorld("world"), this);
        }

    }

    @Override
    public void onDisable() {
        getLogger().info("DecaDB v1.0 disabled successfully!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (cmd.getName().equalsIgnoreCase("mcdb")) {
            if (args.length > 0) {
                
                switch (args[0].toLowerCase()) {
                    case "test" -> {
                        UltimateStorageTest tester = new UltimateStorageTest(getLogger(), getServer().getWorld("world"), this);
                        tester.runUltimateComparison(sender);
                        return true;
                    }
                    case "massive-test" -> {
                        UltimateStorageTest tester = new UltimateStorageTest(getLogger(), getServer().getWorld("world"), this);
                        tester.testMassiveStorage(sender);
                        return true;
                    }
                    case "migrate" -> {
                        EncodingMigrator migrator = new EncodingMigrator(getLogger(), getServer().getWorld("world"), this);
                        migrator.migrateAllChunks(sender);
                        return true;
                    }
                    case "upgrade-to-base128" -> {
                        upgradeToBase128(sender);
                        return true;
                    }
                    case "demo" -> {
                        runDemo(sender);
                        return true;
                    }
                    default -> {
                        sender.sendMessage("MCDB Commands:");
                        sender.sendMessage("/mcdb test - Compare all encoding systems");
                        sender.sendMessage("/mcdb massive-test - Test with 1MB file");
                        sender.sendMessage("/mcdb migrate - Migrate hex to base64");
                        sender.sendMessage("/mcdb upgrade-to-base128 - Upgrade all to base128");
                        sender.sendMessage("/mcdb demo - Quick demonstration");
                        return true;
                    }
                }
            } else {
                sender.sendMessage("Use /mcdb help for commands");
                return true;
            }
        }
        return false;
    }

    private void upgradeToBase128(CommandSender sender) {
        sender.sendMessage("Upgrading all chunks to BASE128 encoding...");
        UltraEnhancedDataWorker worker = new UltraEnhancedDataWorker(getLogger(), getServer().getWorld("world"), this, UltraEnhancedDataWorker.EncodingType.BASE128);
        
        int upgraded = 0;
        for (int x = -50; x <= 50; x++) {
            for (int z = -50; z <= 50; z++) {
                if (worker.upgradeChunkToBase128(x, z)) {
                    upgraded++;
                }
            }
        }
        sender.sendMessage("Upgraded " + upgraded + " chunks to BASE128!");
    }

    private void runDemo(CommandSender sender) {
        sender.sendMessage("=== MCDB QUICK DEMO ===");
        sender.sendMessage("Testing storage systems with sample image data...");
        
        // Create sample data
        String sampleImageData = "Sample image data: Lorem ipsum dolor sit amet, consectetur adipiscing elit. This simulates a small image file with various data patterns.";
        byte[] testData = sampleImageData.getBytes();
        
        // Test base128 encoding
        UltraEnhancedDataWorker worker = new UltraEnhancedDataWorker(getLogger(), getServer().getWorld("world"), this, UltraEnhancedDataWorker.EncodingType.BASE128);
        
        boolean success = worker.writeDataToChunk(testData, 500, 0, false, 1);
        if (success) {
            byte[] readBack = worker.readDataFromChunk(500, 0, false, 1);
            String readString = new String(readBack);
            
            sender.sendMessage("✅ Successfully stored and retrieved data!");
            sender.sendMessage("Original: " + sampleImageData.substring(0, 50) + "...");
            sender.sendMessage("Retrieved: " + readString.substring(0, 50) + "...");
            sender.sendMessage("Data integrity: " + (sampleImageData.equals(readString) ? "PERFECT" : "CORRUPTED"));
            
            int blocksUsed = (int) Math.ceil(testData.length / 0.875);
            sender.sendMessage("Blocks used: " + blocksUsed + " (BASE128 encoding)");
            
            // Clean up
            worker.deleteChunk(500, 0, false, 1);
            sender.sendMessage("Demo complete!");
        } else {
            sender.sendMessage("❌ Demo failed - check console for errors");
        }
    }
}