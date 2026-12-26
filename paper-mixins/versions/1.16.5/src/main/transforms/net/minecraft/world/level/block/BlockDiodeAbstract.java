package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockDiodeAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access VoxelShapeCollision", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.insert("after BlockDiodeAbstract/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/conditional_and", """
                        // CraftBukkit start
                        if (CraftEventFactory.callRedstoneChange(worldserver, blockposition, 15, 0).getNewCurrent() != 0) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.insert("head BlockDiodeAbstract/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/block [4/5]", """
                        // CraftBukkit start
                        if (CraftEventFactory.callRedstoneChange(worldserver, blockposition, 0, 15).getNewCurrent() != 15) {
                            return;
                        }
                        // CraftBukkit end
        """);
    }
}
