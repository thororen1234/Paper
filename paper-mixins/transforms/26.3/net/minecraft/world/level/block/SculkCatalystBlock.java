package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SculkCatalystBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SculkCatalystBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/if", """
                // CraftBukkit start - Delegate to getExpDrop
            }

            @Override
            public int getExpDrop(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropExperience) {
        """);
        source.replace("SculkCatalystBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/call tryDropExperience", """
                    return this.tryDropExperience(level, pos, tool, this.xpRange);
        """);
        source.insert("after SculkCatalystBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/if", """

                return 0;
                // CraftBukkit end
        """);
    }
}
