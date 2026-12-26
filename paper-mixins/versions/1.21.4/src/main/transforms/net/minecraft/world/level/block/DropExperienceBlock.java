package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DropExperienceBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DropExperienceBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/if", "tail DropExperienceBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)", """
                // CraftBukkit start - Delegate to getExpDrop
            }

            @Override
            public int getExpDrop(BlockState iblockdata, ServerLevel worldserver, BlockPos blockposition, ItemStack itemstack, boolean flag) {
                if (flag) {
                    return this.tryDropExperience(worldserver, blockposition, itemstack, this.xpRange);
                 }

                return 0;
                // CraftBukkit end
        """);
    }
}
