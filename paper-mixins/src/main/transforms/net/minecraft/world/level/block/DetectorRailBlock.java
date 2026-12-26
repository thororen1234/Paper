package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DetectorRailBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DetectorRailBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call isClientSide", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.insert("before DetectorRailBlock/checkPressed(Level, BlockPos, BlockState)/conditional_and [2/3]", """
                    // Paper start - Call BlockRedstoneEvent
                    if (wasPressed != shouldBePressed) {
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, shouldBePressed)) {
                            return;
                        }
                    }
                    // Paper end - Call BlockRedstoneEvent

        """);
    }
}
