package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockFluids implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BlockFluids/e(World, BlockPosition, IBlockData)/less_than_equal", """
                        if (integer.intValue() > 0) { // PaperSpigot
        """);
    }
}
