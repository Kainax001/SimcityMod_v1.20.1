package com.kainax00.simcitymod.item;

import com.kainax00.simcitymod.manager.ChunkManager;
import com.kainax00.simcitymod.manager.PlayerDataManager;
import com.kainax00.simcitymod.data.info.PlayerInfo;
import com.kainax00.simcitymod.data.info.ChunkInfo;
import com.kainax00.simcitymod.data.enums.ChunkType;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;

import java.util.UUID;

/**
 * Purpose: Allows players to unclaim a chunk they currently own.
 * Usage: Right-click on a block within the owned chunk.
 * Outcome: The chunk ownership is removed, and the claimed count is decreased.
 */
public class ChunkUnclaimItem extends Item {

    public ChunkUnclaimItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public InteractionResult useOn(UseOnContext pContext) {
        if (!pContext.getLevel().isClientSide() && pContext.getLevel() instanceof ServerLevel serverLevel) {
            Player player = pContext.getPlayer();
            ChunkPos chunkPos = new ChunkPos(pContext.getClickedPos());
            
            UUID owner = ChunkManager.getOwner(serverLevel, chunkPos);
            PlayerInfo data = PlayerDataManager.getPlayerData(player);

            // Verify ownership
            if (owner != null && owner.equals(player.getUUID())) {
                
                // 1. Reset Chunk Data
                ChunkInfo info = ChunkManager.getChunkInfo(serverLevel, chunkPos);
                if (info != null) {
                    info.setOwner(null);
                    info.setOwnerName(null);
                    info.setType(ChunkType.RESIDENTIAL); // Resets to unowned Residential
                    ChunkManager.setChunkData(serverLevel, chunkPos, info);
                }

                // 2. Update Player Data
                if (data.getClaimedChunks().remove(chunkPos.toLong())) {
                    int newCount = Math.max(0, data.getClaimedCount() - 1);
                    data.setClaimedCount(newCount);
                }

                // Save all changes
                PlayerDataManager.saveAll(serverLevel.getServer());

                // Consume item
                if (!player.getAbilities().instabuild) {
                    pContext.getItemInHand().shrink(1);
                }

                player.displayClientMessage(
                    Component.translatable("message.simcitymod.chunk_unclaimed", data.getClaimedCount(), data.getMaxLimit()), 
                    false
                );
            } else {
                player.displayClientMessage(Component.translatable("message.simcitymod.not_your_chunk"), false);
            }
        }
        return InteractionResult.SUCCESS;
    }

    /**
     * Makes the item glow like an enchanted item.
     */
    @Override
    public boolean isFoil(ItemStack pStack) {
        return true; 
    }
}