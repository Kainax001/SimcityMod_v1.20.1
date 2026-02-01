package com.kainax00.simcitymod.data.info;

import java.util.UUID;
import com.kainax00.simcitymod.data.enums.ChunkType;

/**
 * Data model representing the state of a single chunk.
 * Stores ownership information, zone type, and dimension location.
 */
public class ChunkInfo {
    public long chunkKey; 
    public String dimensionId;
    
    public UUID owner;
    public String ownerName;
    public ChunkType type;

    /**
     * Default constructor required for JSON deserialization.
     */
    public ChunkInfo() {
    }

    // [수정] 생성자에 ownerName 추가
    public ChunkInfo(String dimensionId, long chunkKey, ChunkType type, UUID owner, String ownerName) {
        this.dimensionId = dimensionId;
        this.chunkKey = chunkKey;
        this.type = type;
        this.owner = owner;
        this.ownerName = ownerName;
    }

    // Getters & Setters
    public String getDimensionId() { return dimensionId; }
    public long getChunkKey() { return chunkKey; }
    public ChunkType getType() { return type; }
    public void setType(ChunkType type) { this.type = type; }
    
    public UUID getOwner() { return owner; }
    public void setOwner(UUID owner) { this.owner = owner; }
    
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
}