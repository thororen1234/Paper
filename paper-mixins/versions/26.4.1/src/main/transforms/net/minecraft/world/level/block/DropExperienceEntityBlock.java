package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DropExperienceEntityBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DropExperienceEntityBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean, Entity)/if", """
                // Paper start - delegate exp drop
            }

            @Override
            public int getExpDrop(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack tool, final boolean dropExperience) {
                // Paper end - delegate exp drop
        """);
        source.replace("DropExperienceEntityBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean, Entity)/call tryDropExperience", """
                    return this.tryDropExperience(level, pos, tool, this.xpRange); // Paper - delegate exp drop
        """);
        source.insert("after DropExperienceEntityBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean, Entity)/if", """
                return 0; // Paper - delegate exp drop
        """);
    }
}
