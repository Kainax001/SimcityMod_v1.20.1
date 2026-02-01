package com.kainax00.simcitymod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

/**
 * Purpose: Represents the Claim Trader NPC.
 * Sells items related to land claiming and protection (e.g., Chunk Tickets).
 * Visually distinct using the Wandering Trader texture.
 */
public class ClaimTraderEntity extends TraderEntity {

    public ClaimTraderEntity(EntityType<? extends PathfinderMob> type, Level level) { 
        super(type, level); 
    }

    @Override
    public String getTraderType() {
        // Returns the key for loading specific trades from JSON
        return "claim_trader"; 
    }

    @Override
    public String getTexturePath() {
        return "textures/entity/wandering_trader.png"; 
    }
}