package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockObserver implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.insert("after BlockObserver/tick(IBlockData, WorldServer, BlockPosition, Random)/call get", """
                    // CraftBukkit start
                    if (CraftEventFactory.callRedstoneChange(worldserver, blockposition, 15, 0).getNewCurrent() != 0) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.insert("head BlockObserver/tick(IBlockData, WorldServer, BlockPosition, Random)/block [3/3]", """
                    // CraftBukkit start
                    if (CraftEventFactory.callRedstoneChange(worldserver, blockposition, 0, 15).getNewCurrent() != 15) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
