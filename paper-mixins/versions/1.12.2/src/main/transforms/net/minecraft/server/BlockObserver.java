package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockObserver implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """
        import org.bukkit.craftbukkit.event.CraftEventFactory; // Paper
        """);
        source.insert("after BlockObserver/b(World, BlockPosition, IBlockData, Random)/call get", """
                    // Paper start
                    if (CraftEventFactory.callRedstoneChange(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), 15, 0).getNewCurrent() != 0) {
                        return;
                    }
                    // Paper end
        """);
        source.insert("head BlockObserver/b(World, BlockPosition, IBlockData, Random)/block [3/3]", """
                    // Paper start
                    if (CraftEventFactory.callRedstoneChange(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), 0, 15).getNewCurrent() != 15) {
                        return;
                    }
                    // Paper end
        """);
    }
}
