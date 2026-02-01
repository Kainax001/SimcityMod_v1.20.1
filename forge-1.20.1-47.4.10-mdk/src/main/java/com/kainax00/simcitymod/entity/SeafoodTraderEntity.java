package com.kainax00.simcitymod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

/**
 * Purpose: Represents the Seafood Trader NPC.
 * Deals in fish and ocean-related resources.
 */
public class SeafoodTraderEntity extends TraderEntity {

    public SeafoodTraderEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    public String getTraderType() {
        return "seafood";
    }

    @Override
    public String getTexturePath() {
        // Uses the vanilla Fisherman villager texture
        return "textures/entity/villager/fisherman.png";
    }
}