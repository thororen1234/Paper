package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IceBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before IceBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)/equal_to", """
                // Paper start
                this.afterDestroy(world, pos, tool);
            }
            public void afterDestroy(Level world, BlockPos pos, ItemStack tool) {
                // Paper end
        """);
    }
}
