package com.kainax00.simcitymod.manager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.kainax00.simcitymod.SimcityMod;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Purpose: Tracks and persists trade statistics for all items exchanged with custom traders.
 * Stores data in 'simcity_trade_stats.json' to allow admins to analyze the server economy.
 */
@Mod.EventBusSubscriber(modid = SimcityMod.MOD_ID)
public class TradeMonitorManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    
    // Key: Item Registry ID (e.g., "minecraft:iron_ingot") -> Value: Statistics Object
    private static Map<String, ItemTradeStat> tradeStats = new HashMap<>();

    /**
     * Inner class to hold buy/sell counts for a specific item.
     */
    public static class ItemTradeStat {
        public long totalBoughtFromPlayer = 0; // Items merchant BOUGHT from player (Player sold)
        public long totalSoldToPlayer = 0;     // Items merchant SOLD to player (Player bought)
    }

    // ==========================================
    // Core Logic: Called on Trade Event
    // ==========================================

    /**
     * Updates trade statistics when a transaction occurs.
     * @param costItem   The item paid by the player (Merchant buys this).
     * @param resultItem The item received by the player (Merchant sells this).
     * @param server     Server instance for potential saving context.
     */
    public static void onTrade(ItemStack costItem, ItemStack resultItem, MinecraftServer server) {
        if (server == null) return;

        // 1. Process Cost Item (Merchant 'Buys' from Player)
        if (!costItem.isEmpty()) {
            String itemId = getID(costItem);
            int count = costItem.getCount();
            
            ItemTradeStat stat = tradeStats.computeIfAbsent(itemId, k -> new ItemTradeStat());
            stat.totalBoughtFromPlayer += count;
        }

        // 2. Process Result Item (Merchant 'Sells' to Player)
        if (!resultItem.isEmpty()) {
            String itemId = getID(resultItem);
            int count = resultItem.getCount();

            ItemTradeStat stat = tradeStats.computeIfAbsent(itemId, k -> new ItemTradeStat());
            stat.totalSoldToPlayer += count;
        }

        // Note: Real-time saving is disabled to prevent I/O lag. 
        // Data is saved periodically via onWorldSave.
        // saveAll(server); 
    }

    private static String getID(ItemStack stack) {
        return ForgeRegistries.ITEMS.getKey(stack.getItem()).toString();
    }

    // ==========================================
    // File I/O Logic
    // ==========================================

    private static Path getStatsPath(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve("simcity_trade_stats.json");
    }

    public static void loadAll(MinecraftServer server) {
        Path path = getStatsPath(server);
        if (!Files.exists(path)) return;

        try (Reader reader = Files.newBufferedReader(path)) {
            Type type = new TypeToken<HashMap<String, ItemTradeStat>>(){}.getType();
            Map<String, ItemTradeStat> loaded = GSON.fromJson(reader, type);
            if (loaded != null) {
                tradeStats = loaded;
                SimcityMod.LOGGER.info("Trade stats loaded successfully.");
            }
        } catch (IOException e) {
            SimcityMod.LOGGER.error("Failed to load trade stats", e);
        }
    }

    public static void saveAll(MinecraftServer server) {
        if (server == null) return;
        Path path = getStatsPath(server);
        
        try (Writer writer = Files.newBufferedWriter(path)) {
            GSON.toJson(tradeStats, writer);
        } catch (IOException e) {
            SimcityMod.LOGGER.error("Failed to save trade stats", e);
        }
    }

    // ==========================================
    // Event Handlers (Auto-Save/Load)
    // ==========================================

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        loadAll(event.getServer());
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        saveAll(event.getServer());
    }

    @SubscribeEvent
    public static void onWorldSave(LevelEvent.Save event) {
        if (event.getLevel() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            saveAll(serverLevel.getServer());
        }
    }
}