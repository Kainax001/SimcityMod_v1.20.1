package com.kainax00.simcitymod.event;

import com.kainax00.simcitymod.config.Config;
import com.kainax00.simcitymod.data.enums.SimDimensionType;
import com.kainax00.simcitymod.manager.BorderStateManager;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundInitializeBorderPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

/**
 * Purpose: Manages the persistence and enforcement of World Border rules.
 * unlike the simple DimensionBorderHandler, this class restores the border's CENTER position
 * from saved data (BorderStateManager) and enforces config-based sizes when levels load.
 */
@Mod.EventBusSubscriber(modid = "simcitymod", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class WorldBorderEventHandler {

    private static final Logger LOGGER = LogUtils.getLogger();

    /**
     * Event Listener: Triggered when a world level loads.
     * Restores the saved border center and applies configuration settings for size/damage.
     */
    @SubscribeEvent
    public static void onLevelLoad(LevelEvent.Load event) {
        // Ensure we are working with a ServerLevel
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        // 1. Restore saved center position from disk
        BorderStateManager.load(level.getServer());
        BlockPos savedCenter = BorderStateManager.getCenter(level);
        
        WorldBorder border = level.getWorldBorder();

        if (savedCenter != null) {
            // Only update if there is a discrepancy to avoid unnecessary packet spam
            if (border.getCenterX() != savedCenter.getX() || border.getCenterZ() != savedCenter.getZ()) {
                border.setCenter(savedCenter.getX(), savedCenter.getZ());
                LOGGER.info("[WorldBorder] Restored Center for {}: {}, {}", level.dimension().location(), savedCenter.getX(), savedCenter.getZ());
            }
        }

        // 2. Enforce size and damage settings based on dimension type
        applyConfigSettings(level, border);
    }

    /**
     * Event Listener: Triggered when a player changes dimensions.
     * Ensures the client receives the correct border packet for the new dimension.
     */
    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ServerLevel level = player.serverLevel();
            player.connection.send(new ClientboundInitializeBorderPacket(level.getWorldBorder()));
        }
    }

    /**
     * Helper method to apply border size and damage rules from the config file.
     */
    private static void applyConfigSettings(ServerLevel level, WorldBorder border) {
        String dimId = level.dimension().location().toString();
        double size;

        // Determine target size based on dimension
        if (dimId.contains(SimDimensionType.WILD.getIdPrefix())) {
            size = Config.WILD_BORDER_SIZE.get();
        } else if (level.dimension() == Level.OVERWORLD) {
            size = Config.RESIDENTIAL_BORDER_SIZE.get();
        } else if (level.dimension() == Level.NETHER || dimId.contains(SimDimensionType.NETHER.getIdPrefix())) {
            size = Config.NETHER_BORDER_SIZE.get();
        } else if (level.dimension() == Level.END || dimId.contains(SimDimensionType.END.getIdPrefix())) {
            size = Config.END_BORDER_SIZE.get();
        } else {
            return; // Unknown dimension, keep default size
        }

        // Apply size if different (tolerance 0.01)
        if (Math.abs(border.getSize() - size) > 0.01) {
            border.setSize(size);
        }

        // Apply damage settings
        border.setDamagePerBlock(Config.BORDER_DAMAGE.get());
        border.setWarningBlocks(Config.BORDER_WARNING.get());
    }
}