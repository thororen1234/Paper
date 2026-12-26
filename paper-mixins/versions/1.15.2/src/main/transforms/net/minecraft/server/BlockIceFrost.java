package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockIceFrost implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockIceFrost/tick(IBlockData, WorldServer, BlockPosition, Random)/random", """
                if (!worldserver.paperConfig.frostedIceEnabled) return; // Paper - add ability to disable frosted ice
        """);
        source.replace("after BlockIceFrost/tick(IBlockData, WorldServer, BlockPosition, Random)/call c", "before BlockIceFrost/tick(IBlockData, WorldServer, BlockPosition, Random)/call getBlock", """
                            IBlockData iblockdata1 = worldserver.getTypeIfLoaded(blockposition_pooledblockposition); // Paper - don't load chunks
                            if (iblockdata1 == null) continue; // Paper
        """);
        source.replace("after BlockIceFrost/tick(IBlockData, WorldServer, BlockPosition, Random)/call getBlock", "tail BlockIceFrost/tick(IBlockData, WorldServer, BlockPosition, Random)/block [5/13]", """
                                worldserver.getBlockTickList().a(blockposition_pooledblockposition, this, MathHelper.nextInt(random, worldserver.paperConfig.frostedIceDelayMin, worldserver.paperConfig.frostedIceDelayMax)); // Paper - use configurable min/max delay
        """);
        source.replace("after BlockIceFrost/tick(IBlockData, WorldServer, BlockPosition, Random)/block [2/13]", "tail BlockIceFrost/tick(IBlockData, WorldServer, BlockPosition, Random)/block [13/13]", """
                    worldserver.getBlockTickList().a(blockposition, this, MathHelper.nextInt(random, worldserver.paperConfig.frostedIceDelayMin, worldserver.paperConfig.frostedIceDelayMax)); // Paper - use configurable min/max delay
        """);
        source.replace("after BlockIceFrost/a(IBlockAccess, BlockPosition, int)/call c", "after BlockIceFrost/a(IBlockAccess, BlockPosition, int)/equal_to", """
                        if (((World) iblockaccess).getBlockIfLoaded(blockposition_pooledblockposition) == this) { // Paper - don't load chunks
        """);
    }
}
