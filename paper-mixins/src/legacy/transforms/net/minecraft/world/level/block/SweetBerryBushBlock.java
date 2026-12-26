package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SweetBerryBushBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SweetBerryBushBlock/entityInside(BlockState, Level, BlockPos, Entity)/pos",
        //? if >= 1.20.4 {
            """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        //?} else {
        /*    """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper
        """);
        *///?}
    }
}
