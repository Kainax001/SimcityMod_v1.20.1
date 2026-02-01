package com.kainax00.simcitymod.manager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Purpose: Manages the persistence of World Border configurations.
 * Specifically, it saves and restores the "Center" position of the world border
 * for each dimension to a JSON file (simcity_borders.json) in the world directory.
 */
public class BorderStateManager {
    
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILENAME = "simcity_borders.json";

    // Data Structure: Dimension ID (String) -> Center Coordinates (CenterData)
    private static Map<String, CenterData> borderData = new HashMap<>();

    /**
     * Simple POJO for JSON serialization of coordinates.
     */
    public static class CenterData {
        public int x;
        public int z;
        public CenterData(int x, int z) { this.x = x; this.z = z; }
    }

    /**
     * Resolves the path to the storage file located in the world's root directory.
     */
    private static File getFile(MinecraftServer server) {
        Path worldPath = server.getWorldPath(LevelResource.ROOT);
        return worldPath.resolve(FILENAME).toFile();
    }

    /**
     * Loads the border data from the disk into memory.
     * If the file does not exist, it initializes an empty file.
     */
    public static void load(MinecraftServer server) {
        File file = getFile(server);
        if (!file.exists()) {
            save(server); // Create an empty file
            return;
        }

        try (FileReader reader = new FileReader(file)) {
            Type type = new TypeToken<Map<String, CenterData>>(){}.getType();
            Map<String, CenterData> loaded = GSON.fromJson(reader, type);
            if (loaded != null) {
                borderData = loaded;
            }
        } catch (IOException e) {
            LOGGER.error("Failed to load border data", e);
        }
    }

    /**
     * Saves the current in-memory border data to the disk.
     */
    public static void save(MinecraftServer server) {
        File file = getFile(server);
        try (FileWriter writer = new FileWriter(file)) {
            GSON.toJson(borderData, writer);
        } catch (IOException e) {
            LOGGER.error("Failed to save border data", e);
        }
    }

    /**
     * Updates the center position for a specific dimension and saves it immediately.
     */
    public static void setCenter(ServerLevel level, int x, int z) {
        String dimId = level.dimension().location().toString();
        borderData.put(dimId, new CenterData(x, z));
        save(level.getServer());
    }

    /**
     * Retrieves the saved center position for a specific dimension.
     * @return BlockPos containing the center (y=0), or null if no data exists.
     */
    public static BlockPos getCenter(ServerLevel level) {
        String dimId = level.dimension().location().toString();
        if (borderData.containsKey(dimId)) {
            CenterData data = borderData.get(dimId);
            return new BlockPos(data.x, 0, data.z);
        }
        return null;
    }
}