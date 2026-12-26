package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NyliumBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before NyliumBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlockAndUpdate", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(level, pos, Blocks.NETHERRACK.defaultBlockState()).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
