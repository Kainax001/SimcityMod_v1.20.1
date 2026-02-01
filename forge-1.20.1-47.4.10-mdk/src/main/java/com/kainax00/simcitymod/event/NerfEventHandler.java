package com.kainax00.simcitymod.event;

import com.kainax00.simcitymod.SimcityMod;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;

/**
 * Purpose: Enforces game balance by restricting over-powered enchantments.
 * To prevent excessive resource gathering (inflation) in the server economy,
 * this handler strictly limits Fortune and Looting enchantments to Level 1.
 */
@Mod.EventBusSubscriber(modid = SimcityMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class NerfEventHandler {

    /**
     * Balance Logic 1: Fortune Restriction
     * If a player mines a block with Fortune Level > 1, 
     * the enchantment is immediately and permanently downgraded to Level 1.
     */
    @SubscribeEvent
    public static void onBreakBlock(BlockEvent.BreakEvent event) {
        // Ignore client-side events
        if (event.getLevel().isClientSide()) return;

        Player player = event.getPlayer();
        ItemStack heldItem = player.getMainHandItem();

        // Check current Fortune level
        int currentFortune = heldItem.getEnchantmentLevel(Enchantments.BLOCK_FORTUNE);

        // If Fortune is greater than 1, downgrade it
        if (currentFortune > 1) {
            Map<Enchantment, Integer> enchants = EnchantmentHelper.getEnchantments(heldItem);
            
            // Set Fortune to 1
            enchants.put(Enchantments.BLOCK_FORTUNE, 1);
            
            // Apply changes permanently to the item
            EnchantmentHelper.setEnchantments(enchants, heldItem);
        }
    }

    /**
     * Balance Logic 2: Looting Restriction
     * If a player kills a mob with Looting Level > 1,
     * the enchantment is immediately and permanently downgraded to Level 1.
     */
    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        // Check if the killer is a player
        if (event.getSource().getEntity() instanceof Player player) {
            ItemStack heldItem = player.getMainHandItem();

            // Check current Looting level
            int currentLooting = heldItem.getEnchantmentLevel(Enchantments.MOB_LOOTING);

            // If Looting is greater than 1, downgrade it
            if (currentLooting > 1) {
                Map<Enchantment, Integer> enchants = EnchantmentHelper.getEnchantments(heldItem);
                
                // Set Looting to 1
                enchants.put(Enchantments.MOB_LOOTING, 1);
                
                // Apply changes permanently to the item
                EnchantmentHelper.setEnchantments(enchants, heldItem);
            }
        }
    }
}