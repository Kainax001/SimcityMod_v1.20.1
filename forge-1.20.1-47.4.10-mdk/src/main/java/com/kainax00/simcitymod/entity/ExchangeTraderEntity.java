package com.kainax00.simcitymod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

/**
 * Purpose: Represents the Exchange Trader NPC.
 * Handles currency exchange or rare item trades.
 */
public class ExchangeTraderEntity extends TraderEntity {

    public ExchangeTraderEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    public String getTraderType() {
        return "exchange";
    }

    @Override
    public String getTexturePath() {
        // Uses the vanilla Cleric villager texture
        return "textures/entity/villager/cleric.png";
    }
}