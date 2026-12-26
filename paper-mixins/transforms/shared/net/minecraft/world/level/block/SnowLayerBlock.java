package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SnowLayerBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SnowLayerBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call dropResources", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(level, pos, Blocks.AIR.defaultBlockState()).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
