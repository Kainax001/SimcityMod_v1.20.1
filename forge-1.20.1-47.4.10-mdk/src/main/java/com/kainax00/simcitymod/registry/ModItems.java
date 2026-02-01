package com.kainax00.simcitymod.registry;

import com.kainax00.simcitymod.SimcityMod;
import com.kainax00.simcitymod.item.*;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Purpose: Registers all custom items and spawn eggs.
 */
public class ModItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, SimcityMod.MOD_ID);

    // ==========================================
    // Functional Items
    // ==========================================

    public static final RegistryObject<Item> CHUNK_CLAIMER = ITEMS.register("chunk_claimer", 
            () -> new ChunkClaimItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> CHUNK_UNCLAIMER = ITEMS.register("chunk_unclaimer", 
            () -> new ChunkUnclaimItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> CHUNK_LIMIT_INCREASE_ITEM = ITEMS.register("chunk_limit_increaser", 
            () -> new ChunkLimitIncreaseItem(new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> NETHER_PERMIT = ITEMS.register("dimension_permit_nether",
            () -> new DimensionPermitItem(new Item.Properties().stacksTo(1), "nether"));

    public static final RegistryObject<Item> END_PERMIT = ITEMS.register("dimension_permit_end",
            () -> new DimensionPermitItem(new Item.Properties().stacksTo(1), "end"));
            
    public static final RegistryObject<Item> RETURN_SCROLL = ITEMS.register("return_scroll",
            () -> new ReturnScrollItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> INVENTORY_SAVE_SCROLL = ITEMS.register("inventory_save_scroll",
            () -> new InventorySaveItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> FESTIVAL_FIREWORK = ITEMS.register("festival_firework",
            () -> new FestivalFireworkItem(new Item.Properties().stacksTo(64)));

    // ==========================================
    // Block Items
    // ==========================================
    
    public static final RegistryObject<Item> WILDERNESS_TELEPORTER_ITEM = ITEMS.register("wilderness_teleporter",
            () -> new BlockItem(ModBlocks.WILDERNESS_TELEPORTER.get(), new Item.Properties()));

    // ==========================================
    // Spawn Eggs
    // ==========================================

    public static final RegistryObject<Item> MINERAL_TRADER_SPAWN_EGG = ITEMS.register("mineral_trader_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.MINERAL_TRADER, 0x5D5D5D, 0xFFD700, new Item.Properties())); 
            
    public static final RegistryObject<Item> SEAFOOD_TRADER_SPAWN_EGG = ITEMS.register("seafood_trader_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.SEAFOOD_TRADER, 0x0000FF, 0xFFFFFF, new Item.Properties())); 
            
    public static final RegistryObject<Item> AGRI_TRADER_SPAWN_EGG = ITEMS.register("agri_trader_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.AGRI_TRADER, 0x00FF00, 0x8B4513, new Item.Properties())); 
            
    public static final RegistryObject<Item> EXCHANGE_TRADER_SPAWN_EGG = ITEMS.register("exchange_trader_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.EXCHANGE_TRADER, 0x800080, 0xFFD700, new Item.Properties())); 
            
    public static final RegistryObject<Item> MISC_TRADER_SPAWN_EGG = ITEMS.register("misc_trader_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.MISC_TRADER, 0xFF0000, 0x000000, new Item.Properties())); 

    public static final RegistryObject<Item> CLAIM_TRADER_SPAWN_EGG = ITEMS.register("claim_trader_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CLAIM_TRADER, 0xADD8E6, 0xFFA500, new Item.Properties())); 

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}