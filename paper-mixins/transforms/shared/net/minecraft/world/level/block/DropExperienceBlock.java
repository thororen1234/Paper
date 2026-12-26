package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DropExperienceBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("before DropExperienceBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/if", """
                    // CraftBukkit start - Delegate to getExpDrop
                }

                @Override
                public int getExpDrop(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropExperience) {
            """);
            source.replace("before DropExperienceBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/call tryDropExperience", "after DropExperienceBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/if", """
                        return this.tryDropExperience(level, pos, tool, this.xpRange);
                     }

                    return 0;
                    // CraftBukkit end
            """);
        } else {
            source.insert("before DropExperienceBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean, Entity)/if", """
                    // CraftBukkit start - Delegate to getExpDrop
                }

                @Override
                public int getExpDrop(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropExperience) {
            """);
            source.replace("DropExperienceBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean, Entity)/call tryDropExperience", """
                        return this.tryDropExperience(level, pos, tool, this.xpRange);
            """);
            source.insert("after DropExperienceBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean, Entity)/if", """

                    return 0;
                    // CraftBukkit end
            """);
        }
    }
}
