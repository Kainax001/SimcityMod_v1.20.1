package com.kainax00.simcitymod.event;

import com.kainax00.simcitymod.SimcityMod;
import com.kainax00.simcitymod.manager.WaveManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Purpose: Handles events related to the mob wave system.
 * Specifically tracks when a wave entity dies to update the wave progress and determine completion.
 */
@Mod.EventBusSubscriber(modid = SimcityMod.MOD_ID)
public class WaveEventHandler {

    /**
     * Event Listener: Triggered when a living entity dies.
     * Checks if the entity belongs to an active wave and notifies the WaveManager.
     */
    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        // Ignore client-side events
        if (event.getEntity().level().isClientSide) return;

        // Check if the deceased entity is part of the current wave using custom tags/metadata
        if (WaveManager.isWaveMob(event.getEntity())) {
            WaveManager.onMobDeath((ServerLevel) event.getEntity().level());
        }
    }
}