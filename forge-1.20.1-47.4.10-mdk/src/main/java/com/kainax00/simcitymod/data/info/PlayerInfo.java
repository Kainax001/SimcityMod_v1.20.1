package com.kainax00.simcitymod.data.info;

import com.kainax00.simcitymod.config.Config;
import com.kainax00.simcitymod.data.enums.PermissionLevel;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Purpose: Represents the persistent data and state of a player in the SimCity mod.
 * This class handles:
 * - Identity and social relations (UUID, Name, Friends)
 * - Land claiming limits (Base limit from config + Bonus limit)
 * - Dimension access flags (Nether, End)
 * - Permission levels for mod commands
 */
public class PlayerInfo {

    // Identity
    private UUID uuid;
    private String playerName;
    private Set<UUID> friends;
    
    // Claim Limits
    private int bonusLimit;
    private int baseLimit;
    private int maxLimit;
    
    // Claim Data
    private int claimedCount;
    private List<Long> claimedChunks;
    private PermissionLevel permissionLevel;

    // Progression Flags
    private boolean canEnterNether;
    private boolean canEnterEnd;

    /**
     * Initializes a new player profile with default settings.
     * Sets the initial claim limit based on the server configuration.
     *
     * @param uuid The unique identifier of the player.
     * @param playerName The display name of the player.
     */
    public PlayerInfo(UUID uuid, String playerName) {
        this.uuid = uuid;
        this.playerName = playerName;
        this.friends = new HashSet<>();
        this.bonusLimit = 0;

        int currentBase = 4;
        if (Config.MAX_CLAIMS_PER_PLAYER != null) {
            currentBase = Config.MAX_CLAIMS_PER_PLAYER.get();
        }
        
        this.baseLimit = currentBase;
        this.maxLimit = currentBase + this.bonusLimit; 
        
        this.claimedCount = 0;
        this.claimedChunks = new ArrayList<>();
        this.permissionLevel = PermissionLevel.NONE;

        this.canEnterNether = false;
        this.canEnterEnd = false;
    }

    // -------------------------------------------------------------------------
    // Getters & Setters
    // -------------------------------------------------------------------------

    public UUID getUuid() { 
        return uuid; 
    }
    
    public void setUuid(UUID uuid) { 
        this.uuid = uuid; 
    }

    public String getPlayerName() { 
        return playerName; 
    }
    
    public void setPlayerName(String playerName) { 
        this.playerName = playerName; 
    }

    public Set<UUID> getFriends() { 
        if (this.friends == null) {
            this.friends = new HashSet<>();
        }
        return friends; 
    }
    
    public void setFriends(Set<UUID> friends) { 
        this.friends = friends; 
    }

    /**
     * Retrieves the base claim limit. 
     * Always fetches the latest value from the Config to ensure synchronization.
     */
    public int getBaseLimit() { 
        if (Config.MAX_CLAIMS_PER_PLAYER != null) {
            this.baseLimit = Config.MAX_CLAIMS_PER_PLAYER.get();
        }
        return baseLimit; 
    }
    
    public void setBaseLimit(int baseLimit) { 
        this.baseLimit = baseLimit; 
    }

    public int getBonusLimit() { 
        return bonusLimit; 
    }
    
    public void setBonusLimit(int bonusLimit) { 
        this.bonusLimit = bonusLimit; 
    }

    /**
     * Calculates the total maximum claim limit (Base + Bonus).
     */
    public int getMaxLimit() { 
        this.maxLimit = getBaseLimit() + this.bonusLimit;
        return maxLimit; 
    }
    
    public void setMaxLimit(int maxLimit) { 
        this.maxLimit = maxLimit; 
    }

    public int getClaimedCount() { 
        return claimedCount; 
    }
    
    public void setClaimedCount(int claimedCount) { 
        this.claimedCount = claimedCount; 
    }

    public List<Long> getClaimedChunks() {
        if (this.claimedChunks == null) {
            this.claimedChunks = new ArrayList<>();
        }
        return claimedChunks;
    }
    
    public void setClaimedChunks(List<Long> claimedChunks) { 
        this.claimedChunks = claimedChunks; 
    }

    public PermissionLevel getPermissionLevel() {
        if (this.permissionLevel == null) {
            this.permissionLevel = PermissionLevel.NONE;
        }
        return permissionLevel;
    }
    
    public void setPermissionLevel(PermissionLevel permissionLevel) { 
        this.permissionLevel = permissionLevel; 
    }

    public boolean canEnterNether() { 
        return canEnterNether; 
    }
    
    public void setCanEnterNether(boolean canEnterNether) { 
        this.canEnterNether = canEnterNether; 
    }

    public boolean canEnterEnd() { 
        return canEnterEnd; 
    }
    
    public void setCanEnterEnd(boolean canEnterEnd) { 
        this.canEnterEnd = canEnterEnd; 
    }
}