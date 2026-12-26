package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ConduitBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ConduitBlockEntity/applyEffects(Level, BlockPos, List<BlockPos>)/i", "after ConduitBlockEntity/applyEffects(Level, BlockPos, List<BlockPos>)/j", """
                int j = i / 7 * 16; // Paper - Conduit API; diff on change
        """);
    }
}
