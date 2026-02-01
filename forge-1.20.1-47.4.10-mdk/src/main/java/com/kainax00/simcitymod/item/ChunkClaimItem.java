package com.kainax00.simcitymod.item;

import com.kainax00.simcitymod.manager.ChunkManager;
import com.kainax00.simcitymod.manager.PlayerDataManager;
import com.kainax00.simcitymod.data.enums.ChunkType;
import com.kainax00.simcitymod.data.info.PlayerInfo;
import com.kainax00.simcitymod.data.info.ChunkInfo;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.UUID;

/**
 * Purpose: Allows players to claim a chunk of land (Residential Zone).
 * Usage: Right-click on a block within the target chunk.
 * Cost: Requires Emerald Blocks. The cost increases based on the number of chunks already owned.
 */
public class ChunkClaimItem extends Item {
    
    private static final int INITIAL_BLOCK_COST = 2; 

    public ChunkClaimItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public InteractionResult useOn(UseOnContext pContext) {
        Level level = pContext.getLevel();
        Player player = pContext.getPlayer();

        if (!level.isClientSide() && player != null) {
            ServerLevel serverLevel = (ServerLevel) level;
            ChunkPos chunkPos = new ChunkPos(pContext.getClickedPos());
            
            // 1. Validate Dimension (Overworld only)
            if (level.dimension() != Level.OVERWORLD) {
                player.displayClientMessage(Component.translatable("message.simcitymod.claim_overworld_only"), false);
                return InteractionResult.FAIL;
            }

            // 2. Check Chunk Status
            ChunkType type = ChunkManager.getChunkType(serverLevel, chunkPos);
            UUID currentOwner = ChunkManager.getOwner(serverLevel, chunkPos);

            // Cannot claim Protected zones
            if (type == ChunkType.PROTECTED) {
                player.displayClientMessage(Component.translatable("message.simcitymod.chunk_protected"), false);
                return InteractionResult.FAIL;
            }

            // Cannot claim already owned chunks
            if (type == ChunkType.RESIDENTIAL && currentOwner != null) {
                // [Fix] Retrieve ChunkInfo first, then get the name to avoid undefined method error
                ChunkInfo info = ChunkManager.getChunkInfo(serverLevel, chunkPos);
                String ownerName = (info != null && info.getOwnerName() != null) ? info.getOwnerName() : "Unknown";
                
                player.displayClientMessage(Component.translatable("message.simcitymod.chunk_already_claimed", ownerName), false);
                return InteractionResult.FAIL;
            }

            // 3. Check Player Limit
            PlayerInfo playerInfo = PlayerDataManager.getPlayerData(player);
            if (playerInfo.getClaimedCount() >= playerInfo.getMaxLimit()) {
                player.displayClientMessage(
                    Component.translatable("message.simcitymod.claim_limit_reached", playerInfo.getMaxLimit()), 
                    false
                );
                return InteractionResult.FAIL;
            }

            // 4. Calculate Cost
            // Cost starts at 2, increases by 1 for every 5 chunks owned
            int cost = INITIAL_BLOCK_COST + (playerInfo.getClaimedCount() / 5);

            // 5. Check Payment
            if (countEmeraldBlocks(player) < cost && !player.getAbilities().instabuild) {
                player.displayClientMessage(Component.translatable("message.simcitymod.not_enough_emeralds", cost), false);
                return InteractionResult.FAIL;
            }

            // 6. Process Claim
            if (!player.getAbilities().instabuild) {
                removeEmeraldBlocks(player, cost);
            }

            // Update Chunk Data
            ChunkInfo info = new ChunkInfo(
                level.dimension().location().toString(),
                chunkPos.toLong(),
                ChunkType.RESIDENTIAL,
                player.getUUID(),
                player.getName().getString()
            );
            ChunkManager.setChunkData(serverLevel, chunkPos, info);

            // Update Player Data
            playerInfo.getClaimedChunks().add(chunkPos.toLong());
            playerInfo.setClaimedCount(playerInfo.getClaimedCount() + 1);
            PlayerDataManager.saveAll(serverLevel.getServer());

            // 7. Success Message
            player.displayClientMessage(
                Component.translatable("message.simcitymod.claim_success", chunkPos.toString(), cost), 
                true
            );
            
            // Consume the claim ticket itself
            pContext.getItemInHand().shrink(1);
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

    // ==========================================
    // Helper Methods
    // ==========================================

    /**
     * Counts the total number of Emerald Blocks in the player's inventory.
     */
    private int countEmeraldBlocks(Player player) {
        int count = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.getItem() == Items.EMERALD_BLOCK) {
                count += stack.getCount();
            }
        }
        return count;
    }

    /**
     * Removes a specified amount of Emerald Blocks from the player's inventory.
     */
    private void removeEmeraldBlocks(Player player, int amountToRemove) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (amountToRemove <= 0) break;
            
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.getItem() == Items.EMERALD_BLOCK) {
                int shrinkAmount = Math.min(stack.getCount(), amountToRemove);
                stack.shrink(shrinkAmount);
                amountToRemove -= shrinkAmount;
            }
        }
    }
}