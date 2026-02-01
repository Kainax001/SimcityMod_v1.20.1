package com.kainax00.simcitymod.manager;

import com.kainax00.simcitymod.data.enums.ChunkType;
import com.kainax00.simcitymod.data.info.ChunkInfo;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Purpose: Central manager for storing and retrieving runtime chunk data.
 * It acts as an in-memory database mapping Dimensions and Chunk Coordinates 
 * to their respective ChunkInfo (Owner, Zone Type, etc.).
 */
public class ChunkManager {

    // Data Structure: Dimension ID -> Chunk Key (Long) -> ChunkInfo Object
    // Uses ConcurrentHashMap for thread safety
    private static final Map<String, Map<Long, ChunkInfo>> dimensionChunkData = new ConcurrentHashMap<>();

    // ==========================================
    // Core Data Access
    // ==========================================

    /**
     * Retrieves the specific ChunkInfo for a given dimension and chunk position.
     * @return ChunkInfo object, or null if no data exists.
     */
    public static ChunkInfo getChunkInfo(Level level, ChunkPos pos) {
        String dimId = getDimId(level);
        long chunkKey = pos.toLong();

        if (!dimensionChunkData.containsKey(dimId)) {
            return null;
        }
        return dimensionChunkData.get(dimId).get(chunkKey);
    }

    /**
     * Updates or registers chunk data for a specific location.
     */
    public static void setChunkData(Level level, ChunkPos pos, ChunkInfo info) {
        String dimId = getDimId(level);
        long chunkKey = pos.toLong();

        dimensionChunkData.computeIfAbsent(dimId, k -> new ConcurrentHashMap<>()).put(chunkKey, info);
    }

    // ==========================================
    // Helper Methods (Getters)
    // ==========================================

    /**
     * Retrieves the Zone Type (Residential, Protected, Wild, etc.) of a chunk.
     * @return The ChunkType, or null if no data exists (implies Wild/Unclaimed).
     */
    public static ChunkType getChunkType(Level level, ChunkPos pos) {
        ChunkInfo info = getChunkInfo(level, pos);
        // [Fix] Return null instead of ChunkType.WILD since 'WILD' is not defined in the Enum.
        // Handlers treat 'null' as Wild/Unrestricted correctly.
        return (info != null) ? info.getType() : null;
    }

    /**
     * Retrieves the UUID of the chunk owner.
     * @return Owner UUID, or null if unowned.
     */
    public static UUID getOwner(Level level, ChunkPos pos) {
        ChunkInfo info = getChunkInfo(level, pos);
        return (info != null) ? info.getOwner() : null;
    }

    /**
     * Retrieves the display name of the chunk owner.
     * @return Owner Name, or null if unowned.
     */
    public static String getOwnerName(Level level, ChunkPos pos) {
        ChunkInfo info = getChunkInfo(level, pos);
        return (info != null) ? info.getOwnerName() : null;
    }

    // ==========================================
    // Helper Methods (Setters)
    // ==========================================

    /**
     * Updates only the ChunkType of a specific chunk.
     * If the chunk data doesn't exist, it creates a new entry.
     */
    public static void setChunkType(Level level, ChunkPos pos, ChunkType type) {
        ChunkInfo info = getChunkInfo(level, pos);
        
        if (info == null) {
            String dimId = getDimId(level);
            long key = pos.toLong();
            // Create new info with null owner
            info = new ChunkInfo(dimId, key, type, null, null);
        } else {
            // Update existing info
            info.setType(type);
        }
        setChunkData(level, pos, info);
    }

    // ==========================================
    // Global Data Access (For JSON Persistence)
    // ==========================================

    /**
     * Returns the entire map of chunk data.
     * Used by WorldDataManager to save data to disk.
     */
    public static Map<String, Map<Long, ChunkInfo>> getAllData() {
        return dimensionChunkData;
    }

    /**
     * Overwrites the entire memory with new data.
     * Used by WorldDataManager when loading data from disk.
     */
    public static void setAllData(Map<String, Map<Long, ChunkInfo>> newData) {
        dimensionChunkData.clear();
        if (newData != null) {
            dimensionChunkData.putAll(newData);
        }
    }

    // ==========================================
    // Internal Utilities
    // ==========================================

    /**
     * Converts the Level object to a unique String identifier (e.g., "minecraft:overworld").
     */
    private static String getDimId(Level level) {
        return level.dimension().location().toString();
    }
}