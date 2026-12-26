package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RespawnAnchorBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after RespawnAnchorBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call equals", "before RespawnAnchorBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/plus", """
                            if (serverPlayer.setRespawnPosition(world.dimension(), pos, 0.0F, false, true, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.RESPAWN_ANCHOR)) { // Paper - PlayerSetSpawnEvent
        """);
        source.insert("after RespawnAnchorBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/access SUCCESS", """
                            // Paper start - handle failed set spawn
                            } else {
                                return InteractionResult.FAIL;
                            }
                            // Paper end
        """);
    }
}
