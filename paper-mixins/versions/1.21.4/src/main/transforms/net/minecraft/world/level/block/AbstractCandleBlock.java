package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractCandleBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AbstractCandleBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/use hit", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(level, hit.getBlockPos(), projectile).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
