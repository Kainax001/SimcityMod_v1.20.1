package com.kainax00.simcitymod.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.Random;

/**
 * Purpose: A fun item that launches randomized fireworks when used.
 * Usage: Right-click to launch. Has a short cooldown (0.5s) to allow rapid usage during festivals.
 */
public class FestivalFireworkItem extends Item {

    private static final Random RANDOM = new Random();

    public FestivalFireworkItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) {
        ItemStack itemStack = pPlayer.getItemInHand(pUsedHand);

        if (!pLevel.isClientSide) {
            // Spawn firework at player location (slightly above head)
            spawnRandomFirework(pLevel, pPlayer.getX(), pPlayer.getY() + 1.5, pPlayer.getZ());
            
            // Set cooldown (10 ticks = 0.5 seconds)
            pPlayer.getCooldowns().addCooldown(this, 10);

            if (!pPlayer.getAbilities().instabuild) {
                 itemStack.shrink(1);
            }
        }

        return InteractionResultHolder.success(itemStack);
    }

    /**
     * Helper Method: Creates and spawns a firework rocket with random effects.
     * Generates random colors, types (Ball, Star, Creeper, etc.), and flight durations.
     */
    public static void spawnRandomFirework(Level level, double x, double y, double z) {
        ItemStack rocketStack = new ItemStack(Items.FIREWORK_ROCKET);
        CompoundTag tag = rocketStack.getOrCreateTagElement("Fireworks");

        ListTag explosions = new ListTag();
        
        // Randomize 1 to 3 effects per rocket
        int effectCount = 1 + RANDOM.nextInt(3);
        
        for(int i=0; i < effectCount; i++) {
            CompoundTag explosion = new CompoundTag();
            explosion.putBoolean("Flicker", true); // Twinkle effect
            explosion.putBoolean("Trail", RANDOM.nextBoolean()); // Trail effect
            
            // Random Colors (RGB)
            int[] colors = new int[2 + RANDOM.nextInt(3)];
            for(int c=0; c<colors.length; c++) colors[c] = RANDOM.nextInt(0xFFFFFF);
            explosion.putIntArray("Colors", colors);
            
            // Random Type (0=Small Ball, 1=Large Ball, 2=Star, 3=Creeper, 4=Burst)
            explosion.putByte("Type", (byte) RANDOM.nextInt(5));
            
            explosions.add(explosion);
        }

        tag.put("Explosions", explosions);
        tag.putByte("Flight", (byte) (1 + RANDOM.nextInt(2))); // Flight duration 1-2

        // Spawn Entity
        FireworkRocketEntity rocket = new FireworkRocketEntity(level, x, y, z, rocketStack);
        level.addFreshEntity(rocket);
    }

    /**
     * Makes the item glow like an enchanted item.
     */
    @Override
    public boolean isFoil(ItemStack pStack) {
        return true; 
    }
}