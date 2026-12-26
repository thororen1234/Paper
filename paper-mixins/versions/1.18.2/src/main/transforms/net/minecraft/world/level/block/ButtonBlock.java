package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ButtonBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ButtonBlock/tick(BlockState, ServerLevel, BlockPos, Random)", """
            // Paper start - optimize redstone (Alternate Current)
            @Override
            public boolean isSignalSourceTo(Level level, BlockPos pos, BlockState state, Direction dir) {
                return true;
            }

            @Override
            public boolean isDirectSignalSourceTo(Level level, BlockPos pos, BlockState state, Direction dir) {
                return getConnectedDirection(state) == dir;
            }
            // Paper end

        """);
        source.insert("after ButtonBlock/entityInside(BlockState, Level, BlockPos, Entity)/pos", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper
        """);
    }
}
