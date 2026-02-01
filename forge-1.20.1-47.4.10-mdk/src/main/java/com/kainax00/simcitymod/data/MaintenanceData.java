package com.kainax00.simcitymod.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.kainax00.simcitymod.data.enums.SimDimensionType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Manages versioning for custom dimensions.
 * Used to track world resets or updates (e.g., regenerating the mining world).
 * Starts from version 0 for the initial world state.
 */
public class MaintenanceData {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "simcity_dimension_versions.json";

    private static class Data {
        Map<String, Integer> versions = new HashMap<>();
    }

    private static Data data = new Data();

    /**
     * Retrieves the data file location for the current server instance.
     * @param server The Minecraft server instance.
     * @return The file object pointing to the JSON storage.
     */
    private static File getFile(MinecraftServer server) {
        Path worldPath = server.getWorldPath(LevelResource.ROOT);
        return worldPath.resolve(FILE_NAME).toFile();
    }

    /**
     * Gets the current version of a specific dimension.
     * Defaults to 0 if no version data exists.
     * * @param server The server instance.
     * @param type The dimension type to check.
     * @return The current version integer.
     */
    public static int getCurrentVersion(MinecraftServer server, SimDimensionType type) {
        load(server);
        return data.versions.getOrDefault(type.name(), 0);
    }

    /**
     * Increments the version number for a dimension (e.g., 0 -> 1).
     * This is typically called after a dimension reset.
     * * @param server The server instance.
     * @param type The dimension type to increment.
     * @return The new version number.
     */
    public static int incrementVersion(MinecraftServer server, SimDimensionType type) {
        load(server);
        int current = getCurrentVersion(server, type);
        int next = current + 1;
        data.versions.put(type.name(), next);
        save(server);
        return next;
    }

    private static void load(MinecraftServer server) {
        File file = getFile(server);
        if (!file.exists()) return;
        try (FileReader reader = new FileReader(file)) {
            data = GSON.fromJson(reader, Data.class);
            if (data == null) data = new Data();
        } catch (IOException e) { 
            e.printStackTrace(); 
        }
    }

    private static void save(MinecraftServer server) {
        try (FileWriter writer = new FileWriter(getFile(server))) {
            GSON.toJson(data, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}