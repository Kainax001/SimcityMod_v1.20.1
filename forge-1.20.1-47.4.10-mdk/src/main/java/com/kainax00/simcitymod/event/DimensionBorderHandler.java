package com.kainax00.simcitymod.event;

import com.kainax00.simcitymod.SimcityMod;
import com.kainax00.simcitymod.config.Config;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Purpose: Automatically configures the World Border size when a level loads.
 * Different dimensions (Wild, Nether, End) have different border limits defined in the Config.
 * This ensures that each dimension adheres to the server's boundary rules.
 */
@Mod.EventBusSubscriber(modid = SimcityMod.MOD_ID)
public class DimensionBorderHandler {

    /**
     * Event listener triggered when a world level is loaded.
     * Checks the dimension type and applies the corresponding border size from the configuration.
     */
    @SubscribeEvent
    public static void onLevelLoad(LevelEvent.Load event) {
        // We only interact with ServerLevels where the WorldBorder logic resides.
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        ResourceLocation dimensionId = level.dimension().location();
        String namespace = dimensionId.getNamespace();
        String path = dimensionId.getPath();

        double size = -1.0;

        // 1. Check for Custom Wild Dimension
        if (namespace.equals("simcitymod") && path.startsWith("wild_dimension")) {
            size = Config.WILD_BORDER_SIZE.get();
        } 
        // 2. Overworld (Residential Zone)
        else if (level.dimension() == Level.OVERWORLD) {
            size = Config.RESIDENTIAL_BORDER_SIZE.get();
        }
        // 3. Nether
        else if (level.dimension() == Level.NETHER) {
            size = Config.NETHER_BORDER_SIZE.get();
        }
        // 4. The End
        else if (level.dimension() == Level.END) {
            size = Config.END_BORDER_SIZE.get();
        }

        // Apply border settings if a valid size was found
        if (size > 0) {
            SimcityMod.LOGGER.info("Updating Border Config for {} (Size: {})", path, size);
            
            WorldBorder border = level.getWorldBorder();
            border.setSize(size);
            border.setDamagePerBlock(Config.BORDER_DAMAGE.get());
            border.setWarningBlocks(Config.BORDER_WARNING.get());
        }
    }
}