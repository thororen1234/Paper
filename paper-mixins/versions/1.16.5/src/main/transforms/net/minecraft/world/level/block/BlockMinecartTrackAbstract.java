package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockMinecartTrackAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockMinecartTrackAbstract/a(IBlockData, World, BlockPosition, boolean)/call doPhysics", """
                    iblockdata = world.getType(blockposition); // Paper - don't desync, update again
        """);
    }
}
