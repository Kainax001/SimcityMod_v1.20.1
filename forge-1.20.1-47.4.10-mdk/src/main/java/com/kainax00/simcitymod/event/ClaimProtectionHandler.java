package com.kainax00.simcitymod.event;

import com.kainax00.simcitymod.SimcityMod;
import com.kainax00.simcitymod.manager.ChunkManager;
import com.kainax00.simcitymod.manager.PlayerDataManager;
import com.kainax00.simcitymod.data.enums.ChunkType;
import com.kainax00.simcitymod.data.enums.PermissionLevel;
import com.kainax00.simcitymod.data.info.PlayerInfo;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Purpose: Enforces chunk protection rules within the game world.
 * Intercepts player actions (block breaking, placing, interacting) and cancels them
 * if the player does not have permission for the specific chunk zone (Residential, Protected).
 */
@Mod.EventBusSubscriber(modid = SimcityMod.MOD_ID)
public class ClaimProtectionHandler {

    // Cache to prevent spamming the denial message to the player (e.g., when mining fast)
    private static final WeakHashMap<UUID, Long> messageCooldowns = new WeakHashMap<>();
    private static final long COOLDOWN_MS = 2000;

    // ==========================================
    // Event Listeners
    // ==========================================

    /**
     * Prevent block breaking in protected areas.
     */
    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        // [Fix] LevelAccessor -> Level casting
        if (!(event.getLevel() instanceof Level level)) return;

        if (isActionDenied(event.getPlayer(), level, new ChunkPos(event.getPos()))) {
            event.setCanceled(true);
            sendDenyMessage(event.getPlayer());
        }
    }

    /**
     * Prevent block placing in protected areas.
     */
    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getEntity() instanceof Player player) {
            // [Fix] LevelAccessor -> Level casting
            if (!(event.getLevel() instanceof Level level)) return;

            if (isActionDenied(player, level, new ChunkPos(event.getPos()))) {
                event.setCanceled(true);
                sendDenyMessage(player);
            }
        }
    }

    /**
     * Prevent block interaction (chests, doors, buttons) in protected areas.
     */
    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.RightClickBlock event) {
        // PlayerInteractEvent already provides Level, no casting needed usually, but safe to use directly
        if (isActionDenied(event.getEntity(), event.getLevel(), new ChunkPos(event.getPos()))) {
            event.setUseBlock(Event.Result.DENY);
            sendDenyMessage(event.getEntity());
        }
    }

    /**
     * Prevent explosion damage to blocks in protected or owned residential areas.
     */
    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        Level level = event.getLevel();
        // Remove blocks from the explosion list if they are in a protected chunk
        event.getAffectedBlocks().removeIf(pos -> {
            ChunkPos chunkPos = new ChunkPos(pos);
            ChunkType type = ChunkManager.getChunkType(level, chunkPos);
            
            // Protected chunks are always immune to explosions
            if (type == ChunkType.PROTECTED) return true;
            
            // Residential chunks are immune if they have an owner
            return type == ChunkType.RESIDENTIAL && ChunkManager.getOwner(level, chunkPos) != null;
        });
    }

    // ==========================================
    // Helper Methods
    // ==========================================

    /**
     * Checks if the player has administrative privileges.
     * Creative mode players or those with PermissionLevel.ADMIN bypass protections.
     */
    private static boolean isAdmin(Player player) {
        if (player.isCreative()) return true;
        if (player.hasPermissions(2)) return true;
        
        PlayerInfo info = PlayerDataManager.getPlayerData(player);
        return info != null && info.getPermissionLevel() == PermissionLevel.ADMIN;
    }

    /**
     * Sends a "Chunk Protected" warning message to the player, respecting the cooldown.
     */
    private static void sendDenyMessage(Player player) {
        long currentTime = System.currentTimeMillis();
        long lastTime = messageCooldowns.getOrDefault(player.getUUID(), 0L);

        if (currentTime - lastTime > COOLDOWN_MS) {
            player.displayClientMessage(Component.translatable("message.simcitymod.chunk_protected"), false);
            messageCooldowns.put(player.getUUID(), currentTime);
        }
    }

    /**
     * Core logic to determine if an action should be denied.
     * 1. Checks if player is admin (bypass).
     * 2. Checks chunk type (Protected vs Residential).
     * 3. Checks ownership and friend status.
     */
    private static boolean isActionDenied(Player player, Level level, ChunkPos chunkPos) {
        if (level.isClientSide()) return false;
        if (isAdmin(player)) return false;

        ChunkType type = ChunkManager.getChunkType(level, chunkPos);

        // 1. Protected Zone: Only admins can modify
        if (type == ChunkType.PROTECTED) {
            return true;
        }

        // 2. Residential Zone: Check ownership
        if (type == ChunkType.RESIDENTIAL) {
            return isStrangerResidential(player, level, chunkPos);
        }

        return false;
    }

    /**
     * Checks if a residential chunk belongs to someone else (a stranger).
     * Returns true if the player has NO rights to modify this chunk.
     */
    private static boolean isStrangerResidential(Player player, Level level, ChunkPos chunkPos) {
        UUID owner = ChunkManager.getOwner(level, chunkPos);
        
        // If unowned or owned by self, allow action
        if (owner == null || owner.equals(player.getUUID())) return false;

        // Check if the player is a friend of the owner
        // [Fix] Removed incorrect 3rd argument (level.getServer())
        return !PlayerDataManager.isFriend(owner, player.getUUID());
    }
}