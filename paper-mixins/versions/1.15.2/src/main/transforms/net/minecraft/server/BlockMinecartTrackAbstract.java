package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockMinecartTrackAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockMinecartTrackAbstract/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)/call doPhysics", """
                        iblockdata = world.getType(blockposition); // Paper - don't desync, update again
        """);
    }
}
