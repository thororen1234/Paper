package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BaseFireBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before BaseFireBlock/entityInside(BlockState, Level, BlockPos, Entity)/call fireImmune",
            //?} else {
            /*"after BaseFireBlock/entityInside(BlockState, Level, BlockPos, Entity)/pos",
            *///?}
            """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.insert("after BaseFireBlock/entityInside(BlockState, Level, BlockPos, Entity)/boolean_literal", """
                            // Paper start - fix EntityCombustEvent cancellation
                        } else {
                            entity.setRemainingFireTicks(entity.getRemainingFireTicks() - 1);
                            // Paper end - fix EntityCombustEvent cancellation
        """);
    }
}
