package com.kainax00.simcitymod.command;

import com.kainax00.simcitymod.manager.WaveManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/**
 * Purpose: Registers commands for managing server-wide events.
 * Primarily used to trigger or stop mob waves manually.
 * * Usage:
 * - /final event wave [level]
 * - /final event stop
 */
public class EventCommand {
    
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("final")
            .requires(source -> source.hasPermission(2)) // Requires permission level 2 (Admin)
            .then(Commands.literal("event")
                .then(Commands.literal("wave")
                    .then(Commands.argument("level", IntegerArgumentType.integer(1, 7))
                        .executes(context -> {
                            ServerLevel level = context.getSource().getServer().getLevel(Level.OVERWORLD);
                            int wave = IntegerArgumentType.getInteger(context, "level");
                            if (level != null) WaveManager.startWave(level, wave);
                            return 1;
                        })
                    )
                    // Default to wave 1 if no level specified
                    .executes(context -> {
                        ServerLevel level = context.getSource().getServer().getLevel(Level.OVERWORLD);
                        if (level != null) WaveManager.startWave(level, 1);
                        return 1;
                    })
                )
                .then(Commands.literal("stop")
                    .executes(context -> {
                        ServerLevel level = context.getSource().getServer().getLevel(Level.OVERWORLD);
                        if (level != null) {
                            WaveManager.stopWave(level);
                        }
                        return 1;
                    })
                )
            )
        );
    }
}