package com.kainax00.simcitymod.util;

import com.kainax00.simcitymod.SimcityMod;
import com.kainax00.simcitymod.data.enums.SimDimensionType;
import net.minecraft.resources.ResourceLocation;

/**
 * Purpose: Utility class for handling ResourceLocation creation and parsing.
 * Provides helper methods to convert Strings to ResourceLocations.
 */
public class IdentifierUtil {

    /**
     * Creates a ResourceLocation from a namespace and path.
     * @param namespace The mod ID or namespace (e.g., "minecraft").
     * @param path The path (e.g., "stone").
     * @return A new ResourceLocation instance.
     */
    public static ResourceLocation create(String namespace, String path) {
        return new ResourceLocation(namespace, path);
    }

    /**
     * Parses a string representation into a ResourceLocation.
     * @param location The string location (e.g., "minecraft:stone").
     * @return A new ResourceLocation instance.
     */
    public static ResourceLocation parse(String location) {
        return new ResourceLocation(location);
    }
    
    /**
     * Retrieves the namespace part of a ResourceLocation.
     */
    public static String getNamespace(ResourceLocation id) {
        return id.getNamespace();
    }

    /**
     * Retrieves the path part of a ResourceLocation.
     */
    public static String getPath(ResourceLocation id) {
        return id.getPath();
    }

    /**
     * Generates a fully qualified dimension ID string.
     * Required by TeleportManager to locate dynamic dimensions.
     * @param type The dimension type (WILD, NETHER, etc.).
     * @param version The version number.
     * @return e.g., "simcitymod:wild_dimension_v1"
     */
    public static String makeDimensionId(SimDimensionType type, int version) {
        return SimcityMod.MOD_ID + ":" + type.getIdPrefix() + "_v" + version;
    }
}