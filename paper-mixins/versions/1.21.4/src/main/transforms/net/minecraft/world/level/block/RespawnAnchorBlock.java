package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RespawnAnchorBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("RespawnAnchorBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/boolean_literal", """
                            if (serverPlayer.setRespawnPosition(level.dimension(), pos, 0.0F, false, true, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.RESPAWN_ANCHOR)) { // Paper - Add PlayerSetSpawnEvent
        """);
        source.insert("after RespawnAnchorBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/access SUCCESS_SERVER", """
                            // Paper start - Add PlayerSetSpawnEvent
                            } else {
                                return InteractionResult.FAIL;
                            }
                            // Paper end - Add PlayerSetSpawnEvent
        """);
        source.insert("head RespawnAnchorBlock/explode(BlockState, Level, BlockPos)", """
                org.bukkit.block.BlockState blockState = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos2).getState(); // CraftBukkit - capture BlockState before remove block
        """);
        source.replace("RespawnAnchorBlock/explode(BlockState, Level, BlockPos)/use center", """
                    null, level.damageSources().badRespawnPointExplosion(center, blockState), explosionDamageCalculator, center, 5.0F, true, Level.ExplosionInteraction.BLOCK // CraftBukkit - add state
        """);
    }
}
