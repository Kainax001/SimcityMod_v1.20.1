package com.kainax00.simcitymod.registry;

import com.kainax00.simcitymod.SimcityMod;
import com.kainax00.simcitymod.manager.PlayerDataManager;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Purpose: Handles global server lifecycle events.
 * Primarily used for loading and saving mod data (Player Data, Chunk Claims, etc.)
 * to ensure persistence across server restarts.
 */
@Mod.EventBusSubscriber(modid = SimcityMod.MOD_ID)
public class ModEvents {

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        // Load all persistent data when the server starts
        PlayerDataManager.loadAll(event.getServer());
        SimcityMod.LOGGER.info(">>> [SimCityMod] All data (Players & Claims) loaded successfully.");
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        // Save all persistent data when the server stops
        PlayerDataManager.saveAll(event.getServer());
        SimcityMod.LOGGER.info(">>> [SimCityMod] All data (Players & Claims) saved successfully.");
    }
    
    @SubscribeEvent
    public static void onLevelSave(LevelEvent.Save event) {
        // Periodically save data when the level (world) saves (e.g., auto-save)
        if (event.getLevel().getServer() != null) {
            PlayerDataManager.saveAll(event.getLevel().getServer());
        }
    }
}