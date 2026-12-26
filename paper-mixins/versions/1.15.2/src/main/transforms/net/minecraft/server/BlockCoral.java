package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCoral implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockCoral/tick(IBlockData, WorldServer, BlockPosition, Random)/call a", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(worldserver, blockposition, this.a.getBlockData()).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
