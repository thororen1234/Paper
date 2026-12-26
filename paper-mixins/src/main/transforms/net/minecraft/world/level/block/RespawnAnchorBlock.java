package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RespawnAnchorBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("RespawnAnchorBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call setRespawnPosition", """
                            // Paper start - Add PlayerSetSpawnEvent
                            if (!serverPlayer.setRespawnPosition(newRespawnConfig, true, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.RESPAWN_ANCHOR)) {
                                return InteractionResult.FAIL;
                            }
                            // Paper end - Add PlayerSetSpawnEvent
        """);
        source.insert("before RespawnAnchorBlock/explode(BlockState, ServerLevel, BlockPos)/call removeBlock", """
                org.bukkit.block.BlockState blockState = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos).getState(); // CraftBukkit - capture BlockState before remove block
        """);
        source.replace("RespawnAnchorBlock/explode(BlockState, ServerLevel, BlockPos)/call explode", """
                level.explode(null, level.damageSources().badRespawnPointExplosion(boomPos).causingBlockSnapshot(blockState), damageCalculator, boomPos, 5.0F, true, Level.ExplosionInteraction.BLOCK); // CraftBukkit - add state
        """);
    }
}
