package com.kainax00.simcitymod.event;

import com.kainax00.simcitymod.SimcityMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Purpose: Intercepts vanilla dimension travel events.
 * Used to redirect players to custom mod dimensions (e.g., Custom Nether) instead of vanilla ones.
 */
@Mod.EventBusSubscriber(modid = SimcityMod.MOD_ID)
public class DimensionHandler {

    @SubscribeEvent
    public static void onTravelToDimension(EntityTravelToDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        String targetDim = event.getDimension().location().toString();

        // If trying to enter the vanilla Nether
        if (targetDim.equals("minecraft:the_nether")) {
            
            // Logic to check if the player should be redirected to a custom Nether instance would go here.
            // Currently serves as a hook for dimension routing logic.
            // TeleportManager.teleportToNether(player); 
        }
    }
}