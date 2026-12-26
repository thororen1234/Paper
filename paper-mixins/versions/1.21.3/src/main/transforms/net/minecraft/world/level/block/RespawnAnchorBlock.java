package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RespawnAnchorBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("RespawnAnchorBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/use org", """
                            if (entityplayer.setRespawnPosition(world.dimension(), pos, 0.0F, false, true, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.RESPAWN_ANCHOR)) { // Paper - Add PlayerSetSpawnEvent
        """);
        source.insert("after RespawnAnchorBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/access SUCCESS_SERVER", """
                            // Paper start - Add PlayerSetSpawnEvent
                            } else {
                                return InteractionResult.FAIL;
                            }
                            // Paper end - Add PlayerSetSpawnEvent
        """);
    }
}
