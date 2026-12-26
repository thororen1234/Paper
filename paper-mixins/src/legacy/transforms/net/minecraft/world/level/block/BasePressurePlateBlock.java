package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BasePressurePlateBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before BasePressurePlateBlock/entityInside(BlockState, Level, BlockPos, Entity)/logical_complement",
            //?} else {
            /*"after BasePressurePlateBlock/entityInside(BlockState, Level, BlockPos, Entity)/pos",
            *///?}
            """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
    }
}
