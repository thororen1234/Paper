package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockWaterLily implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockWaterLily/a(IBlockData, World, BlockPosition, Entity)/if", "after BlockWaterLily/a(IBlockData, World, BlockPosition, Entity)/instance_of", """
                if (world instanceof WorldServer && entity instanceof EntityBoat && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, blockposition, Blocks.AIR.getBlockData()).isCancelled()) { // CraftBukkit
        """);
    }
}
