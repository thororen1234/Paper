package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockTallPlant implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.14.4 {
            "after BlockTallPlant/a(World, BlockPosition, IBlockData, EntityHuman)/world",
            //?} else {
            /*"head BlockTallPlant/a(World, BlockPosition, IBlockData, EntityHuman)",
            *///?}
            """
                // CraftBukkit start
                if (((WorldServer)world).hasPhysicsEvent && org.bukkit.craftbukkit.event.CraftEventFactory.callBlockPhysicsEvent(world, blockposition).isCancelled()) { // Paper
                    return;
                }
                // CraftBukkit end
        """);
    }
}
