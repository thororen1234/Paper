package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockIceFrost implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head BlockIceFrost/b(World, BlockPosition, IBlockData, Random)", """
                if (!world.paperConfig.frostedIceEnabled) return; // Paper - add ability to disable frosted ice
        """);
        source.replace("BlockIceFrost/b(World, BlockPosition, IBlockData, Random)/use Block", """
                    // Paper start - use configurable min/max delay
                    //world.a(blockposition, (Block) this, MathHelper.nextInt(random, 20, 40));
                    world.a(blockposition, this, MathHelper.nextInt(random, world.paperConfig.frostedIceDelayMin, world.paperConfig.frostedIceDelayMax));
                    // Paper end
        """);
        source.replace("BlockIceFrost/c(World, BlockPosition)/equal_to", """
                    IBlockData iblockdata1 = world.getTypeIfLoaded(blockposition.shift(enumdirection)); // Paper - don't load chunks
                    if (iblockdata1 == null) continue; // Paper
                    if (iblockdata1.getBlock() == this) { // Paper
        """);
        source.replace("after BlockIceFrost/a(World, BlockPosition, IBlockData, Random, boolean)/call shift", "after BlockIceFrost/a(World, BlockPosition, IBlockData, Random, boolean)/iblockdata1", """
                            IBlockData iblockdata1 = world.getTypeIfLoaded(blockposition1); // Paper - don't load chunks
                            if (iblockdata1 == null) continue; // Paper
        """);
    }
}
