package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CampfireBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CampfireBlock/entityInside(BlockState, Level, BlockPos, Entity)/if", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.replace("CampfireBlock/entityInside(BlockState, Level, BlockPos, Entity)/use this", """
                    entity.hurt(level.damageSources().campfire().directBlock(level, pos), (float) this.fireDamage); // CraftBukkit
        """);
        source.insert("before CampfireBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/access LIT", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(level, blockPos, projectile).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
