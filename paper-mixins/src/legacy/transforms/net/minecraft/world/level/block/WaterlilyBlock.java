package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WaterlilyBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WaterlilyBlock/entityInside(BlockState, Level, BlockPos, Entity)/instance_of", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.replace("before WaterlilyBlock/entityInside(BlockState, Level, BlockPos, Entity)/logical_complement", "before WaterlilyBlock/entityInside(BlockState, Level, BlockPos, Entity)/return", """
                    if (!CraftEventFactory.callEntityChangeBlockEvent(entity, pos, state.getFluidState().createLegacyBlock())) { // Paper - fix wrong block state
        """);
    }
}
