package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderNormal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before PathfinderNormal/a(IBlockAccess, int, int, int)/call getType", "before PathfinderNormal/a(IBlockAccess, int, int, int)/pathtype1", """
                    Block block = iblockaccess.getBlockIfLoaded(new BlockPosition(i, j - 1, k)); // Paper
                    if (block == null) return PathType.BLOCKED; // Paper
        """);
        source.replace("PathfinderNormal/a(IBlockAccess, int, int, int, PathType)/plus", """
                                    Block block = iblockaccess.getBlockIfLoaded(blockposition_pooledblockposition.d(l + i, j, i1 + k)); // Paper
        """);
        source.replace("PathfinderNormal/a(IBlockAccess, int, int, int, PathType)/access CACTUS", """
                                    if (block == null) pathtype = PathType.BLOCKED; // Paper
                                    else if (block == Blocks.CACTUS) { // Paper
        """);
        source.replace("PathfinderNormal/b(IBlockAccess, int, int, int)/iblockdata", """
                IBlockData iblockdata = iblockaccess.getTypeIfLoaded(blockposition); // Paper
                if (iblockdata == null) return PathType.BLOCKED; // Paper
        """);
    }
}
