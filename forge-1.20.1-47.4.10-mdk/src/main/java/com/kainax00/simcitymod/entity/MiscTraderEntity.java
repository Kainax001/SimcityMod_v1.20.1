package com.kainax00.simcitymod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

/**
 * Purpose: Represents the Miscellaneous Trader NPC.
 * Sells various utility items and general goods.
 */
public class MiscTraderEntity extends TraderEntity {

    public MiscTraderEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    public String getTraderType() {
        return "misc";
    }

    @Override
    public String getTexturePath() {
        // Uses the vanilla Librarian villager texture
        return "textures/entity/villager/librarian.png";
    }
}