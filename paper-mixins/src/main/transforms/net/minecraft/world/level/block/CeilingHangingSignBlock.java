package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CeilingHangingSignBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CeilingHangingSignBlock/getTicker(Level, BlockState, BlockEntityType<T>)/call createTickerHelper", """
                return null; // CraftBukkit - remove unnecessary sign ticking
        """);
    }
}
