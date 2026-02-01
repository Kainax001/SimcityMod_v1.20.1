package com.kainax00.simcitymod.event;

import com.kainax00.simcitymod.SimcityMod;
import com.kainax00.simcitymod.registry.ModItems; // [Added Import]

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.*;

/**
 * Purpose: Handles the "Inventory Save Scroll" mechanic.
 * If a player dies with the scroll in their inventory, their items and XP are saved 
 * and restored immediately upon respawn.
 */
@Mod.EventBusSubscriber(modid = SimcityMod.MOD_ID)
public class InventorySaveHandler {

    private static final Map<UUID, PlayerBackupData> savedData = new HashMap<>();

    private static class PlayerBackupData {
        final List<ItemStack> mainItems;
        final List<ItemStack> armorItems;
        final List<ItemStack> offhandItems;
        
        final int xpLevel;
        final float xpProgress;
        final int totalXp;

        PlayerBackupData(Inventory inv, Player player) {
            this.mainItems = copyList(inv.items);
            this.armorItems = copyList(inv.armor);
            this.offhandItems = copyList(inv.offhand);
            
            this.xpLevel = player.experienceLevel;
            this.xpProgress = player.experienceProgress;
            this.totalXp = player.totalExperience;
        }

        private List<ItemStack> copyList(List<ItemStack> source) {
            List<ItemStack> copy = new ArrayList<>();
            for (ItemStack stack : source) {
                copy.add(stack.copy());
            }
            return copy;
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        // [Fix] Implemented check logic directly
        if (consumeScroll(player)) {
            savedData.put(player.getUUID(), new PlayerBackupData(player.getInventory(), player));
            player.getInventory().clearContent();
            
            // [Fix] Explicit cast
            player.sendSystemMessage((Component) Component.translatable("simcitymod.message.inventory_saved"));
        }
    }

    /**
     * Helper method to find and remove the scroll.
     */
    private static boolean consumeScroll(ServerPlayer player) {
        // Check main inventory
        for (int i = 0; i < player.getInventory().items.size(); i++) {
            ItemStack stack = player.getInventory().items.get(i);
            if (stack.getItem() == ModItems.INVENTORY_SAVE_SCROLL.get()) {
                stack.shrink(1);
                return true;
            }
        }
        // Check offhand
        for (int i = 0; i < player.getInventory().offhand.size(); i++) {
            ItemStack stack = player.getInventory().offhand.get(i);
            if (stack.getItem() == ModItems.INVENTORY_SAVE_SCROLL.get()) {
                stack.shrink(1);
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer newPlayer)) return;

        UUID uuid = newPlayer.getUUID();

        if (savedData.containsKey(uuid)) {
            PlayerBackupData data = savedData.remove(uuid);
            Inventory newInv = newPlayer.getInventory();
            
            // Restore Armor
            for (int i = 0; i < data.armorItems.size(); i++) {
                if (i < newInv.armor.size()) newInv.armor.set(i, data.armorItems.get(i));
            }

            // Restore Offhand
            for (int i = 0; i < data.offhandItems.size(); i++) {
                if (i < newInv.offhand.size()) newInv.offhand.set(i, data.offhandItems.get(i));
            }

            // Restore Main Items
            for (int i = 0; i < data.mainItems.size(); i++) {
                ItemStack stack = data.mainItems.get(i);
                if (!stack.isEmpty()) {
                    if (i < newInv.items.size()) newInv.items.set(i, stack);
                    else newInv.add(stack);
                }
            }

            // Restore XP
            newPlayer.experienceLevel = data.xpLevel;
            newPlayer.experienceProgress = data.xpProgress;
            newPlayer.totalExperience = data.totalXp;

            newPlayer.sendSystemMessage((Component) Component.translatable("simcitymod.message.inventory_restored"));
        }
    }
}