package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockLectern implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head BlockLectern/d(IBlockData, World, BlockPosition)", "after BlockLectern/d(IBlockData, World, BlockPosition)/tileentity", """
                TileEntity tileentity = world.getTileEntity(blockposition, false); // CraftBukkit - don't validate, type may be changed already
        """);
        source.insert("before BlockLectern/d(IBlockData, World, BlockPosition)/f", """
                    if (itemstack.isEmpty()) return; // CraftBukkit - SPIGOT-5500
        """);
    }
}
