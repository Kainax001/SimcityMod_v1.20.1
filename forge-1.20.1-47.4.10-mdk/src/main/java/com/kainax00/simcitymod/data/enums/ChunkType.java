package com.kainax00.simcitymod.data.enums;

/**
 * Defines the various types of chunks available in the mod.
 * Determines the protection level and functionality of a chunk.
 */
public enum ChunkType {
    /** Default type for unclaimed chunks. Resets periodically. */
    WILDERNESS_RESET(0),
    
    /** Wilderness area that preserves blocks and does not reset. */
    WILDERNESS_STATIC(1),
    
    /** Owned by players for building and housing. Protected from others. */
    RESIDENTIAL(2),
    
    /** Administrative area. Only admins can modify this zone. */
    PROTECTED(3);

    private final int id;

    ChunkType(int id) { 
        this.id = id; 
    }

    public int getId() { 
        return id; 
    }
}