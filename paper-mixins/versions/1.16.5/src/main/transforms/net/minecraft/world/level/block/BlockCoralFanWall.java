package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCoralFanWall implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockCoralFanWall/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/call c", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(worldserver, blockposition, this.c.getBlockData().set(BlockCoralFanWall.b, false).set(BlockCoralFanWall.a, iblockdata.get(BlockCoralFanWall.a))).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
