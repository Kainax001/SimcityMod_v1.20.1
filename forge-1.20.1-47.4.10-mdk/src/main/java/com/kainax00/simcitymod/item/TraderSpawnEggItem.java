package com.kainax00.simcitymod.item;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;

import java.util.function.Supplier;

/**
 * Purpose: Custom Spawn Egg for mod entities (Traders).
 * Extends ForgeSpawnEggItem to properly handle DeferredRegistry (Lazy Loading)
 * and Dispenser behavior automatically without extra code.
 */
public class TraderSpawnEggItem extends ForgeSpawnEggItem {
    
    /**
     * @param type The supplier for the EntityType (handles mod loading order safely)
     * @param primaryColor The background color of the egg
     * @param secondaryColor The spot color of the egg
     * @param properties Item properties
     */
    public TraderSpawnEggItem(Supplier<? extends EntityType<? extends Mob>> type, int primaryColor, int secondaryColor, Item.Properties properties) {
        super(type, primaryColor, secondaryColor, properties);
    }
}