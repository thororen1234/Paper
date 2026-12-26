package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LavaCauldronBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LavaCauldronBlock/entityInside(BlockState, Level, BlockPos, Entity)/if",
        //? if >= 1.21.4 {
            """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        //?} else {
        /*    """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        *///?}
    }
}
