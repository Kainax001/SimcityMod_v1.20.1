package com.kainax00.simcitymod.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Purpose: An item that prevents inventory loss upon death.
 * Functionality: Handled by InventorySaveHandler event. This class primarily handles the tooltip and visual effects.
 */
public class InventorySaveItem extends Item {
    
    public InventorySaveItem(Properties pProperties) {
        super(pProperties);
    }

    /**
     * Adds a tooltip description to the item when hovered over in the inventory.
     */
    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        super.appendHoverText(pStack, pLevel, pTooltipComponents, pIsAdvanced);
        pTooltipComponents.add(Component.translatable("item.simcitymod.inventory_save_scroll.tooltip"));
    }

    /**
     * Makes the item glow like an enchanted item to indicate its special value.
     */
    @Override
    public boolean isFoil(ItemStack pStack) {
        return true; 
    }
}