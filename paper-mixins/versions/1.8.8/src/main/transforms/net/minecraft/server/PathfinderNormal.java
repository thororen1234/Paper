package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderNormal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before PathfinderNormal/a(IBlockAccess, Entity, int, int, int, int, int, int, boolean, boolean, boolean)/if [6/12]", "after PathfinderNormal/a(IBlockAccess, Entity, int, int, int, int, int, int, boolean, boolean, boolean)/call down", """
                                if (block instanceof BlockMinecartTrackAbstract) { // PaperSpigot - Pathfinder optimizations
                                    if (!(iblockaccess.getType(blockposition).getBlock() instanceof BlockMinecartTrackAbstract) && !(iblockaccess.getType(blockposition.down()).getBlock() instanceof BlockMinecartTrackAbstract)) { // PaperSpigot - Pathfinder optimizations
        """);
    }
}
