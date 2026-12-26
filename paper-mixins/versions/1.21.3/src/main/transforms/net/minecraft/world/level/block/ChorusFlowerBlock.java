package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChorusFlowerBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ChorusFlowerBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/access AIR", """
                        if (!CraftEventFactory.callEntityChangeBlockEvent(projectile, blockposition, state.getFluidState().createLegacyBlock())) { // Paper - fix wrong block state
        """);
    }
}
