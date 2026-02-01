package com.kainax00.simcitymod.registry;

import com.kainax00.simcitymod.SimcityMod;
import com.kainax00.simcitymod.block.WildernessTeleportBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Purpose: Registers all custom blocks in the mod.
 * Uses DeferredRegister to ensure blocks are registered at the correct time.
 */
public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, SimcityMod.MOD_ID);

    // Register the Wilderness Teleporter Block
    public static final RegistryObject<Block> WILDERNESS_TELEPORTER = BLOCKS.register("wilderness_teleporter",
            () -> new WildernessTeleportBlock(
                BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(3.0f, 6.0f) // Hardness, Blast Resistance
                .requiresCorrectToolForDrops()
            )
    );

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}