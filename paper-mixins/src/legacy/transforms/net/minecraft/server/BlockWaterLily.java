package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockWaterLily implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockWaterLily/a(World, BlockPosition, IBlockData, Entity)/if", "after BlockWaterLily/a(World, BlockPosition, IBlockData, Entity)/instance_of",
        //? if >= 1.10.2 {
            """
                if (entity instanceof EntityBoat && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, blockposition, Blocks.AIR, 0).isCancelled()) { // CraftBukkit
        """);
        //?} else {
        /*    """
                if (entity instanceof EntityBoat && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, blockposition.getX(), blockposition.getY(), blockposition.getZ(), Blocks.AIR, 0).isCancelled()) { // CraftBukkit
        """);
        *///?}
    }
}
