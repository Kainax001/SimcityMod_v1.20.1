package com.kainax00.simcitymod.manager;

import com.kainax00.simcitymod.data.MaintenanceData;
import com.kainax00.simcitymod.data.enums.SimDimensionType;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

/**
 * Purpose: Handles maintenance operations triggered by administrator commands.
 * Primarily used to reset specific dimensions (Wild, Nether, End) by scheduling 
 * a new DataPack generation for the next server restart.
 */
public class MaintenanceManager {

    /**
     * Executes the dimension reset logic.
     * 1. Validates the dimension type.
     * 2. Schedules the generation of a new dimension version via DynamicDimensionManager.
     * 3. Notifies the admin and advises a server restart.
     *
     * @param context The command context provided by Brigadier.
     * @param typeStr The dimension type argument (e.g., "WILD", "NETHER").
     * @param seed    Optional seed for the new dimension (can be null).
     * @return Command.SINGLE_SUCCESS on success, 0 on failure.
     */
    public static int executeReset(CommandContext<CommandSourceStack> context, String typeStr, Long seed) {
        try {
            // 1. Parse and Validate Dimension Type
            SimDimensionType type = SimDimensionType.valueOf(typeStr.toUpperCase());
            MinecraftServer server = context.getSource().getServer();

            // 2. Schedule Next Dimension Version
            // This creates the necessary JSON files for the new dimension to load on next boot.
            if (DynamicDimensionManager.scheduleNextDimension(server, type, seed)) {
                String seedMsg = (seed != null) ? String.valueOf(seed) : "Random";
                int nextVer = MaintenanceData.getCurrentVersion(server, type);

                // 3. Send Success Message
                // Usage: "Reset Scheduled for [TYPE] (vX). Seed: [SEED]"
                context.getSource().sendSuccess(() -> Component.translatable(
                    "message.simcitymod.reset.success", type.name(), String.valueOf(nextVer), seedMsg), true);
                
                // 4. Send Restart Warning
                context.getSource().sendSystemMessage(Component.translatable("message.simcitymod.reset.restart_required"));
                
                return Command.SINGLE_SUCCESS;
            }
        } catch (IllegalArgumentException e) {
            // Handle invalid dimension type argument
            context.getSource().sendFailure(Component.translatable("command.simcitymod.maintenance.reset.invalid_type"));
        } catch (Exception e) {
            // Handle unexpected errors during file generation
            context.getSource().sendFailure(Component.literal("Reset Error: " + e.getMessage()));
        }
        return 0;
    }
}