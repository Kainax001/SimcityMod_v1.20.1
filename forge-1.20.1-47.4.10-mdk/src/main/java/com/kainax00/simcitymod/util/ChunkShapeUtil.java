package com.kainax00.simcitymod.util;

import net.minecraft.world.level.ChunkPos;
import java.util.HashSet;
import java.util.Set;

/**
 * Purpose: Utility class for calculating chunk positions based on geometric shapes.
 * Used for features that require selecting multiple chunks, such as area claiming or scanning.
 */
public class ChunkShapeUtil {

    /**
     * Defines the supported geometric shapes for chunk selection.
     */
    public enum ShapeType {
        SQUARE,
        CIRCLE
    }

    /**
     * Generates a set of ChunkPos based on the specified shape, center, and radius.
     *
     * @param shape  The shape of the selection (SQUARE or CIRCLE).
     * @param center The central chunk position.
     * @param radius The radius or extent of the selection (0 = center only).
     * @return A Set of ChunkPos covered by the shape.
     */
    public static Set<ChunkPos> getChunks(ShapeType shape, ChunkPos center, int radius) {
        switch (shape) {
            case SQUARE:
                return getSquareChunks(center, radius);
            case CIRCLE:
                return getCircleChunks(center, radius);
            default:
                return new HashSet<>();
        }
    }

    /**
     * Calculates chunks in a square shape around a center.
     *
     * @param center The center chunk.
     * @param radius The distance from the center to the edge (e.g., radius 1 generates a 3x3 grid).
     * @return A Set of ChunkPos forming a square.
     */
    public static Set<ChunkPos> getSquareChunks(ChunkPos center, int radius) {
        Set<ChunkPos> chunks = new HashSet<>();
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                chunks.add(new ChunkPos(center.x + x, center.z + z));
            }
        }
        return chunks;
    }

    /**
     * Calculates chunks in a circular shape around a center.
     *
     * @param center The center chunk.
     * @param radius The radius of the circle.
     * @return A Set of ChunkPos forming a circle (based on squared Euclidean distance).
     */
    public static Set<ChunkPos> getCircleChunks(ChunkPos center, int radius) {
        Set<ChunkPos> chunks = new HashSet<>();
        int radiusSq = radius * radius;
        
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (x * x + z * z <= radiusSq) {
                    chunks.add(new ChunkPos(center.x + x, center.z + z));
                }
            }
        }
        return chunks;
    }
}