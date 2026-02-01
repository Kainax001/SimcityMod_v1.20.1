package com.kainax00.simcitymod.command;

import com.kainax00.simcitymod.data.enums.ChunkType;
import com.kainax00.simcitymod.data.info.ChunkInfo;
import com.kainax00.simcitymod.manager.ChunkManager;
import com.kainax00.simcitymod.manager.PlayerDataManager;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.logging.LogUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

/**
 * Purpose: Handles commands related to chunk management.
 * Allows admins to set chunk types (Residential, Wilderness, etc.) individually or in shapes (Square/Circle).
 * * Usage:
 * - /sim admin chunk settype <type>
 * - /sim admin chunk setsquare <radius> <type>
 * - /sim admin chunk setcircle <radius> <type>
 * - /sim chunkinfo
 */
public class ChunkCommandExecutor {

    private static final Logger LOGGER = LogUtils.getLogger();

    /**
     * Sets the type of the single chunk where the player is standing.
     */
    public static int setChunkType(CommandContext<CommandSourceStack> context) {
        try {
            CommandSourceStack source = context.getSource();
            ServerPlayer player = source.getPlayerOrException();
            String typeStr = StringArgumentType.getString(context, "type");
            ChunkPos chunkPos = new ChunkPos(player.blockPosition());
            Level level = player.level();

            ChunkType type = parseChunkType(typeStr);
            if (type == null) {
                source.sendFailure(Component.translatable("simcitymod.command.chunk.invalid_type"));
                return 0;
            }

            updateChunk(level, chunkPos, type);
            PlayerDataManager.saveAll(source.getServer());

            source.sendSuccess(() -> Component.translatable("simcitymod.command.chunk.set.success", type.name()), true);
            return 1;
        } catch (Exception e) {
            LOGGER.error("Error executing setChunkType", e);
            return 0;
        }
    }

    /**
     * Sets the type of chunks within a square radius around the player.
     * Useful for quickly clearing or claiming large areas.
     */
    public static int setChunkSquare(CommandContext<CommandSourceStack> context) {
        try {
            CommandSourceStack source = context.getSource();
            ServerPlayer player = source.getPlayerOrException();
            Level level = player.level();
            
            int radius = IntegerArgumentType.getInteger(context, "radius");
            String typeStr = StringArgumentType.getString(context, "type");
            
            ChunkType type = parseChunkType(typeStr);
            if (type == null) {
                source.sendFailure(Component.translatable("simcitymod.command.chunk.invalid_type"));
                return 0;
            }

            ChunkPos center = player.chunkPosition();
            int minX = center.x - radius;
            int maxX = center.x + radius;
            int minZ = center.z - radius;
            int maxZ = center.z + radius;

            int count = 0;
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    updateChunk(level, new ChunkPos(x, z), type);
                    count++;
                }
            }

            PlayerDataManager.saveAll(source.getServer());
            
            final int total = count;
            source.sendSuccess(() -> Component.translatable("simcitymod.command.chunk.set.square.success", total, type.name()), true);
            return 1;

        } catch (Exception e) {
            LOGGER.error("Error executing setChunkSquare", e);
            return 0;
        }
    }

    /**
     * Sets the type of chunks within a circular radius.
     * Used for creating organic-looking zones or city limits.
     */
    public static int setChunkCircle(CommandContext<CommandSourceStack> context) {
        try {
            CommandSourceStack source = context.getSource();
            ServerPlayer player = source.getPlayerOrException();
            Level level = player.level();
            
            int radius = IntegerArgumentType.getInteger(context, "radius");
            String typeStr = StringArgumentType.getString(context, "type");
            
            ChunkType type = parseChunkType(typeStr);
            if (type == null) {
                source.sendFailure(Component.translatable("simcitymod.command.chunk.invalid_type"));
                return 0;
            }

            ChunkPos center = player.chunkPosition();
            int count = 0;

            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dz * dz <= radius * radius) {
                        updateChunk(level, new ChunkPos(center.x + dx, center.z + dz), type);
                        count++;
                    }
                }
            }

            PlayerDataManager.saveAll(source.getServer());
            
            final int total = count;
            source.sendSuccess(() -> Component.translatable("simcitymod.command.chunk.set.circle.success", total, type.name()), true);
            return 1;

        } catch (Exception e) {
            LOGGER.error("Error executing setChunkCircle", e);
            return 0;
        }
    }

    /**
     * Displays information about the current chunk to the player.
     * Shows owner, type, and coordinates.
     */
    public static int showChunkInfo(CommandContext<CommandSourceStack> context) {
        try {
            ServerPlayer player = context.getSource().getPlayerOrException();
            ChunkPos chunkPos = new ChunkPos(player.blockPosition());
            Level level = player.level();
            
            ChunkInfo info = ChunkManager.getChunkInfo(level, chunkPos);

            ChunkType type = (info != null) ? info.getType() : ChunkType.WILDERNESS_RESET;
            String ownerName = "None";

            if (info != null) {
                if (info.getOwnerName() != null) {
                    ownerName = info.getOwnerName();
                } else if (info.getOwner() != null) {
                    ownerName = PlayerDataManager.getPlayerName(info.getOwner());
                }
            }

            player.displayClientMessage(Component.translatable("simcitymod.command.chunk.info.header"), false);
            player.displayClientMessage(Component.translatable("simcitymod.command.chunk.info.location", chunkPos.toString()), false);
            player.displayClientMessage(Component.translatable("simcitymod.command.chunk.info.type", type.name()), false);
            player.displayClientMessage(Component.translatable("simcitymod.command.chunk.info.owner", ownerName), false);
            
            return 1;
        } catch (Exception e) {
            return 0;
        }
    }

    private static void updateChunk(Level level, ChunkPos pos, ChunkType type) {
        ChunkManager.setChunkType(level, pos, type);

        // If the chunk is no longer residential, clear ownership data
        if (type != ChunkType.RESIDENTIAL) {
            ChunkInfo info = ChunkManager.getChunkInfo(level, pos);
            if (info != null) {
                info.setOwner(null);
                info.setOwnerName(null);
                ChunkManager.setChunkData(level, pos, info);
            }
        }
    }

    private static ChunkType parseChunkType(String str) {
        try {
            return ChunkType.valueOf(str.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}