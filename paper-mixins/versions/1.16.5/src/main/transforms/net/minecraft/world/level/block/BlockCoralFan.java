package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCoralFan implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockCoralFan/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/call c", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(worldserver, blockposition, this.a.getBlockData().set(BlockCoralFan.b, false)).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
