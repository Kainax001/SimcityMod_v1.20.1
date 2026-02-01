package com.kainax00.simcitymod.data.enums;

import java.util.Arrays;

/**
 * Represents the permission levels for players within the mod system.
 */
public enum PermissionLevel {
    /** Standard player permissions. */
    NONE(0),
    
    /** Administrator permissions with access to all commands. */
    ADMIN(1);

    private final int id;

    PermissionLevel(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    /**
     * Resolves a PermissionLevel from its integer ID.
     * @param id The integer ID to look up.
     * @return The corresponding PermissionLevel, or NONE if not found.
     */
    public static PermissionLevel fromId(int id) {
        if (id >= 1) return ADMIN;
        return Arrays.stream(values())
                .filter(level -> level.id == id)
                .findFirst()
                .orElse(NONE);
    }
}