package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RootedDirtBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head RootedDirtBlock/performBonemeal(ServerLevel, RandomSource, BlockPos, BlockState)/block", "tail RootedDirtBlock/performBonemeal(ServerLevel, RandomSource, BlockPos, BlockState)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, pos, pos.below(), Blocks.HANGING_ROOTS.defaultBlockState()); // CraftBukkit
        """);
    }
}
