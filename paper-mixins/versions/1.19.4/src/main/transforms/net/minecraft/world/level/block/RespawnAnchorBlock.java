package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RespawnAnchorBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after RespawnAnchorBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call equals", "before RespawnAnchorBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/plus", """
                            if (entityplayer.setRespawnPosition(world.dimension(), pos, 0.0F, false, true, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.RESPAWN_ANCHOR)) { // Paper - PlayerSetSpawnEvent
        """);
        source.insert("after RespawnAnchorBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/access SUCCESS", """
                            // Paper start - handle failed set spawn
                            } else {
                                return InteractionResult.FAIL;
                            }
                            // Paper end
        """);
        source.insert("head RespawnAnchorBlock/explode(BlockState, Level, BlockPos)", """
                final org.bukkit.block.BlockState explodedBlockState = org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(explodedPos, state, null); // Paper - exploded block state
        """);
        source.replace("before RespawnAnchorBlock/explode(BlockState, Level, BlockPos)/type_cast", "tail RespawnAnchorBlock/explode(BlockState, Level, BlockPos)", """
                world.explode((Entity) null, world.damageSources().badRespawnPointExplosion(vec3d, explodedBlockState), explosiondamagecalculator, vec3d, 5.0F, true, Level.ExplosionInteraction.BLOCK); // Paper
        """);
    }
}
