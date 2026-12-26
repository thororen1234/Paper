package io.papermc.paper.transforms.net.minecraft.world.level.pathfinder;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderNormal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PathfinderNormal/a(IBlockAccess, BlockPosition.MutableBlockPosition, PathType)/plus", "after PathfinderNormal/a(IBlockAccess, BlockPosition.MutableBlockPosition, PathType)/iblockdata", """
                                // Paper start
                                IBlockData iblockdata = iblockaccess.getTypeIfLoaded(blockposition_mutableblockposition);
                                if (iblockdata == null) {
                                    pathtype = PathType.BLOCKED;
                                } else {
                                // Paper end
        """);
        source.replace("PathfinderNormal/a(IBlockAccess, BlockPosition.MutableBlockPosition, PathType)/type_cast", """
                                if (iblockdata.getFluid().a((Tag) TagsFluid.WATER)) { // Paper - remove another getType call
        """);
        source.insert("after PathfinderNormal/a(IBlockAccess, BlockPosition.MutableBlockPosition, PathType)/if [5/5]", """
                                } // Paper
        """);
        source.replace("head PathfinderNormal/b(IBlockAccess, BlockPosition)", "after PathfinderNormal/b(IBlockAccess, BlockPosition)/iblockdata", """
                IBlockData iblockdata = iblockaccess.getTypeIfLoaded(blockposition); // Paper
                if (iblockdata == null) return PathType.BLOCKED; // Paper
        """);
        source.replace("PathfinderNormal/b(IBlockAccess, BlockPosition)/fluid", """
                        Fluid fluid = iblockdata.getFluid(); // Paper - remove another get type call
        """);
    }
}
