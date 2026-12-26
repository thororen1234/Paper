package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockWaterLily implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockWaterLily/a(IBlockData, World, BlockPosition, Entity)/if", "after BlockWaterLily/a(IBlockData, World, BlockPosition, Entity)/instance_of", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, blockposition)).callEvent()) { return; } // Paper
                if (world instanceof WorldServer && entity instanceof EntityBoat && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, blockposition, Blocks.AIR.getBlockData()).isCancelled()) { // CraftBukkit
        """);
    }
}
