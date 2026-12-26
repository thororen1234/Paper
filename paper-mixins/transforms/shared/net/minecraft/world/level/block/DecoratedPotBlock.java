package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DecoratedPotBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DecoratedPotBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/call setBlock", """
                    // CraftBukkit start - call EntityChangeBlockEvent
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(projectile, pos, this.getFluidState(state).createLegacyBlock())) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
