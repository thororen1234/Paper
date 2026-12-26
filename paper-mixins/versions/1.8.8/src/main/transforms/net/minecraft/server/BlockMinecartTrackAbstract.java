package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockMinecartTrackAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockMinecartTrackAbstract/doPhysics(World, BlockPosition, IBlockData, Block)/if [7/7]", "before BlockMinecartTrackAbstract/doPhysics(World, BlockPosition, IBlockData, Block)/int_literal", """
                    if (flag && !world.isEmpty(blockposition)) { // CraftBukkit - SPIGOT-424, MC-73474
        """);
    }
}
