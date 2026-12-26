package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenMegaTreeAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after WorldGenMegaTreeAbstract/c(World, BlockPosition, int)/l", "after WorldGenMegaTreeAbstract/c(World, BlockPosition, int)/call a", """
                                if (blockposition.getY() + j < 0 || blockposition.getY() + j >= 256 || (!this.a(world.getType(blockposition.a(k, j, l)).getBlock()) && world.getType(blockposition.a(k, j, l)).getBlock() != Blocks.SAPLING)) { // CraftBukkit - ignore our own saplings
        """);
    }
}
