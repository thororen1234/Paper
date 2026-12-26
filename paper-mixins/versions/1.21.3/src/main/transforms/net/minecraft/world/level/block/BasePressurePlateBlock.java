package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BasePressurePlateBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BasePressurePlateBlock/entityInside(BlockState, Level, BlockPos, Entity)/logical_complement", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
    }
}
