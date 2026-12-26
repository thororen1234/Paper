package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RootedDirtBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("RootedDirtBlock/performBonemeal(ServerLevel, RandomSource, BlockPos, BlockState, BonemealSource)/call below", """
                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, pos, pos.below(), Blocks.HANGING_ROOTS.defaultBlockState(), Block.UPDATE_ALL); // CraftBukkit
        """);
    }
}
