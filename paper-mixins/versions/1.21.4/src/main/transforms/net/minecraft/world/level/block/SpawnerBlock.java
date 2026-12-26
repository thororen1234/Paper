package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpawnerBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SpawnerBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/if", """
                // CraftBukkit start - Delegate to getExpDrop
            }

            @Override
            public int getExpDrop(BlockState state, ServerLevel level, BlockPos pos, ItemStack stack, boolean dropExperience) {
        """);
        source.replace("SpawnerBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/use i", """
                    // this.popExperience(level, pos, i);
                    return  i;
        """);
        source.replace("tail SpawnerBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)", "after SpawnerBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)", """
                return 0;
                // CraftBukkit end
             }
        """);
    }
}
