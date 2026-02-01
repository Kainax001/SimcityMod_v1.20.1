package com.kainax00.simcitymod.event;

import com.kainax00.simcitymod.SimcityMod;
import com.kainax00.simcitymod.entity.TraderEntity;
import com.kainax00.simcitymod.registry.ModEntities;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Purpose: Handles events fired on the Mod Event Bus during startup.
 * Primarily used to register default entity attributes (like Max Health, Movement Speed) 
 * for all custom entities introduced by the mod.
 */
@Mod.EventBusSubscriber(modid = SimcityMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEventBusEvents {

    /**
     * Event Listener: Triggered when entity attributes are being created.
     * We must register the attribute map for every custom entity type here.
     */
    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        // Register attributes for all trader types using the common base attributes
        // defined in TraderEntity.createAttributes().
        
        event.put(ModEntities.MINERAL_TRADER.get(), TraderEntity.createAttributes().build());
        event.put(ModEntities.AGRI_TRADER.get(), TraderEntity.createAttributes().build());
        event.put(ModEntities.SEAFOOD_TRADER.get(), TraderEntity.createAttributes().build());
        event.put(ModEntities.EXCHANGE_TRADER.get(), TraderEntity.createAttributes().build());
        event.put(ModEntities.MISC_TRADER.get(), TraderEntity.createAttributes().build());
        event.put(ModEntities.CLAIM_TRADER.get(), TraderEntity.createAttributes().build());
    }
}