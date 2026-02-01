package com.kainax00.simcitymod.registry;

import com.kainax00.simcitymod.SimcityMod;
import com.kainax00.simcitymod.entity.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Purpose: Registers all custom entities (Traders).
 * Defines the entity type, builder properties (size, category), and registry names.
 */
public class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITIES = 
        DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, SimcityMod.MOD_ID);

    // ==========================================
    // Trader Entity Registries
    // ==========================================

    public static final RegistryObject<EntityType<MineralTraderEntity>> MINERAL_TRADER = ENTITIES.register("mineral_trader",
        () -> EntityType.Builder.of(MineralTraderEntity::new, MobCategory.MISC)
            .sized(0.6f, 1.95f) // Standard Humanoid Size
            .build("mineral_trader")
    );

    public static final RegistryObject<EntityType<AgriTraderEntity>> AGRI_TRADER = ENTITIES.register("agri_trader",
        () -> EntityType.Builder.of(AgriTraderEntity::new, MobCategory.MISC)
            .sized(0.6f, 1.95f)
            .build("agri_trader")
    );

    public static final RegistryObject<EntityType<SeafoodTraderEntity>> SEAFOOD_TRADER = ENTITIES.register("seafood_trader",
        () -> EntityType.Builder.of(SeafoodTraderEntity::new, MobCategory.MISC)
            .sized(0.6f, 1.95f)
            .build("seafood_trader")
    );

    public static final RegistryObject<EntityType<ExchangeTraderEntity>> EXCHANGE_TRADER = ENTITIES.register("exchange_trader",
        () -> EntityType.Builder.of(ExchangeTraderEntity::new, MobCategory.MISC)
            .sized(0.6f, 1.95f)
            .build("exchange_trader")
    );

    public static final RegistryObject<EntityType<MiscTraderEntity>> MISC_TRADER = ENTITIES.register("misc_trader",
        () -> EntityType.Builder.of(MiscTraderEntity::new, MobCategory.MISC)
            .sized(0.6f, 1.95f)
            .build("misc_trader")
    );

    public static final RegistryObject<EntityType<ClaimTraderEntity>> CLAIM_TRADER = ENTITIES.register("claim_trader",
        () -> EntityType.Builder.of(ClaimTraderEntity::new, MobCategory.MISC)
            .sized(0.6f, 1.95f)
            .build("claim_trader")
    );

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}