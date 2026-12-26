package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BigDripleafBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BigDripleafBlock/entityInside(BlockState, Level, BlockPos, Entity)/access isClientSide", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
    }
}
