package com.kainax00.simcitymod.command;

import com.kainax00.simcitymod.config.Config;
import com.kainax00.simcitymod.data.enums.SimDimensionType;
import com.kainax00.simcitymod.manager.BorderStateManager;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.logging.LogUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundInitializeBorderPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.border.WorldBorder;
import org.slf4j.Logger;

/**
 * Purpose: Manages world border configurations for different dimensions.
 * Dynamically adjusts the border size based on the dimension type (Wild, Nether, End) and config settings.
 * * Usage:
 * - /sim admin setcenter (Sets the center at the player's current location)
 */
public class WorldCommandExecutor {
    
    private static final Logger LOGGER = LogUtils.getLogger();

    /**
     * Sets the world border center to the executor's position and applies dimension-specific sizing.
     */
    public static int setWorldCenter(CommandContext<CommandSourceStack> context) {
        try {
            ServerLevel level = context.getSource().getLevel();
            BlockPos pos = BlockPos.containing(context.getSource().getPosition());
            WorldBorder border = level.getWorldBorder();
            String dimId = level.dimension().location().toString();
            
            // 1. Set the center of the border
            border.setCenter(pos.getX(), pos.getZ());

            // 2. Persist state
            BorderStateManager.load(context.getSource().getServer());
            BorderStateManager.setCenter(level, pos.getX(), pos.getZ());

            // 3. Determine border size based on dimension config
            double size;
            if (dimId.contains(SimDimensionType.WILD.getIdPrefix())) {
                size = Config.WILD_BORDER_SIZE.get();
            } else if (level.dimension() == Level.OVERWORLD) {
                size = Config.RESIDENTIAL_BORDER_SIZE.get();
            } else if (level.dimension() == Level.NETHER || dimId.contains(SimDimensionType.NETHER.getIdPrefix())) {
                size = Config.NETHER_BORDER_SIZE.get();
            } else if (level.dimension() == Level.END || dimId.contains(SimDimensionType.END.getIdPrefix())) {
                size = Config.END_BORDER_SIZE.get();
            } else {
                size = border.getSize(); // Fallback to current size
            }

            // 4. Apply border properties
            border.setSize(size);
            border.setDamagePerBlock(Config.BORDER_DAMAGE.get());
            border.setWarningBlocks(Config.BORDER_WARNING.get());

            // 5. Synchronize packet to all players in the level to update visuals immediately
            for (ServerPlayer player : level.players()) {
                player.connection.send(new ClientboundInitializeBorderPacket(border));
            }
            
            context.getSource().sendSuccess(() -> Component.translatable("simcitymod.command.admin.setcenter.success", size), true);
            return 1;
        } catch (Exception e) {
            LOGGER.error("Error setting world center", e);
            return 0;
        }
    }
}