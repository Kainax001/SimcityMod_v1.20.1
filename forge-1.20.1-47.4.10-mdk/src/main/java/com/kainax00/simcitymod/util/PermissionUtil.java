package com.kainax00.simcitymod.util;

import com.kainax00.simcitymod.manager.PlayerDataManager;
import com.kainax00.simcitymod.data.enums.PermissionLevel;
import com.kainax00.simcitymod.data.info.PlayerInfo;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Purpose: Utility class for checking player permission levels.
 * Primarily used to restrict access to administrative commands and features.
 */
public class PermissionUtil {
    
    /**
     * Checks if a specific player has Administrator privileges.
     * @param player The player to check.
     * @return true if the player has PermissionLevel.ADMIN, false otherwise.
     */
    public static boolean hasAdminPermission(Player player) {
        if (player == null) return false;

        PlayerInfo info = PlayerDataManager.getPlayerData(player);

        return info != null && info.getPermissionLevel() == PermissionLevel.ADMIN;
    }

    /**
     * Checks if a command source has Administrator privileges.
     * Console/CommandBlock sources are always considered admins.
     * @param source The command source stack.
     * @return true if the source is not a player (e.g., Console) or if the player has admin rights.
     */
    public static boolean hasAdminPermission(CommandSourceStack source) {
        // Console or Command Block always has permission
        if (!source.isPlayer()) {
            return true; 
        }

        // Check if the executing entity is a player with admin rights
        if (source.getEntity() instanceof ServerPlayer serverPlayer) {
            return hasAdminPermission(serverPlayer);
        }

        return false;
    }
}