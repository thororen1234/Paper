package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockWeb implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head BlockWeb/a(IBlockData, World, BlockPosition, Entity)/block", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, blockposition)).callEvent()) { return; } // Paper
        """);
    }
}
