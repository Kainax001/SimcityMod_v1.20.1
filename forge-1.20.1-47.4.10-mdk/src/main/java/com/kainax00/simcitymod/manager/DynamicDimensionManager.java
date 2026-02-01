package com.kainax00.simcitymod.manager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.kainax00.simcitymod.data.MaintenanceData;
import com.kainax00.simcitymod.data.enums.SimDimensionType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

/**
 * Purpose: Manages the dynamic generation of dimension DataPacks.
 * Since modern Minecraft requires dimensions to be registered via JSON DataPacks at startup,
 * this manager programmatically creates the necessary directory structure and JSON files 
 * (pack.mcmeta, dimension.json) to register new dimension instances (e.g., Wild_v2, Nether_v3).
 */
public class DynamicDimensionManager {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Prepares and creates the datapack for the next version of a dimension.
     * * @param server     The Minecraft Server instance.
     * @param type       The type of dimension to generate (WILD, NETHER, END).
     * @param customSeed Optional seed. If null, a random seed is generated.
     * @return true if the datapack was successfully created.
     */
    public static boolean scheduleNextDimension(MinecraftServer server, SimDimensionType type, Long customSeed) {
        try {
            // 1. Calculate the next version number
            int nextVersion = MaintenanceData.incrementVersion(server, type);
            String dimName = type.getIdPrefix() + "_v" + nextVersion;

            // 2. Define Datapack Directory: world/datapacks/simcity_dynamic_dims
            Path datapackDir = server.getWorldPath(LevelResource.DATAPACK_DIR).resolve("simcity_dynamic_dims");
            Path dimensionDir = datapackDir.resolve("data").resolve("simcitymod").resolve("dimension");

            // 3. Generate Seed
            long seed = (customSeed != null) ? customSeed : new Random().nextLong();

            LOGGER.info("Scheduling new dimension: {} (Seed: {})", dimName, seed);

            // 4. Generate Files
            generateDatapack(datapackDir.toFile(), dimensionDir.toFile(), dimName, type, seed);
            
            return true;

        } catch (IOException e) {
            LOGGER.error("Failed to schedule next dimension generation", e);
            return false;
        }
    }

    /**
     * Core logic to create the directory structure and write JSON files.
     */
    private static void generateDatapack(File packDir, File dimDir, String dimName, SimDimensionType type, long seed) throws IOException {
        // Create directories if they don't exist
        if (!dimDir.exists()) {
            Files.createDirectories(dimDir.toPath());
        }

        // 1. Create pack.mcmeta
        createPackMeta(new File(packDir, "pack.mcmeta"));

        // 2. Create dimension JSON file (e.g., wild_dimension_v2.json)
        createDimensionJson(new File(dimDir, dimName + ".json"), type, seed);
    }

    /**
     * Writes the pack.mcmeta file required for the datapack to be recognized.
     * Note: Pack Format 15 is standard for Minecraft 1.20.1.
     */
    private static void createPackMeta(File file) throws IOException {
        JsonObject pack = new JsonObject();
        JsonObject meta = new JsonObject();
        
        // Pack Format 15 = 1.20.1
        // Pack Format 18 = 1.20.2
        // Pack Format 26 = 1.20.4
        // Pack Format 48 = 1.21+
        meta.addProperty("pack_format", 15); 
        meta.addProperty("description", "SimCity Dynamic Dimensions");
        
        pack.add("pack", meta);
        
        try (FileWriter writer = new FileWriter(file)) { 
            GSON.toJson(pack, writer); 
        }
    }

    /**
     * Writes the actual dimension definition JSON.
     * Configures the generator type (Noise) and biome source (Multi-Noise or The End).
     */
    private static void createDimensionJson(File file, SimDimensionType type, long seed) throws IOException {
        JsonObject root = new JsonObject();
        
        // "type": "minecraft:overworld" or similar (defined in SimDimensionType)
        root.addProperty("type", type.getDimensionType());

        JsonObject generator = new JsonObject();
        generator.addProperty("type", "minecraft:noise");
        generator.addProperty("seed", seed);
        
        // Settings: "minecraft:overworld", "minecraft:nether", etc.
        generator.addProperty("settings", type.getGeneratorSettings()); 

        JsonObject biomeSource = new JsonObject();

        // Configure Biome Source based on dimension type
        if (type == SimDimensionType.END) {
            // The End uses a specific biome source
            biomeSource.addProperty("type", "minecraft:the_end");
            biomeSource.addProperty("seed", seed); 
        } else {
            // Overworld and Nether use Multi-Noise with presets
            biomeSource.addProperty("type", "minecraft:multi_noise");
            biomeSource.addProperty("preset", type.getGeneratorSettings());
        }

        generator.add("biome_source", biomeSource);
        root.add("generator", generator);

        try (FileWriter writer = new FileWriter(file)) {
            GSON.toJson(root, writer);
        }
    }
}