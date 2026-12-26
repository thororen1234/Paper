package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockConcretePowder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head BlockConcretePowder/a(World, BlockPosition, IBlockData, IBlockData)", "after BlockConcretePowder/a(World, BlockPosition, IBlockData, IBlockData)/call set", """
                if (iblockdata1.getMaterial().isLiquid() && world.getType(blockposition).getBlock() != Blocks.dR) { // CraftBukkit - don't double concrete
                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(world, blockposition, Blocks.dR.getBlockData().set(BlockCloth.COLOR, iblockdata.get(BlockConcretePowder.a)), null); // CraftBukkit
        """);
        source.replace("BlockConcretePowder/e(World, BlockPosition, IBlockData)/call set", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(world, blockposition, Blocks.dR.getBlockData().set(BlockCloth.COLOR, iblockdata.get(BlockConcretePowder.a)), null); // CraftBukkit
        """);
    }
}
