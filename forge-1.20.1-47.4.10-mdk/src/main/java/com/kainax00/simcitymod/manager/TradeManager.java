package com.kainax00.simcitymod.manager;

import com.kainax00.simcitymod.config.TradeConfig;
import com.kainax00.simcitymod.config.TradeConfig.TradeRecipe;
import com.kainax00.simcitymod.util.IdentifierUtil;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Purpose: Manages the trading logic for custom traders.
 * Matches the player's held item against the configured trade recipes 
 * for a specific trader type (e.g., Mineral, Seafood, Agri).
 */
public class TradeManager {

    /**
     * Finds a matching trade recipe from the specified trader's list.
     * * @param heldItem   The item currently held by the player.
     * @param traderType The type of trader (e.g., "mineral", "seafood", "default").
     * @return The matching TradeRecipe, or null if no match is found.
     */
    public static TradeRecipe getMatchingTrade(ItemStack heldItem, String traderType) {
        if (heldItem.isEmpty()) return null;

        // Iterate through the trade list specific to the requested trader type
        for (TradeRecipe recipe : TradeConfig.getTrades(traderType)) {
            // Parse the input item string (e.g., "minecraft:diamond")
            ResourceLocation id = IdentifierUtil.parse(recipe.inputItem);
            
            Item requiredItem = ForgeRegistries.ITEMS.getValue(id);
            
            // Check if the item matches and the stack size is sufficient
            if (requiredItem != null && heldItem.getItem() == requiredItem && heldItem.getCount() >= recipe.inputCount) {
                return recipe;
            }
        }
        return null;
    }

    /**
     * Overload for backward compatibility.
     * If no trader type is specified, it defaults to the "default" list.
     */
    public static TradeRecipe getMatchingTrade(ItemStack heldItem) {
        return getMatchingTrade(heldItem, "default");
    }
    
    /**
     * Generates the result ItemStack for a given trade recipe.
     * * @param recipe The trade recipe to process.
     * @return The resulting ItemStack, or ItemStack.EMPTY if the item is invalid.
     */
    public static ItemStack getResultItem(TradeRecipe recipe) {
        if (recipe == null) return ItemStack.EMPTY;

        ResourceLocation id = IdentifierUtil.parse(recipe.outputItem);
        Item outputItem = ForgeRegistries.ITEMS.getValue(id);

        if (outputItem != null) {
            return new ItemStack(outputItem, recipe.outputCount);
        }
        return ItemStack.EMPTY;
    }
}