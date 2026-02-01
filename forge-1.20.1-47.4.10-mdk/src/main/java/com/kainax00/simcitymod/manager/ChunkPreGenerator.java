package com.kainax00.simcitymod.manager;

import com.kainax00.simcitymod.SimcityMod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Purpose: Handles the pre-generation of world chunks to prevent runtime lag.
 * Forces the server to generate chunks within the world border boundaries before players explore them.
 *
 * <p><strong>System Optimization Profile:</strong></p>
 * <ul>
 * <li><strong>Target Hardware:</strong> AMD Ryzen 7 5800H (8-Cores / 16-Threads), 32GB DDR4 RAM.</li>
 * <li><strong>CPU Strategy:</strong> Increased skipping threshold to reduce thread yielding and maximize multi-core usage.</li>
 * <li><strong>Memory Strategy:</strong> Cleanup threshold set to 25,000 chunks to utilize large heap (16-32GB) while preventing overflow.</li>
 * <li><strong>I/O Strategy:</strong> Uses deferred flushing (`flush=false`) to minimize SSD write bottlenecks during active generation.</li>
 * </ul>
 */
public class ChunkPreGenerator {

    private static final AtomicBoolean isRunning = new AtomicBoolean(false);
    private static final AtomicBoolean stopRequested = new AtomicBoolean(false);

    /**
     * Starts the pre-generation process for the given world.
     * Runs asynchronously to avoid freezing the main server thread completely,
     * though heavy generation will still impact TPS.
     *
     * @param level The server level to generate chunks for.
     */
    public static void startPreGeneration(ServerLevel level) {
        if (isRunning.get()) {
            SimcityMod.LOGGER.warn(">>> [SimCity] Pre-generation is already running!");
            return;
        }

        isRunning.set(true);
        stopRequested.set(false);

        // Run in a separate thread to prevent main thread lockup
        CompletableFuture.runAsync(() -> {
            String dimensionName = level.dimension().location().toString();
            SimcityMod.LOGGER.info(">>> [SimCity] Starting Pre-Generation for Dimension: {}", dimensionName);

            try {
                WorldBorder border = level.getWorldBorder();
                
                // Calculate chunk coordinates from block coordinates
                int minX = ((int) border.getMinX()) >> 4;
                int minZ = ((int) border.getMinZ()) >> 4;
                int maxX = ((int) border.getMaxX()) >> 4;
                int maxZ = ((int) border.getMaxZ()) >> 4;

                int totalChunks = (maxX - minX + 1) * (maxZ - minZ + 1);
                int generated = 0;
                int cycleCounter = 0; // Tracks iterations for memory cleanup

                long startTime = System.currentTimeMillis();

                SimcityMod.LOGGER.info(">>> [SimCity] Bounds: [{}, {}] to [{}, {}]. Total Chunks: {}", minX, minZ, maxX, maxZ, totalChunks);

                for (int x = minX; x <= maxX; x++) {
                    for (int z = minZ; z <= maxZ; z++) {
                        
                        // Check for stop signal
                        if (stopRequested.get()) {
                            SimcityMod.LOGGER.info(">>> [SimCity] Pre-generation stopped by user request.");
                            return;
                        }

                        // Generate Chunk (Load if exists, Generate if not)
                        // ChunkStatus.FULL forces generation of all features
                        ChunkAccess chunk = level.getChunk(x, z, ChunkStatus.FULL, true);
                        
                        generated++;
                        cycleCounter++;

                        // Log Progress every 1000 chunks
                        if (generated % 1000 == 0 || generated == totalChunks) {
                            double percent = (double) generated / totalChunks * 100.0;
                            long elapsed = (System.currentTimeMillis() - startTime) / 1000;
                            SimcityMod.LOGGER.info(">>> [SimCity] Progress: {} / {} ({:.2f}%) - Elapsed: {}s", generated, totalChunks, percent, elapsed);
                        }

                        // Memory Management Cycle
                        // Check every 500 chunks
                        if (cycleCounter >= 500) {
                            int loadedCount = level.getChunkSource().getLoadedChunksCount();
                            
                            // High memory usage detected -> Deep Clean
                            if (loadedCount > 25000) {
                                performDeepCleanCycle(level, level.getChunkSource());
                            } else {
                                // Routine Save (Lightweight)
                                saveAll(level, false);
                            }
                            cycleCounter = 0;
                            
                            // Small yield to let server catch breath
                            try { Thread.sleep(50); } catch (InterruptedException ignored) {}
                        }
                    }
                }
                
                // Final Save upon completion
                saveAll(level, true);
                SimcityMod.LOGGER.info(">>> [SimCity] ALL DONE! Dimension {} is fully pre-generated.", dimensionName);

            } catch (Exception e) {
                SimcityMod.LOGGER.error(">>> [SimCity] Fatal error during pre-generation: ", e);
            } finally {
                isRunning.set(false);
                stopRequested.set(false);
            }
        });
    }

    /**
     * Sends a signal to stop the pre-generation process safely.
     */
    public static void stopPreGeneration() {
        if (isRunning.get()) {
            stopRequested.set(true);
            SimcityMod.LOGGER.info(">>> [SimCity] Stop signal sent to pre-generator...");
        } else {
             SimcityMod.LOGGER.warn(">>> [SimCity] Pre-generator is not running.");
        }
    }

    /**
     * Saves chunks to disk securely on the main thread.
     * @param flush If true, forces immediate write to disk (slower but safer).
     */
    private static void saveAll(ServerLevel level, boolean flush) {
        // Enqueue save task on main thread to ensure thread safety
        level.getServer().submit(() -> level.getChunkSource().save(flush)).join();
    }

    /**
     * Performs a deep cleanup to free up RAM when chunk count gets too high.
     * Triggers garbage collection and forces chunk unloading.
     */
    private static void performDeepCleanCycle(ServerLevel level, net.minecraft.server.level.ServerChunkCache chunkSource) {
        SimcityMod.LOGGER.info(">>> [SimCity] [CLEANER] High chunk count detected. Saving...");
        
        // 1. Save data without flushing first
        saveAll(level, false);

        if (chunkSource.getLoadedChunksCount() > 25000) {
            SimcityMod.LOGGER.info(">>> [SimCity] [CLEANER] Purging memory...");

            // 2. Aggressive unloading attempts
            for (int i = 0; i < 3; i++) {
                level.getServer().submit(() -> {
                    // Force tick the chunk source to process unloads
                    chunkSource.tick(() -> true, false); 
                });
                try { Thread.sleep(100); } catch (Exception ignored) {}
            }

            // 3. Explicit GC request (Critical for large heap setups like 32GB)
            System.gc();
            
            SimcityMod.LOGGER.info(">>> [SimCity] [CLEANER] Memory purge complete. Resuming...");
        }
    }
}