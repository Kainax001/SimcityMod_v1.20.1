package com.kainax00.simcitymod.item;

import com.kainax00.simcitymod.manager.TeleportManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Purpose: Teleports the player to the 'Home' spawn point defined in ServerSpawnData.
 * Usage: Right-click to consume and teleport instantly.
 * Note: Has a short cooldown to prevent accidental double usage.
 */
public class ReturnScrollItem extends Item {

    public ReturnScrollItem(Item.Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);

        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            
            // Attempt to teleport the player
            boolean success = TeleportManager.teleportToHome(serverPlayer);

            if (success) {
                // Apply cooldown (20 ticks = 1 second)
                player.getCooldowns().addCooldown(this, 20); 

                // Consume item if not in Creative mode
                if (!player.getAbilities().instabuild) {
                    itemStack.shrink(1);
                }
                return InteractionResultHolder.consume(itemStack);
            }
        }

        return InteractionResultHolder.pass(itemStack);
    }

    /**
     * Makes the item glow like an enchanted item.
     */
    @Override
    public boolean isFoil(ItemStack pStack) {
        return true; 
    }
}