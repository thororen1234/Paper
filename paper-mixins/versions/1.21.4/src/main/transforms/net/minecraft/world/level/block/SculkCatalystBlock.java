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
            public int getExpDrop(BlockState state, ServerLevel level, BlockPos pos, ItemStack stack, boolean dropExperience) {
        """);
        source.replace("SculkCatalystBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/use this", """
                    return this.tryDropExperience(level, pos, stack, this.xpRange);
        """);
        source.replace("tail SculkCatalystBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)", "tail SculkCatalystBlock", """

                return 0;
                // CraftBukkit end
             }
        """);
    }
}
