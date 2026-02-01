package com.kainax00.simcitymod.item;

import com.kainax00.simcitymod.manager.PlayerDataManager;
import com.kainax00.simcitymod.data.info.PlayerInfo;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Purpose: Increases the player's maximum chunk claim limit permanently.
 * Usage: Right-click to consume the item and pay the Emerald Block cost.
 * Restrictions: Hard capped at 9 chunks max.
 */
public class ChunkLimitIncreaseItem extends Item {

    private static final int INITIAL_BLOCK_COST = 4;
    private static final int HARD_CAP_LIMIT = 9;

    public ChunkLimitIncreaseItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) {
        ItemStack itemStack = pPlayer.getItemInHand(pUsedHand);

        if (!pLevel.isClientSide()) {
            PlayerInfo data = PlayerDataManager.getPlayerData(pPlayer);
            
            if (data == null) {
                return InteractionResultHolder.fail(itemStack);
            }

            // 1. Check Hard Cap
            if (data.getMaxLimit() >= HARD_CAP_LIMIT) {
                pPlayer.displayClientMessage(Component.translatable("message.simcitymod.limit_increase_maxed"), true);
                return InteractionResultHolder.fail(itemStack);
            }

            // 2. Check Cost
            int cost = INITIAL_BLOCK_COST;
            if (countEmeraldBlocks(pPlayer) < cost && !pPlayer.getAbilities().instabuild) {
                pPlayer.displayClientMessage(Component.translatable("message.simcitymod.not_enough_emeralds", cost), true);
                return InteractionResultHolder.fail(itemStack);
            }

            // 3. Process Transaction
            if (!pPlayer.getAbilities().instabuild) {
                removeEmeraldBlocks(pPlayer, cost);
                itemStack.shrink(1);
            }

            // 4. Apply Upgrade
            data.setBonusLimit(data.getBonusLimit() + 1);
            PlayerDataManager.saveAll(pLevel.getServer());

            // 5. Success Message
            pPlayer.displayClientMessage(
                Component.translatable("message.simcitymod.limit_increase_success", data.getMaxLimit()),
                true
            );
        }

        return InteractionResultHolder.consume(itemStack);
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