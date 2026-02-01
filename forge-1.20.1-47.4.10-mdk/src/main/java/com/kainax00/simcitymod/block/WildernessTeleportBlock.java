package com.kainax00.simcitymod.block;

import com.kainax00.simcitymod.manager.TeleportManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class WildernessTeleportBlock extends Block {

    public WildernessTeleportBlock(Properties properties) {
        super(properties);
    }

    @Override
    // [중요] use 메서드의 Deprecated 경고와 Null 검사 경고를 무시합니다.
    @SuppressWarnings({"null"}) 
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!level.isClientSide() && hand == InteractionHand.MAIN_HAND) {
            if (player instanceof ServerPlayer serverPlayer) {
                TeleportManager.teleportToWild(serverPlayer);
            }
        }
        return InteractionResult.SUCCESS;
    }
}