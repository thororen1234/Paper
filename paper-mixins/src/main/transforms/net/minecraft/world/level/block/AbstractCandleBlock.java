package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractCandleBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AbstractCandleBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/call setLit", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(level, blockHit.getBlockPos(), projectile).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
