package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RespawnAnchorBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "RespawnAnchorBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/use org",
            //?} else {
            /*"after RespawnAnchorBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call equals", "before RespawnAnchorBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/plus",
            *///?}
            """
                            if (entityplayer.setRespawnPosition(world.dimension(), pos, 0.0F, false, true, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.RESPAWN_ANCHOR)) { // Paper - Add PlayerSetSpawnEvent
        """);
        source.insert(
            //? if >= 1.21.3 {
            "after RespawnAnchorBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/access SUCCESS_SERVER",
            //?} else {
            /*"after RespawnAnchorBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/access SUCCESS",
            *///?}
            """
                            // Paper start - Add PlayerSetSpawnEvent
                            } else {
                                return InteractionResult.FAIL;
                            }
                            // Paper end - Add PlayerSetSpawnEvent
        """);
    }
}
