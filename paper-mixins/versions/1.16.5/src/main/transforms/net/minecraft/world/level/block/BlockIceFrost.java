package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockIceFrost implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockIceFrost/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/random", """
                if (!worldserver.paperConfig.frostedIceEnabled) return; // Paper - add ability to disable frosted ice
        """);
        source.replace("BlockIceFrost/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/iblockdata1", """
                        IBlockData iblockdata1 = worldserver.getTypeIfLoaded(blockposition_mutableblockposition); // Paper
                        if (iblockdata1 == null) { continue; } // Paper
        """);
        source.replace("after BlockIceFrost/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/logical_complement", "tail BlockIceFrost/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/block [4/5]", """
                            worldserver.getBlockTickList().a(blockposition_mutableblockposition, this, MathHelper.nextInt(random, worldserver.paperConfig.frostedIceDelayMin, worldserver.paperConfig.frostedIceDelayMax)); // Paper - use configurable min/max delay
        """);
        source.replace("head BlockIceFrost/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/block [5/5]", "tail BlockIceFrost/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/block [5/5]", """
                    worldserver.getBlockTickList().a(blockposition, this, MathHelper.nextInt(random, worldserver.paperConfig.frostedIceDelayMin, worldserver.paperConfig.frostedIceDelayMax)); // Paper - use configurable min/max delay
        """);
        source.replace("BlockIceFrost/a(IBlockAccess, BlockPosition, int)/call getType", """
                    // Paper start
                    IBlockData type = iblockaccess.getTypeIfLoaded(blockposition_mutableblockposition);
                    if (type != null && type.a((Block) this)) { // Paper end
        """);
    }
}
