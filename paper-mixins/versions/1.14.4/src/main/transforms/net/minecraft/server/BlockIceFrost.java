package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockIceFrost implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockIceFrost/tick(IBlockData, World, BlockPosition, Random)/world", """
                if (!world.paperConfig.frostedIceEnabled) return; // Paper - add ability to disable frosted ice
        """);
        source.replace("after BlockIceFrost/tick(IBlockData, World, BlockPosition, Random)/call c", "after BlockIceFrost/tick(IBlockData, World, BlockPosition, Random)/iblockdata1", """
                            IBlockData iblockdata1 = world.getTypeIfLoaded(blockposition_pooledblockposition); // Paper - don't load chunks
                            if (iblockdata1 == null) continue; // Paper
        """);
        source.replace("after BlockIceFrost/tick(IBlockData, World, BlockPosition, Random)/call getBlock", "tail BlockIceFrost/tick(IBlockData, World, BlockPosition, Random)/block [5/13]", """
                                world.getBlockTickList().a(blockposition_pooledblockposition, this, MathHelper.nextInt(random, world.paperConfig.frostedIceDelayMin, world.paperConfig.frostedIceDelayMax)); // Paper - use configurable min/max delay
        """);
        source.replace("after BlockIceFrost/tick(IBlockData, World, BlockPosition, Random)/block [2/13]", "tail BlockIceFrost/tick(IBlockData, World, BlockPosition, Random)/block [13/13]", """
                    world.getBlockTickList().a(blockposition, this, MathHelper.nextInt(random, world.paperConfig.frostedIceDelayMin, world.paperConfig.frostedIceDelayMax)); // Paper - use configurable min/max delay
        """);
        source.replace("after BlockIceFrost/a(IBlockAccess, BlockPosition, int)/call c", "after BlockIceFrost/a(IBlockAccess, BlockPosition, int)/equal_to", """
                        if (((World) iblockaccess).getBlockIfLoaded(blockposition_pooledblockposition) == this) { // Paper - don't load chunks
        """);
    }
}
