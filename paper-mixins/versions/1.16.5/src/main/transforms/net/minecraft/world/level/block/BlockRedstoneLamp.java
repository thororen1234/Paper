package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockRedstoneLamp implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access IBlockState", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.insert("before BlockRedstoneLamp/doPhysics(IBlockData, World, BlockPosition, Block, BlockPosition, boolean)/call setTypeAndData", """
                            // CraftBukkit start
                            if (CraftEventFactory.callRedstoneChange(world, blockposition, 0, 15).getNewCurrent() != 15) {
                                return;
                            }
                            // CraftBukkit end
        """);
        source.insert("before BlockRedstoneLamp/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/call a", """
                    // CraftBukkit start
                    if (CraftEventFactory.callRedstoneChange(worldserver, blockposition, 15, 0).getNewCurrent() != 0) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
