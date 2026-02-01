package com.kainax00.simcitymod.event;

import com.kainax00.simcitymod.data.enums.PermissionLevel;
import com.kainax00.simcitymod.data.info.PlayerInfo;
import com.kainax00.simcitymod.manager.PlayerDataManager;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Purpose: Enforces permission requirements for entering specific dimensions.
 * Players need a "Nether Permit" or "End Permit" to access those worlds.
 */
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.FORGE)
public class DimensionTransportPermissionHandler {

    @SubscribeEvent
    public static void onDimensionTravel(EntityTravelToDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer)) {
            return;
        }

        ServerPlayer player = (ServerPlayer) event.getEntity();
        ResourceKey<Level> targetDimension = event.getDimension();

        if (!hasPermission(player, targetDimension)) {
            event.setCanceled(true);
            player.sendSystemMessage(Component.translatable("simcitymod.message.no_permission"));
        }
    }

    private static boolean hasPermission(ServerPlayer player, ResourceKey<Level> targetDimension) {
        PlayerInfo info = PlayerDataManager.getPlayerData(player);

        if (info == null) return false;
        if (info.getPermissionLevel() == PermissionLevel.ADMIN) return true;

        if (targetDimension.equals(Level.NETHER)) return info.canEnterNether();
        if (targetDimension.equals(Level.END)) return info.canEnterEnd();

        return true; // Other dimensions are allowed by default
    }
}