package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IBlockData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head IBlockData/getBlock()", """

            org.bukkit.craftbukkit.block.data.CraftBlockData createCraftBlockData(); // Paper - property for converting IBlockData to CraftBlockData, should only be used by CraftBlockData#fromData and should return a clone
        """);
        source.insert("before IBlockData/a(World, BlockPosition, int)", """
            default void dropNaturally(World world, BlockPosition blockPosition, int i) { a(world, blockPosition, i);} // Paper - OBFHELPER
        """);
    }
}
