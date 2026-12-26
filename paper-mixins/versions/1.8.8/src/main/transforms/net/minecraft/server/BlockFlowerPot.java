package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockFlowerPot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockFlowerPot/remove(World, BlockPosition, IBlockData)/call a", """
                    tileentityflowerpot.a( null, 0 ); // Spigot
        """);
    }
}
