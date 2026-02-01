package com.kainax00.simcitymod.data.info;

import com.kainax00.simcitymod.util.IdentifierUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import javax.annotation.Nullable;

/**
 * A lightweight serializable representation of a GlobalPos (Dimension + Coordinates).
 * Used for saving spawn points and home locations to JSON.
 */
public class HomeInfo {
    private String dimension;
    private int x, y, z;

    public HomeInfo(String dimension, int x, int y, int z) {
        this.dimension = dimension;
        this.x = x; this.y = y; this.z = z;
    }

    /**
     * Converts a vanilla GlobalPos to a HomeInfo object.
     * @param pos The global position to convert.
     * @return A new HomeInfo instance, or null if pos is null.
     */
    @Nullable
    public static HomeInfo fromGlobalPos(GlobalPos pos) {
        if (pos == null) return null;
        String dim = pos.dimension().location().toString();
        BlockPos p = pos.pos();
        return new HomeInfo(dim, p.getX(), p.getY(), p.getZ());
    }

    /**
     * Reconstructs a GlobalPos from this info.
     * @return The global position object.
     */
    public GlobalPos toGlobalPos() {
        String[] parts = this.dimension.split(":");
        ResourceLocation location = (parts.length == 2)
            ? IdentifierUtil.create(parts[0], parts[1])
            : IdentifierUtil.create("minecraft", "overworld");

        ResourceKey<Level> dimKey = ResourceKey.create(Registries.DIMENSION, location);
        BlockPos pos = new BlockPos(this.x, this.y, this.z);
        return GlobalPos.of(dimKey, pos);
    }
}