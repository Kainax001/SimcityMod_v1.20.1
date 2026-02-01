package com.kainax00.simcitymod.command;

import com.kainax00.simcitymod.config.TradeConfig;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.logging.LogUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

/**
 * Purpose: Handles the hot-reloading of merchant trades from configuration files.
 * Allows server admins to update trades without restarting the server.
 * * Usage:
 * - /sim admin maintenance reloadtrades
 */
public class TradeCommandExecutor {

    private static final Logger LOGGER = LogUtils.getLogger();

    public static int reloadTrades(CommandContext<CommandSourceStack> context) {
        try {
            TradeConfig.load();
            context.getSource().sendSuccess(() -> Component.literal("SimCityMod: Trade config reloaded successfully!"), true);
            return 1;
        } catch (Exception e) {
            LOGGER.error("Failed to reload trades", e);
            context.getSource().sendFailure(Component.literal("Failed to reload trades. Check console for errors."));
            return 0;
        }
    }
}