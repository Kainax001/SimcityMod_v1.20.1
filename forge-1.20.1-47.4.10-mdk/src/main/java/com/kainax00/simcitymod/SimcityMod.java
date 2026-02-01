package com.kainax00.simcitymod;

import com.kainax00.simcitymod.client.renderer.TraderRenderer;
import com.kainax00.simcitymod.config.Config;
import com.kainax00.simcitymod.config.TradeConfig;
import com.kainax00.simcitymod.event.ClaimProtectionHandler;
import com.kainax00.simcitymod.manager.PlayerDataManager;
import com.kainax00.simcitymod.registry.ModItems;
import com.kainax00.simcitymod.registry.ModBlocks;
import com.kainax00.simcitymod.registry.ModEntities;

import com.mojang.logging.LogUtils;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack; // [추가] ItemStack import
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Purpose: The main entry point for the SimCity mod.
 * Responsible for initializing registries, event listeners, and configuration setup.
 */
@Mod(SimcityMod.MOD_ID)
public final class SimcityMod {
    public static final String MOD_ID = "simcitymod";
    public static final Logger LOGGER = LogUtils.getLogger();

    /**
     * Initializes the mod by registering event buses and loading core components.
     */
    public SimcityMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // Register Deferred Registers
        ModItems.register(modEventBus);
        ModEntities.register(modEventBus);
        ModBlocks.register(modEventBus);

        // Register Lifecycle Methods
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::clientSetup);
        modEventBus.addListener(this::addCreative);

        // Register Configuration
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        
        // Register Forge Event Bus Listeners
        MinecraftForge.EVENT_BUS.register(ClaimProtectionHandler.class);
        MinecraftForge.EVENT_BUS.register(PlayerDataManager.class);
    }

    /**
     * Performs server-side and common setup tasks, such as loading trade configurations.
     */
    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            TradeConfig.load(); 
        });
    }

    /**
     * Adds mod items to the Creative Mode tabs for easy access.
     * Updated: Wraps items in new ItemStack() to prevent "Null type safety" errors.
     */
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            // Functional Items
            event.accept(new ItemStack(ModItems.CHUNK_CLAIMER.get())); 
            event.accept(new ItemStack(ModItems.CHUNK_UNCLAIMER.get()));
            event.accept(new ItemStack(ModItems.RETURN_SCROLL.get()));
            event.accept(new ItemStack(ModItems.CHUNK_LIMIT_INCREASE_ITEM.get()));
            event.accept(new ItemStack(ModItems.END_PERMIT.get()));
            event.accept(new ItemStack(ModItems.NETHER_PERMIT.get()));
            event.accept(new ItemStack(ModItems.WILDERNESS_TELEPORTER_ITEM.get()));
            event.accept(new ItemStack(ModItems.INVENTORY_SAVE_SCROLL.get()));
            event.accept(new ItemStack(ModItems.FESTIVAL_FIREWORK.get()));
            
            // Spawn Eggs
            event.accept(new ItemStack(ModItems.MINERAL_TRADER_SPAWN_EGG.get()));
            event.accept(new ItemStack(ModItems.SEAFOOD_TRADER_SPAWN_EGG.get()));
            event.accept(new ItemStack(ModItems.AGRI_TRADER_SPAWN_EGG.get()));
            event.accept(new ItemStack(ModItems.EXCHANGE_TRADER_SPAWN_EGG.get()));
            event.accept(new ItemStack(ModItems.MISC_TRADER_SPAWN_EGG.get()));
            event.accept(new ItemStack(ModItems.CLAIM_TRADER_SPAWN_EGG.get()));
        }
    }

    /**
     * Handles client-side initialization, specifically entity rendering registration.
     */
    private void clientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            EntityRenderers.register(ModEntities.MINERAL_TRADER.get(), TraderRenderer::new);
            EntityRenderers.register(ModEntities.SEAFOOD_TRADER.get(), TraderRenderer::new);
            EntityRenderers.register(ModEntities.AGRI_TRADER.get(), TraderRenderer::new);
            EntityRenderers.register(ModEntities.EXCHANGE_TRADER.get(), TraderRenderer::new);
            EntityRenderers.register(ModEntities.MISC_TRADER.get(), TraderRenderer::new);
            EntityRenderers.register(ModEntities.CLAIM_TRADER.get(), TraderRenderer::new);
        });
    }
}