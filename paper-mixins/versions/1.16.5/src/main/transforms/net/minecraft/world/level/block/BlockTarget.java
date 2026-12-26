package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockTarget implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use java", """
        import io.papermc.paper.event.block.TargetHitEvent; // Paper - Need to import because 'io' class exists in nms
        """);
        source.insert("after BlockTarget/a(World, IBlockData, MovingObjectPositionBlock, IProjectile)/i", """
                // Paper start
            }
            private static void awardTargetHitCriteria(IProjectile iprojectile, MovingObjectPositionBlock movingobjectpositionblock, int i) {
                // Paper end
        """);
        source.insert("before BlockTarget/a(GeneratorAccess, IBlockData, MovingObjectPositionBlock, Entity)/if", """
                // Paper start
                if (entity instanceof IProjectile) {
                    final IProjectile projectile = (IProjectile) entity;
                    final org.bukkit.craftbukkit.block.CraftBlock craftBlock = org.bukkit.craftbukkit.block.CraftBlock.at(generatoraccess, movingobjectpositionblock.getBlockPosition());
                    final org.bukkit.block.BlockFace blockFace = org.bukkit.craftbukkit.block.CraftBlock.notchToBlockFace(movingobjectpositionblock.getDirection());
                    final TargetHitEvent targetHitEvent = new TargetHitEvent((org.bukkit.entity.Projectile) projectile.getBukkitEntity(), craftBlock, blockFace, i);
                    if (targetHitEvent.callEvent()) {
                        i = targetHitEvent.getSignalStrength();
                        awardTargetHitCriteria(projectile, movingobjectpositionblock, i);
                    } else {
                        return i;
                    }
                }
                // Paper end
        """);
    }
}
