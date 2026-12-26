package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChorusFlowerBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChorusFlowerBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/call defaultBlockState", "before ChorusFlowerBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/return", """
                    if (!CraftEventFactory.callEntityChangeBlockEvent(projectile, blockposition, state.getFluidState().createLegacyBlock())) { // Paper - fix wrong block state
        """);
    }
}
