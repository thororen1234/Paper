package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockRedstoneComparator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import org.bukkit.craftbukkit.event.CraftEventFactory; //Paper
        """);
        source.insert("head BlockRedstoneComparator/k(World, BlockPosition, IBlockData)/block [4/5]", """
                        // Paper start
                        if (CraftEventFactory.callRedstoneChange(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), 15, 0).getNewCurrent() != 0) {
                            return;
                        }
                        // Paper end
        """);
        source.insert("head BlockRedstoneComparator/k(World, BlockPosition, IBlockData)/block [5/5]", """
                        // Paper start
                        if (CraftEventFactory.callRedstoneChange(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), 0, 15).getNewCurrent() != 15) {
                            return;
                        }
                        // Paper end
        """);
    }
}
