package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockBubbleColumn implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockBubbleColumn/a(IBlockData, World, BlockPosition, Entity)/world", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, blockposition)).callEvent()) { return; } // Paper
        """);
    }
}
