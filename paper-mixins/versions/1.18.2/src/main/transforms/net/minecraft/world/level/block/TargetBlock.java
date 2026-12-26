package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TargetBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after TargetBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/i", """
                // Paper start
            }
            private static void awardTargetHitCriteria(Projectile projectile, BlockHitResult hit, int i) {
                // Paper end
        """);
        source.insert("after TargetBlock/updateRedstoneOutput(LevelAccessor, BlockState, BlockHitResult, Entity)/j", """
                // Paper start
                if (entity instanceof Projectile) {
                    final Projectile projectile = (Projectile) entity;
                    final org.bukkit.craftbukkit.block.CraftBlock craftBlock = org.bukkit.craftbukkit.block.CraftBlock.at(world, hitResult.getBlockPos());
                    final org.bukkit.block.BlockFace blockFace = org.bukkit.craftbukkit.block.CraftBlock.notchToBlockFace(hitResult.getDirection());
                    final io.papermc.paper.event.block.TargetHitEvent targetHitEvent = new io.papermc.paper.event.block.TargetHitEvent((org.bukkit.entity.Projectile) projectile.getBukkitEntity(), craftBlock, blockFace, i);
                    if (targetHitEvent.callEvent()) {
                        i = targetHitEvent.getSignalStrength();
                        awardTargetHitCriteria(projectile, hitResult, i);
                    } else {
                        return i;
                    }
                }
                // Paper end
        """);
        source.insert("before TargetBlock/createBlockStateDefinition(StateDefinition.Builder<Block, BlockState>)", """
            // Paper start - optimize redstone (Alternate Current)
            @Override
            public boolean isSignalSourceTo(Level level, BlockPos pos, BlockState state, Direction dir) {
                return true;
            }
            // Paper end

        """);
    }
}
