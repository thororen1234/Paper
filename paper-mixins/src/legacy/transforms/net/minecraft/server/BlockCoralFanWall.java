package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCoralFanWall implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.14.4 {
            "after BlockCoralFanWall/tick(IBlockData, World, BlockPosition, Random)/call b_",
            //?} else {
            /*"after BlockCoralFanWall/a(IBlockData, World, BlockPosition, Random)/call b_",
            *///?}
            """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(world, blockposition, this.c.getBlockData().set(BlockCoralFanWall.b, false).set(BlockCoralFanWall.a, iblockdata.get(BlockCoralFanWall.a))).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
