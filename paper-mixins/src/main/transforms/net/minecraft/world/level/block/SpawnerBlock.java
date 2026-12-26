package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpawnerBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("before SpawnerBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/if", """
                    // CraftBukkit start - Delegate to getExpDrop
                }

                @Override
                public int getExpDrop(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack tool, final boolean dropExperience) {
            """);
            source.replace("SpawnerBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/call popExperience", """
                        // this.popExperience(level, pos, magicCount);
                        return magicCount;
            """);
            source.insert("after SpawnerBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/if", """
                    return 0;
                    // CraftBukkit end
            """);
        } else {
            source.insert("before SpawnerBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean, Entity)/if", """
                    // CraftBukkit start - Delegate to getExpDrop
                }

                @Override
                public int getExpDrop(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack tool, final boolean dropExperience) {
            """);
            source.replace("SpawnerBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean, Entity)/call popExperience", """
                        // this.popExperience(level, pos, magicCount);
                        return magicCount;
            """);
            source.insert("after SpawnerBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean, Entity)/if", """
                    return 0;
                    // CraftBukkit end
            """);
        }
    }
}
