package com.kainax00.simcitymod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

/**
 * Purpose: Represents the Agricultural Trader NPC.
 * Deals in farming and crop-related items.
 */
public class AgriTraderEntity extends TraderEntity {

    public AgriTraderEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    public String getTraderType() {
        return "agri"; // Matches key in TradeConfig
    }

    @Override
    public String getTexturePath() {
        // Uses the vanilla Farmer villager texture
        return "textures/entity/villager/farmer.png";
    }
}