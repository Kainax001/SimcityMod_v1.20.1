package com.kainax00.simcitymod.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.kainax00.simcitymod.SimcityMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Purpose: Manages the configuration and loading of custom villager trades from JSON files.
 * Allows server administrators to customize economy and trading recipes without modifying code.
 *
 * Usage:
 * - Automatically loads on server startup via load().
 * - specific entities can request trades via getOffersFromFile().
 */
public class TradeConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String CONFIG_DIR_NAME = "simcitymod";

    // Cache for loaded trade recipes mapped by trader key (e.g., "mineral", "seafood")
    private static final Map<String, List<TradeRecipe>> tradeMap = new HashMap<>();

    /**
     * DTO (Data Transfer Object) representing a single trade recipe in the JSON configuration.
     */
    public static class TradeRecipe {
        public String inputItem;   // e.g., "minecraft:emerald"
        public int inputCount;     // e.g., 32
        public String outputItem;  // e.g., "simcitymod:chunk_ticket"
        public int outputCount;    // e.g., 1

        // Optional fields with default values
        public int maxUses = 100;
        public int xp = 0;
        public float priceMultiplier = 0.0f;

        /**
         * Converts this configuration DTO into a Minecraft MerchantOffer object.
         * @return A usable MerchantOffer, or null if items are invalid.
         */
        public MerchantOffer toMerchantOffer() {
            try {
                Item buyItem = ForgeRegistries.ITEMS.getValue(new ResourceLocation(inputItem));
                Item sellItem = ForgeRegistries.ITEMS.getValue(new ResourceLocation(outputItem));

                if (buyItem == null || sellItem == null) {
                    return null;
                }

                ItemStack buyStack = new ItemStack(buyItem, inputCount);
                ItemStack sellStack = new ItemStack(sellItem, outputCount);

                return new MerchantOffer(buyStack, sellStack, maxUses, xp, priceMultiplier);
            } catch (Exception e) {
                SimcityMod.LOGGER.error("Error creating MerchantOffer for: " + inputItem + " -> " + outputItem, e);
                return null;
            }
        }
    }

    /**
     * Initializes the trade configuration.
     * Creates the config directory if it doesn't exist and loads all defined trade files.
     */
    public static void load() {
        Path configDir = FMLPaths.CONFIGDIR.get().resolve(CONFIG_DIR_NAME);
        if (!configDir.toFile().exists()) {
            configDir.toFile().mkdirs();
        }

        // Load specific trader configurations
        loadSpecificTrade(configDir, "trades.json", "default");
        loadSpecificTrade(configDir, "trades_mineral.json", "mineral");
        loadSpecificTrade(configDir, "trades_seafood.json", "seafood");
        loadSpecificTrade(configDir, "trades_agri.json", "agri");
        loadSpecificTrade(configDir, "trades_exchange.json", "exchange");
        loadSpecificTrade(configDir, "trades_misc.json", "misc");
        
        // Pre-load chunk trader to ensure file existence
        loadSpecificTrade(configDir, "claim_trades.json", "claim_trader");
    }

    /**
     * Loads a specific JSON file and caches its contents in the tradeMap.
     */
    private static void loadSpecificTrade(Path dir, String fileName, String key) {
        File file = dir.resolve(fileName).toFile();

        if (!file.exists()) {
            copyDefaultFromResources("/assets/simcitymod/config/" + fileName, file);
        }

        try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8)) {
            List<TradeRecipe> trades = GSON.fromJson(reader, new TypeToken<List<TradeRecipe>>(){}.getType());
            tradeMap.put(key, trades != null ? trades : new ArrayList<>());
            SimcityMod.LOGGER.info("SimCityMod: Loaded trades for {} (Count: {})", key, tradeMap.get(key).size());
        } catch (Exception e) {
            SimcityMod.LOGGER.error("Error loading trade config: " + fileName, e);
            tradeMap.put(key, new ArrayList<>());
        }
    }

    /**
     * Directly reads a JSON file and returns a list of MerchantOffers.
     * Useful for entities that need to fetch trades dynamically.
     * * @param fileName The name of the JSON file to read.
     * @return A MerchantOffers object containing valid trades.
     */
    public static MerchantOffers getOffersFromFile(String fileName) {
        MerchantOffers offers = new MerchantOffers();
        Path configDir = FMLPaths.CONFIGDIR.get().resolve(CONFIG_DIR_NAME);
        File file = configDir.resolve(fileName).toFile();

        if (!file.exists()) {
            return offers;
        }

        try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8)) {
            List<TradeRecipe> recipes = GSON.fromJson(reader, new TypeToken<List<TradeRecipe>>(){}.getType());
            
            if (recipes != null) {
                for (TradeRecipe recipe : recipes) {
                    if (recipe.inputItem != null && recipe.outputItem != null) {
                        MerchantOffer offer = recipe.toMerchantOffer();
                        if (offer != null) {
                            offers.add(offer);
                        }
                    }
                }
            }
        } catch (Exception e) {
            SimcityMod.LOGGER.error("Failed to parse trade file: " + fileName, e);
        }
        return offers;
    }

    /**
     * Copies a default configuration file from the mod's internal resources to the config directory.
     */
    private static void copyDefaultFromResources(String resourcePath, File destination) {
        try (InputStream is = TradeConfig.class.getResourceAsStream(resourcePath)) {
            if (is == null) {
                // If resource is missing, create an empty array file to prevent crashes
                Files.write(destination.toPath(), "[]".getBytes(StandardCharsets.UTF_8));
                return;
            }
            Files.copy(is, destination.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            SimcityMod.LOGGER.error("Failed to create default config file: " + resourcePath, e);
        }
    }

    /**
     * Retrieves the cached list of trade recipes for a given key.
     */
    public static List<TradeRecipe> getTrades(String key) {
        return tradeMap.getOrDefault(key, new ArrayList<>());
    }
}