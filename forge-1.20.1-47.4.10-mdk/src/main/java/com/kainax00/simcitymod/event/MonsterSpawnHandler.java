package com.kainax00.simcitymod.event;

import com.kainax00.simcitymod.SimcityMod;
import com.kainax00.simcitymod.data.enums.ChunkType;
import com.kainax00.simcitymod.manager.ChunkManager;

import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Purpose: Controls mob spawning mechanics based on chunk types.
 * Prevents hostile mobs from spawning in Residential or Protected zones to ensure player safety.
 */
@Mod.EventBusSubscriber(modid = SimcityMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class MonsterSpawnHandler {

    /**
     * Event Listener: Triggered during the finalization of a mob spawn.
     * Checks if the mob is an enemy and if the location is a protected zone.
     */
    @SubscribeEvent
    public static void onCheckSpawn(MobSpawnEvent.FinalizeSpawn event) {
        // 1. Ignore client-side execution
        if (event.getLevel().isClientSide()) {
            return;
        }

        // 2. Only filter hostile enemies (Monsters)
        // Peaceful animals and ambient creatures are allowed.
        if (!(event.getEntity() instanceof Enemy)) {
            return;
        }

        // 3. Ensure we have a valid Level object to access chunk data
        LevelAccessor levelAccessor = event.getLevel();
        if (!(levelAccessor instanceof Level)) return;
        Level level = (Level) levelAccessor;

        // 4. Calculate Chunk Coordinates from Entity Position
        int chunkX = (int) event.getX() >> 4;
        int chunkZ = (int) event.getZ() >> 4;
        ChunkPos currentPos = new ChunkPos(chunkX, chunkZ);

        // 5. Retrieve Chunk Type
        ChunkType type = ChunkManager.getChunkType(level, currentPos);

        // 6. Deny spawn if the chunk is Residential or Protected
        if (type == ChunkType.RESIDENTIAL || type == ChunkType.PROTECTED) {
            event.setSpawnCancelled(true);
            event.setResult(Event.Result.DENY);
        }
    }
}