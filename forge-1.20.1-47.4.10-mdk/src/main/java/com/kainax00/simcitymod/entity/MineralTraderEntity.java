package com.kainax00.simcitymod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

/**
 * Purpose: Represents the Mineral Trader NPC.
 * Deals in ores, ingots, and stone materials.
 */
public class MineralTraderEntity extends TraderEntity {

    public MineralTraderEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    public String getTraderType() {
        return "mineral";
    }

    @Override
    public String getTexturePath() {
        // Uses the vanilla Mason villager texture
        return "textures/entity/villager/mason.png";
    }
}