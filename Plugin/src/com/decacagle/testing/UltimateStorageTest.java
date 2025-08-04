package com.decacagle.testing;

import com.decacagle.DecaDB;
import com.decacagle.data.*;
import org.bukkit.World;
import org.bukkit.command.CommandSender;

import java.util.Random;
import java.util.logging.Logger;

/**
 * Ultimate storage system test and comparison
 */
public class UltimateStorageTest {
    
    private Logger logger;
    private World world;
    private DecaDB plugin;
    
    public UltimateStorageTest(Logger logger, World world, DecaDB plugin) {
        this.logger = logger;
        this.world = world;
        this.plugin = plugin;
    }
    
    /**
     * Comprehensive test of all three encoding systems
     */
    public void runUltimateComparison(CommandSender sender) {
        sender.sendMessage("=== ULTIMATE MINECRAFT STORAGE COMPARISON ===");
        
        // Generate test data (simulating a large image)
        byte[] testData = generateTestImageData(50000); // 50KB test image
        sender.sendMessage("Testing with " + testData.length + " bytes of image data...");
        
        // Test all three systems
        testEncodingSystem(sender, testData, UltraEnhancedDataWorker.EncodingType.HEX, 1000);
        testEncodingSystem(sender, testData, UltraEnhancedDataWorker.EncodingType.BASE64, 1001);
        testEncodingSystem(sender, testData, UltraEnhancedDataWorker.EncodingType.BASE128, 1002);
        
        // Show theoretical limits
        showTheoreticalLimits(sender);
        
        sender.sendMessage("=== TEST COMPLETE ===");
    }
    
    private void testEncodingSystem(CommandSender sender, byte[] testData, 
                                   UltraEnhancedDataWorker.EncodingType encoding, int chunkX) {
        
        sender.sendMessage("\\n--- Testing " + encoding + " encoding ---");
        
        UltraEnhancedDataWorker worker = new UltraEnhancedDataWorker(logger, world, plugin, encoding);
        
        // Measure write time
        long startTime = System.currentTimeMillis();
        boolean writeSuccess = worker.writeDataToChunk(testData, chunkX, 0, false, 1);
        long writeTime = System.currentTimeMillis() - startTime;
        
        if (!writeSuccess) {
            sender.sendMessage("❌ Write failed for " + encoding);
            return;
        }
        
        // Measure read time
        startTime = System.currentTimeMillis();
        byte[] readData = worker.readDataFromChunk(chunkX, 0, false, 1);
        long readTime = System.currentTimeMillis() - startTime;
        
        // Verify data integrity
        boolean dataIntact = java.util.Arrays.equals(testData, readData);
        
        // Calculate blocks used
        int blocksUsed = calculateBlocksUsed(testData.length, encoding);
        
        // Calculate efficiency vs original
        int originalBlocks = testData.length * 2; // hex baseline
        double efficiency = ((double)originalBlocks / blocksUsed) * 100;
        
        sender.sendMessage("✅ " + encoding + " Results:");
        sender.sendMessage("  Write time: " + writeTime + "ms");
        sender.sendMessage("  Read time: " + readTime + "ms");
        sender.sendMessage("  Data integrity: " + (dataIntact ? "✅ PASS" : "❌ FAIL"));
        sender.sendMessage("  Blocks used: " + blocksUsed);
        sender.sendMessage("  Efficiency: " + String.format("%.1f", efficiency) + "% of baseline");
        sender.sendMessage("  Storage density: " + String.format("%.3f", (double)testData.length / blocksUsed) + " bytes/block");
        
        // Clean up
        worker.deleteChunk(chunkX, 0, false, 1);
    }
    
    private int calculateBlocksUsed(int dataSize, UltraEnhancedDataWorker.EncodingType encoding) {
        return switch (encoding) {
            case HEX -> dataSize * 2;          // 4 bits per block
            case BASE64 -> (int) Math.ceil(dataSize / 0.75);  // 6 bits per block
            case BASE128 -> (int) Math.ceil(dataSize / 0.875); // 7 bits per block
        };
    }
    
    private byte[] generateTestImageData(int size) {
        // Generate pseudo-realistic image data (JPEG-like compression artifacts)
        Random random = new Random(42); // Fixed seed for consistent tests
        byte[] data = new byte[size];
        
        // Simulate JPEG header
        data[0] = (byte) 0xFF;
        data[1] = (byte) 0xD8;
        data[2] = (byte) 0xFF;
        data[3] = (byte) 0xE0;
        
        // Fill with semi-realistic compressed data
        for (int i = 4; i < size; i++) {
            if (i % 1000 == 0) {
                // Occasional fully random bytes (like noise)
                data[i] = (byte) random.nextInt(256);
            } else {
                // More typical compressed data patterns
                data[i] = (byte) (128 + random.nextGaussian() * 30);
            }
        }
        
        return data;
    }
    
    private void showTheoreticalLimits(CommandSender sender) {
        sender.sendMessage("\\n=== THEORETICAL STORAGE LIMITS ===");
        
        int blocksPerChunk = 16 * 16 * 384; // Full chunk height
        
        // Calculate storage per chunk for each system
        double hexStoragePerChunk = blocksPerChunk * 0.5;      // 4 bits per block
        double base64StoragePerChunk = blocksPerChunk * 0.75;  // 6 bits per block  
        double base128StoragePerChunk = blocksPerChunk * 0.875; // 7 bits per block
        
        sender.sendMessage("Storage per chunk (16x16x384 blocks):");
        sender.sendMessage("  Hex system:    " + String.format("%.1f", hexStoragePerChunk / 1024) + " KB");
        sender.sendMessage("  Base64 system: " + String.format("%.1f", base64StoragePerChunk / 1024) + " KB");
        sender.sendMessage("  Base128 system:" + String.format("%.1f", base128StoragePerChunk / 1024) + " KB");
        
        sender.sendMessage("\\nStorage per 100x100 chunk area:");
        sender.sendMessage("  Hex system:    " + String.format("%.1f", hexStoragePerChunk * 10000 / 1024 / 1024) + " MB");
        sender.sendMessage("  Base64 system: " + String.format("%.1f", base64StoragePerChunk * 10000 / 1024 / 1024) + " MB");
        sender.sendMessage("  Base128 system:" + String.format("%.1f", base128StoragePerChunk * 10000 / 1024 / 1024) + " MB");
        
        sender.sendMessage("\\n🎯 Base128 achieves 75% better efficiency than the original hex system!");
        sender.sendMessage("💾 A single Minecraft world could theoretically store several GB of data!");
    }
    
    /**
     * Test the ultimate limits with massive data
     */
    public void testMassiveStorage(CommandSender sender) {
        sender.sendMessage("=== TESTING MASSIVE STORAGE LIMITS ===");
        
        // Test with 1MB of data
        byte[] massiveData = generateTestImageData(1024 * 1024); // 1MB
        sender.sendMessage("Testing with 1MB of data...");
        
        UltraEnhancedDataWorker worker = new UltraEnhancedDataWorker(logger, world, plugin, 
                                                                    UltraEnhancedDataWorker.EncodingType.BASE128);
        
        long startTime = System.currentTimeMillis();
        boolean success = worker.writeDataToChunk(massiveData, 2000, 0, true, 1); // Allow infinite chunks
        long writeTime = System.currentTimeMillis() - startTime;
        
        if (success) {
            sender.sendMessage("✅ Successfully stored 1MB in " + writeTime + "ms");
            
            // Try to read it back
            startTime = System.currentTimeMillis();
            byte[] readBack = worker.readDataFromChunk(2000, 0, true, 1);
            long readTime = System.currentTimeMillis() - startTime;
            
            boolean integrity = java.util.Arrays.equals(massiveData, readBack);
            sender.sendMessage("✅ Read back 1MB in " + readTime + "ms - Integrity: " + 
                             (integrity ? "PERFECT" : "CORRUPTED"));
            
            int blocksUsed = (int) Math.ceil(massiveData.length / 0.875);
            sender.sendMessage("📊 Used approximately " + blocksUsed + " blocks");
            sender.sendMessage("🏗️  That's about " + (blocksUsed / (16 * 16)) + " chunk layers");
            
            // Clean up
            worker.deleteChunk(2000, 0, true, 1);
            sender.sendMessage("🧹 Cleaned up test data");
            
        } else {
            sender.sendMessage("❌ Failed to store 1MB - may need more chunk space");
        }
    }
}