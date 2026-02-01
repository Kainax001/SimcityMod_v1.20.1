package com.kainax00.simcitymod.item;

import com.kainax00.simcitymod.data.info.PlayerInfo;
import com.kainax00.simcitymod.manager.PlayerDataManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Purpose: Grants permission to enter restricted dimensions (Nether or End).
 * Usage: Right-click to consume the permit and unlock access.
 */
public class DimensionPermitItem extends Item {

    private final String dimensionType;

    /**
     * @param dimensionType "nether" or "end"
     */
    public DimensionPermitItem(Properties pProperties, String dimensionType) {
        super(pProperties);
        this.dimensionType = dimensionType;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) {
        ItemStack itemStack = pPlayer.getItemInHand(pUsedHand);

        if (!pLevel.isClientSide()) {
            if (pPlayer instanceof ServerPlayer serverPlayer) {
                
                PlayerInfo data = PlayerDataManager.getPlayerData(serverPlayer);
                if (data == null) {
                    return InteractionResultHolder.fail(itemStack);
                }

                // Check if already unlocked
                boolean hasPermission = dimensionType.equals("nether") ? data.canEnterNether() : data.canEnterEnd();

                if (hasPermission) {
                    pPlayer.displayClientMessage(
                        Component.translatable("item.simcitymod.permit.already_has"), 
                        false
                    );
                    return InteractionResultHolder.fail(itemStack);
                }

                // Unlock Permission
                if (dimensionType.equals("nether")) {
                    data.setCanEnterNether(true);
                } else {
                    data.setCanEnterEnd(true);
                }

                // Save Data
                PlayerDataManager.saveAll(serverPlayer.getServer());

                // Consume Item
                if (!pPlayer.getAbilities().instabuild) {
                    itemStack.shrink(1);
                }

                // Play Sound
                pLevel.playSound(null, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(), 
                        SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5f, 1.0f);

                // Success Message
                String msgKey = dimensionType.equals("nether") 
                        ? "item.simcitymod.permit.nether_success" 
                        : "item.simcitymod.permit.end_success";

                pPlayer.displayClientMessage(Component.translatable(msgKey), false);

                return InteractionResultHolder.success(itemStack);
            }
        }

        return InteractionResultHolder.consume(itemStack);
    }

    /**
     * Makes the item glow like an enchanted item to indicate its value.
     */
    @Override
    public boolean isFoil(ItemStack pStack) {
        return true; 
    }
}